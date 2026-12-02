// Prueba de conexion: consulta cuentas, valida un QR y abre agencias.
// No confirma pagos, transferencias ni conversiones.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const {chromium} = require(process.env.PLAYWRIGHT_MODULE || 'playwright');
const base = process.env.EUREKABANK_WEB_URL || 'http://127.0.0.1:9080/EUREKABANK_CLIWEB_RESTFUL';
const output = path.resolve(__dirname, '../../../target/integracion-merge');
fs.mkdirSync(output, {recursive: true});

(async () => {
    const browser = await chromium.launch({channel: 'msedge', headless: true});
    try {
        const page = await browser.newPage({viewport: {width: 1440, height: 1000}});
        await page.goto(base + '/login.xhtml', {waitUntil: 'domcontentloaded'});
        await page.locator('input[type=text]').fill(process.env.EUREKABANK_TEST_USER || 'CLIENTE1');
        await page.locator('input[type=password]').fill(process.env.EUREKABANK_TEST_PASSWORD || 'Cliente1*2026');
        await Promise.all([
            page.waitForURL('**/panel.xhtml', {timeout: 30000}),
            page.getByRole('button', {name: 'Ingresar a mi banca'}).click()
        ]);
        assert(await page.locator('.account-card').count() >= 2, 'El panel debe cargar las cuentas desde REST');
        assert.equal(await page.locator('.alert.error').count(), 0, 'No debe haber errores de conexion');
        await page.getByRole('link', {name: 'Pago QR', exact: true}).waitFor();
        await page.getByRole('link', {name: 'Agencias y rutas', exact: true}).waitFor();
        await page.screenshot({path: path.join(output, 'panel-integrado.png'), fullPage: true});
        console.log('PASS login web, cuentas REST y ambos enlaces del merge');

        await page.getByRole('link', {name: 'Pago QR', exact: true}).click();
        await page.locator('[id="pagoQrForm:contenidoQr"]').fill('EUREKABANK|PAY|ba63ecb3-05b2-533a-93d5-eb886e577b22');
        await page.getByRole('button', {name: 'Validar QR', exact: true}).click();
        await page.getByText('Supermercado Demo Pichincha', {exact: true}).first().waitFor({timeout: 20000});
        assert.equal(await page.locator('.alert.error').count(), 0);
        await page.screenshot({path: path.join(output, 'qr-validado.png'), fullPage: true});
        console.log('PASS lectura y validacion QR con el servidor, sin confirmar pago');

        await page.getByRole('link', {name: 'Panel', exact: true}).click();
        await page.getByRole('link', {name: 'Agencias y rutas', exact: true}).click();
        await page.waitForSelector('.agency-button', {timeout: 30000});
        assert(await page.locator('.agency-button').count() >= 5);
        const response = await page.request.get(base + '/agencias/datos');
        assert.equal(response.status(), 200);
        assert((await response.json()).length >= 5);
        console.log('PASS agencias y proxy cliente-servidor');
        await page.getByRole('link', {name: 'Mi panel', exact: true}).click();
        assert(await page.locator('.account-card').count() >= 2, 'Debe conservarse la sesion al volver del mapa');
        await page.getByRole('button', {name: 'Salir', exact: true}).click();
        await page.waitForURL('**/login.xhtml');
        console.log('PASS regreso al panel y salida de la sesion');
    } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
