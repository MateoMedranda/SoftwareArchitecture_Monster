'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const core = require('../../main/webapp/resources/js/mapa-core.js');
const route = (distance, duration) => ({distance, duration, geometry: {type: 'LineString', coordinates: [[-78.48, -0.18], [-78.5, -0.2]]}});

test('rechaza coordenadas vacías, no finitas y fuera del rango, admite Ecuador y cero', () => {
    for (const [lat, lng] of [[null, 0], ['', 0], [' ', 0], [undefined, 0], [true, 0], [91, 0], [0, -181], [NaN, 0], [0, Infinity]]) assert.equal(core.point(lat, lng), null);
    assert.deepEqual(core.point('-0.18', '-78.48'), {lat: -0.18, lng: -78.48});
    assert.deepEqual(core.point(0, 0), {lat: 0, lng: 0});
});
test('el catálogo excluye inactivas, coordenadas inválidas y duplicadas', () => {
    const agency = {id: 1, nombre: 'Quito', latitud: '-0.18', longitud: '-78.48'};
    const result = core.agencies([agency, {...agency}, {...agency, id: 2, latitud: null}, {...agency, id: 3, estado: 'INACTIVA'}]);
    assert.equal(result.items.length, 1); assert.equal(result.discarded, 3); assert.equal(result.items[0].latitud, -0.18);
    assert.throws(() => core.agencies({}), /catálogo/);
});
test('más rápida y más corta se eligen por métricas independientes entre alternativas recibidas', () => {
    const routes = [route(5000, 100), route(2000, 200), route(3500, 150)];
    assert.equal(core.bestIndex(routes, 'fastest'), 0); assert.equal(core.bestIndex(routes, 'shortest'), 1);
    assert.equal(core.bestIndex([], 'fastest'), -1);
    assert.equal(core.bestIndex([routes[0]], 'shortest'), 0);
});
test('valida geometría y métricas OSRM y contempla cero o una ruta', () => {
    const valid = route(500, 30), invalid = route(-1, 30), badGeometry = {...valid, geometry: {type: 'LineString', coordinates: [[190, 0], [0, 0]]}};
    assert.deepEqual(core.routes({code: 'Ok', routes: [valid, invalid, badGeometry]}), [valid]);
    assert.deepEqual(core.routes({code: 'Ok', routes: []}), []);
    assert.throws(() => core.routes({code: 'NoRoute'}), /ruta/);
});
test('formatea metros, kilómetros y duración estimada', () => {
    assert.equal(core.distance(450), '450 m'); assert.equal(core.distance(2350), '2.35 km');
    assert.equal(core.duration(0), '1 min'); assert.equal(core.duration(3601), '1 h 1 min');
});
test('ubicación denegada o agotada mantiene alternativa manual', () => {
    assert.match(core.geoError({code: 1}), /No autorizaste/);
    assert.match(core.geoError({code: 3}), /tardó demasiado/);
    assert.match(core.geoError({code: 2}), /manualmente/);
});
test('una respuesta antigua no reemplaza la ruta del nuevo origen, aunque ignore abort', async () => {
    const request = core.latestRequest(); let resolveOld;
    const old = request.run('/old', 500, () => new Promise(resolve => { resolveOld = resolve; }));
    const current = await request.run('/new', 500, async () => ({ok: true, json: async () => ({name: 'actual'})}));
    resolveOld({ok: true, json: async () => ({name: 'anterior'})});
    assert.deepEqual(current, {data: {name: 'actual'}}); assert.deepEqual(await old, {stale: true});
});
test('cambiar origen o destino invalida también una respuesta que ya está leyendo JSON', async () => {
    const request = core.latestRequest(); let resolveJson;
    const pending = request.run('/routes', 500, async () => ({ok: true, json: () => new Promise(resolve => { resolveJson = resolve; })}));
    await new Promise(resolve => setImmediate(resolve)); request.cancel(); resolveJson({routes: []});
    assert.deepEqual(await pending, {stale: true});
});
test('errores HTTP y de red no se confunden con ausencia de agencias', async () => {
    const request = core.latestRequest();
    await assert.rejects(request.run('/bad', 500, async () => ({ok: false})), /no está disponible/);
    await assert.rejects(request.run('/offline', 500, async () => { throw new TypeError('sin conexión'); }), /sin conexión/);
});
test('timeout cancela la consulta y comunica el error', async () => {
    const request = core.latestRequest();
    await assert.rejects(request.run('/slow', 10, (_, options) => new Promise((resolve, reject) => {
        options.signal.addEventListener('abort', () => reject(new DOMException('cancelada', 'AbortError')));
    })), /tardó demasiado/);
});
