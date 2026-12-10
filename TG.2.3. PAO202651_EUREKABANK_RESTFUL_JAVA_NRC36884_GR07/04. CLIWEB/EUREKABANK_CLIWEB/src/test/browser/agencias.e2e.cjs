/* Ejecutar con node; PLAYWRIGHT_MODULE permite usar una instalacion temporal. */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const {chromium} = require(process.env.PLAYWRIGHT_MODULE || 'playwright');

const base = process.env.EUREKABANK_WEB_URL || 'http://127.0.0.1:18080/EUREKABANK_CLIWEB_RESTFUL';
const output = path.resolve(__dirname, '../../../target/parte3-evidencias');
fs.mkdirSync(output, {recursive: true});
const checks = [];
async function check(name, action) { await action(); checks.push(name); console.log('PASS ' + name); }
const fixture = {code: 'Ok', routes: [
    {distance: 7000, duration: 600, geometry: {type: 'LineString', coordinates: [[-78.49, -0.19], [-78.48, -0.18]]}},
    {distance: 5000, duration: 900, geometry: {type: 'LineString', coordinates: [[-78.49, -0.19], [-78.485, -0.175], [-78.48, -0.18]]}}
]};

(async () => {
    const browser = await chromium.launch({channel: 'msedge', headless: true});
    try {
        const context = await browser.newContext({viewport: {width: 1440, height: 1100},
            permissions: ['geolocation'], geolocation: {latitude: -0.19, longitude: -78.49}});
        const page = await context.newPage();
        const errors = [];
        page.on('pageerror', error => errors.push(error.message));
        await page.goto(base + '/agencias', {waitUntil: 'domcontentloaded'});
        await page.waitForSelector('.agency-button', {timeout: 25000});
        await check('MAP01 mapa y MAP02 catalogo real', async () => {
            assert(await page.locator('.leaflet-container').count() === 1);
            assert(await page.locator('.agency-button').count() >= 5);
            const response = await context.request.get(base + '/agencias/datos');
            assert.equal(response.status(), 200);
            const agencias = await response.json();
            assert(agencias.length >= 5);
            assert(agencias.every(a => typeof a.latitud === 'number' && typeof a.longitud === 'number'));
            assert(agencias.every(a => !('correo' in a) && !('fechaRegistro' in a)));
        });
        await check('MAP05 ubicacion autorizada', async () => {
            await page.locator('#locate').click();
            await page.waitForFunction(() => document.querySelector('#location-status').textContent.includes('Ubicación actual'));
            assert.equal(await page.locator('#origin-lat').inputValue(), '-0.190000');
        });
        await check('MAP07 ficha de agencia', async () => {
            await page.locator('.agency-button').first().click();
            assert(await page.locator('#selected-agency').isVisible());
            assert((await page.locator('#agency-details').textContent()).includes('Horario'));
            assert(await page.locator('#calculate').isEnabled());
        });
        // Prueba real separada; una caida externa se registra sin confundirla con el fixture.
        await page.locator('#calculate').click();
        await page.waitForFunction(() => !document.querySelector('#calculate').disabled, {timeout: 25000});
        const liveRoutes = await page.locator('#routes .route-button').count();
        checks.push('OSRM real en navegador: ' + liveRoutes + ' rutas; ' + await page.locator('#routes-status').textContent());
        await page.waitForFunction(() => {
            const tiles = Array.from(document.querySelectorAll('img.leaflet-tile'));
            return tiles.length > 0 && tiles.every(tile => tile.complete && tile.naturalWidth > 0);
        }, null, {timeout: 20000});
        await page.screenshot({path: path.join(output, 'mapa-real.png'), fullPage: true});

        await page.route('https://router.project-osrm.org/**', route => route.fulfill({json: fixture}));
        await check('MAP08 alternativas controladas y MAP09 menor duracion', async () => {
            await page.locator('#calculate').click();
            await page.waitForFunction(() => document.querySelectorAll('#routes .route-button').length === 2);
            await page.locator('#fastest').click();
            assert.equal(await page.locator('#routes .route-button').nth(0).getAttribute('aria-pressed'), 'true');
            const drawing = await page.evaluate(() => { const map = document.querySelector('#map'), svg = map.querySelector('.leaflet-overlay-pane svg'), line = map.querySelector('path.leaflet-interactive'); return { mapWidth: map.clientWidth, svgWidth: svg.getBoundingClientRect().width, svgHeight: svg.getBoundingClientRect().height, lineWidth: line.getBoundingClientRect().width, mapHeight: map.clientHeight }; });
            assert(drawing.svgWidth >= drawing.mapWidth && drawing.svgHeight >= drawing.mapHeight, 'El SVG de rutas conserva el tamaño del mapa, sin aplicar 22px de los iconos');
            assert(drawing.lineWidth > 50, 'La ruta tiene un trazo visible en el mapa');
        });
        await check('MAP10 menor distancia y seleccion manual', async () => {
            await page.locator('#shortest').click();
            assert.equal(await page.locator('#routes .route-button').nth(1).getAttribute('aria-pressed'), 'true');
            await page.locator('#routes .route-button').nth(0).click();
            assert.equal(await page.locator('#routes .route-button').nth(0).getAttribute('aria-pressed'), 'true');
        });
        await page.screenshot({path: path.join(output, 'rutas-comparadas.png'), fullPage: true});
        await page.unroute('https://router.project-osrm.org/**');
        await page.route('https://router.project-osrm.org/**', route => route.fulfill({status: 503, body: 'No disponible'}));
        await check('MAP11 fallo de OSRM conserva agencias', async () => {
            await page.locator('#calculate').click();
            await page.waitForFunction(() => document.querySelector('#routes-status').textContent.includes('No se pudieron'));
            assert(await page.locator('.agency-button').count() >= 5);
            assert(await page.locator('#calculate').isEnabled());
        });
        await check('origen manual y pantalla movil sin desbordamiento', async () => {
            await page.locator('#origin-lat').fill('-0.2');
            await page.locator('#origin-lng').fill('-78.5');
            await page.locator('#origin-form button').click();
            assert((await page.locator('#location-status').textContent()).includes('Origen manual'));
            await page.setViewportSize({width: 390, height: 844});
            assert(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth + 1));
            await page.screenshot({path: path.join(output, 'mapa-movil.png'), fullPage: true});
        });
        await check('MAP06 ubicacion denegada conserva alternativa manual', async () => {
            const denied = await browser.newContext();
            const deniedPage = await denied.newPage();
            await deniedPage.addInitScript(() => {
                navigator.geolocation.getCurrentPosition = (_ok, fail) => fail({code: 1});
            });
            await deniedPage.goto(base + '/agencias', {waitUntil: 'domcontentloaded'});
            await deniedPage.locator('#locate').click();
            await deniedPage.waitForFunction(() => document.querySelector('#location-status').textContent.includes('No autorizaste'));
            assert(await deniedPage.locator('#origin-form').isVisible());
            await denied.close();
        });
        assert.deepEqual(errors, [], 'Errores JavaScript en navegador');
        await context.close();
        fs.writeFileSync(path.join(output, 'navegador.json'), JSON.stringify({fecha: new Date().toISOString(), base, checks}, null, 2));
    } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
