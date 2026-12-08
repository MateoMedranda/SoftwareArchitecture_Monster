(function (root, factory) {
    'use strict';
    const core = factory();
    if (typeof module === 'object' && module.exports) module.exports = core;
    else root.EurekaMapa = core;
}(typeof globalThis !== 'undefined' ? globalThis : this, function () {
    'use strict';
    function coordinate(value, min, max) {
        if (value === null || value === undefined || typeof value === 'boolean' || String(value).trim() === '') return null;
        const number = Number(value);
        return Number.isFinite(number) && number >= min && number <= max ? number : null;
    }
    function point(lat, lng) {
        const latitude = coordinate(lat, -90, 90), longitude = coordinate(lng, -180, 180);
        return latitude === null || longitude === null ? null : {lat: latitude, lng: longitude};
    }
    function agencies(data) {
        if (!Array.isArray(data)) throw new Error('El catálogo recibido no es válido.');
        const valid = [], seen = new Set();
        let discarded = 0;
        data.forEach(function (agency) {
            const location = agency && point(agency.latitud, agency.longitud);
            if (!location || !agency.nombre || seen.has(String(agency.id)) || (agency.estado && agency.estado !== 'ACTIVA')) { discarded++; return; }
            seen.add(String(agency.id));
            valid.push(Object.assign({}, agency, {latitud: location.lat, longitud: location.lng}));
        });
        return {items: valid, discarded: discarded};
    }
    function routes(data) {
        if (!data || data.code !== 'Ok' || !Array.isArray(data.routes)) throw new Error('No se encontró una ruta para estos puntos.');
        return data.routes.filter(function (route) {
            return Number.isFinite(route.distance) && route.distance >= 0 && Number.isFinite(route.duration) && route.duration >= 0
                && route.geometry && route.geometry.type === 'LineString' && Array.isArray(route.geometry.coordinates)
                && route.geometry.coordinates.length >= 2
                && route.geometry.coordinates.every(function (c) { return Array.isArray(c) && c.length >= 2 && point(c[1], c[0]) !== null; });
        });
    }
    function bestIndex(items, criterion) {
        if (!items.length) return -1;
        const metric = criterion === 'shortest' ? 'distance' : 'duration';
        return items.reduce(function (best, route, index) { return route[metric] < items[best][metric] ? index : best; }, 0);
    }
    function distance(meters) { return meters < 1000 ? Math.round(meters) + ' m' : (meters / 1000).toFixed(2) + ' km'; }
    function duration(seconds) {
        const minutes = Math.max(1, Math.ceil(seconds / 60));
        return minutes < 60 ? minutes + ' min' : Math.floor(minutes / 60) + ' h ' + (minutes % 60) + ' min';
    }
    function geoError(error) {
        if (error && error.code === 1) return 'No autorizaste la ubicación. Puedes elegir el origen en el mapa o introducir coordenadas.';
        if (error && error.code === 3) return 'La ubicación tardó demasiado. Intenta otra vez o fija el origen manualmente.';
        return 'No se pudo obtener tu ubicación. Puedes fijar el origen manualmente.';
    }
    // Cada solicitud invalida y cancela la anterior, incluso si el proveedor ignora abort().
    function latestRequest() {
        let version = 0, controller;
        return {
            cancel: function () { version++; if (controller) controller.abort(); },
            run: async function (url, timeout, fetcher) {
                const current = ++version;
                if (controller) controller.abort();
                const active = new AbortController(); controller = active;
                let timedOut = false;
                const timer = setTimeout(function () { timedOut = true; active.abort(); }, timeout);
                try {
                    const response = await (fetcher || fetch)(url, {signal: active.signal, headers: {Accept: 'application/json'}});
                    if (current !== version) return {stale: true};
                    if (!response.ok) throw new Error('El servicio no está disponible. Intenta nuevamente.');
                    const data = await response.json();
                    return current !== version ? {stale: true} : {data: data};
                } catch (error) {
                    if (current !== version) return {stale: true};
                    if (timedOut) throw new Error('El servicio tardó demasiado. Intenta nuevamente.');
                    throw error;
                } finally { clearTimeout(timer); }
            }
        };
    }
    return {point: point, agencies: agencies, routes: routes, bestIndex: bestIndex, distance: distance, duration: duration, geoError: geoError, latestRequest: latestRequest};
}));
