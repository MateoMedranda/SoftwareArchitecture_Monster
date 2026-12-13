(function () {
    'use strict';
    const core = window.EurekaMapa;
    const byId = function (id) { return document.getElementById(id); };
    if (!core) { byId('map-status').textContent = 'No se cargaron los controles del mapa. Actualiza la página.'; return; }
    const catalogRequest = core.latestRequest(), routeRequest = core.latestRequest();
    let map, markers, routeRenderer, routeLayer, originMarker, origin, selected, agencies = [], routes = [], geoVersion = 0, mapResizeObserver;
    const markerById = new Map();
    const routeStatus = byId('routes-status'), routeList = byId('routes');
    byId('fastest').addEventListener('click', function () { drawRoute(core.bestIndex(routes, 'fastest')); });
    byId('shortest').addEventListener('click', function () { drawRoute(core.bestIndex(routes, 'shortest')); });

    function message(text, error) {
        byId('map-status').textContent = text;
        byId('map-status').classList.toggle('error', Boolean(error));
    }
    function plain(value) { return value === null || value === undefined || value === '' ? 'No disponible' : String(value); }
    function updateCalculate() {
        byId('calculate').disabled = !(map && origin && selected);
        const hint = byId('selected-agency').querySelector('.mapa-note');
        if (hint) hint.textContent = origin ? 'Origen definido. Puedes calcular o actualizar las rutas.' : 'Elige un punto de partida para calcular tu recorrido.';
    }
    function clearRoutes(text) {
        routeRequest.cancel(); routes = []; routeList.replaceChildren();
        byId('fastest').disabled = true; byId('shortest').disabled = true;
        if (routeLayer) { routeLayer.remove(); routeLayer = null; }
        routeStatus.textContent = text || (!selected ? 'Selecciona una agencia y un punto de partida.' : origin ? 'Pulsa Calcular rutas para comparar las alternativas disponibles.' : 'Fija un punto de partida para calcular rutas.');
        message(routeStatus.textContent);
        byId('calculate').textContent = 'Calcular rutas'; updateCalculate();
    }
    function setOrigin(point, source) {
        geoVersion++; byId('locate').disabled = false; byId('locate').textContent = 'Usar mi ubicación';
        origin = point;
        byId('origin-lat').value = point.lat.toFixed(6); byId('origin-lng').value = point.lng.toFixed(6);
        byId('location-status').textContent = source + ': ' + point.lat.toFixed(5) + ', ' + point.lng.toFixed(5) + '. Puedes ajustar el marcador.';
        if (map) {
            if (!originMarker) {
                originMarker = L.marker([point.lat, point.lng], {draggable: true, title: 'Tu punto de partida'}).addTo(map);
                originMarker.bindTooltip('Tu punto de partida');
                originMarker.on('dragend', function () { const p = originMarker.getLatLng(); setOrigin({lat: p.lat, lng: p.lng}, 'Origen manual'); });
            } else originMarker.setLatLng([point.lat, point.lng]);
            map.stop();
            map.panTo([point.lat, point.lng], {animate: false});
        }
        clearRoutes();
    }
    function selectAgency(agency, focus) {
        selected = agency; clearRoutes();
        byId('selected-agency').hidden = false; byId('selected-title').textContent = agency.nombre;
        const details = byId('agency-details'); details.replaceChildren();
        [['Dirección', agency.direccion], ['Ciudad', agency.ciudad], ['Provincia', agency.provincia], ['Teléfono', agency.telefono], ['Horario', agency.horario], ['Servicios', agency.servicios]].forEach(function (entry) {
            const label = document.createElement('dt'), value = document.createElement('dd');
            label.textContent = entry[0]; value.textContent = plain(entry[1]); details.append(label, value);
        });
        renderList();
        message('Agencia seleccionada: ' + agency.nombre + '. ' + (origin ? 'Pulsa Calcular rutas para ver el recorrido.' : 'Define un punto de partida.'));
        if (map && focus) {
            map.stop();
            map.setView([agency.latitud, agency.longitud], Math.max(map.getZoom(), 14), {animate: false});
            markerById.get(String(agency.id)).openPopup();
        }
    }
    function renderList() {
        const query = byId('agency-search').value.trim().toLocaleLowerCase('es');
        const visible = agencies.filter(function (a) { return [a.nombre, a.ciudad, a.direccion].join(' ').toLocaleLowerCase('es').includes(query); });
        byId('agencies').replaceChildren();
        visible.forEach(function (agency) {
            const button = document.createElement('button'); button.type = 'button'; button.className = 'agency-button';
            button.setAttribute('aria-pressed', String(Boolean(selected && String(selected.id) === String(agency.id))));
            const name = document.createElement('strong'), address = document.createElement('small');
            name.textContent = agency.nombre; address.textContent = plain(agency.ciudad) + ' · ' + plain(agency.direccion);
            button.append(name, address); button.addEventListener('click', function () { selectAgency(agency, true); }); byId('agencies').appendChild(button);
        });
        byId('agency-count').textContent = visible.length + ' de ' + agencies.length + ' agencias activas' + (visible.length ? '.' : '. No hay coincidencias.');
    }
    async function loadAgencies() {
        message('Consultando agencias…'); byId('reload').disabled = true;
        try {
            const result = await catalogRequest.run(document.body.dataset.agenciasUrl, 15000);
            if (result.stale) return;
            const validated = core.agencies(result.data);
            agencies = validated.items;
            if (validated.discarded) console.warn('Agencias descartadas por datos inválidos o estado: ' + validated.discarded);
            selected = null; clearRoutes(); byId('selected-agency').hidden = true; markerById.clear();
            if (markers) markers.clearLayers();
            agencies.forEach(function (agency) {
                if (!map) return;
                const popup = document.createElement('div'), name = document.createElement('strong'), address = document.createElement('span');
                name.textContent = agency.nombre; address.textContent = plain(agency.direccion); popup.append(name, address);
                const marker = L.marker([agency.latitud, agency.longitud], {title: agency.nombre}).bindPopup(popup).addTo(markers);
                marker.on('click', function () { selectAgency(agency, false); }); markerById.set(String(agency.id), marker);
            });
            renderList();
            if (map && agencies.length) {
                map.stop(); map.invalidateSize({pan: false});
                map.fitBounds(L.latLngBounds(agencies.map(function (a) { return [a.latitud, a.longitud]; })), {padding: [35, 35], maxZoom: 14, animate: false});
            }
            message(agencies.length ? 'Selecciona una agencia en el mapa o en la lista.' + (validated.discarded ? ' Se omitieron registros no válidos.' : '') : 'No hay agencias activas disponibles. Puedes actualizar la consulta.');
        } catch (error) { message('No se pudieron actualizar las agencias. ' + error.message, true); }
        finally { byId('reload').disabled = false; }
    }
    function drawRoute(index) {
        if (!map || index < 0 || !routes[index]) return;
        if (routeLayer) routeLayer.remove();
        // Canvas mantiene el recorrido visible aunque existan estilos SVG en la pagina.
        routeLayer = L.geoJSON(routes[index].geometry, {renderer: routeRenderer, bubblingMouseEvents: false, style: {color: '#087d91', weight: 6, opacity: 0.9}}).addTo(map);
        map.closePopup();
        map.stop(); map.invalidateSize({pan: false});
        map.fitBounds(routeLayer.getBounds(), {padding: [35, 35], animate: false});
        Array.from(routeList.children).forEach(function (button, i) { button.setAttribute('aria-pressed', String(i === index)); });
        routeStatus.textContent = 'Ruta ' + (index + 1) + ' seleccionada: ' + core.distance(routes[index].distance) + ' · ' + core.duration(routes[index].duration) + ' estimados. Los tiempos no incluyen tráfico en vivo.';
        message('Ruta hacia ' + selected.nombre + ': ' + core.distance(routes[index].distance) + ' · ' + core.duration(routes[index].duration) + ' estimados.');
        // Al calcular desde debajo del mapa, vuelve al recorrido automaticamente.
        byId('map').scrollIntoView({block: 'center', behavior: 'auto'});
    }
    async function calculate() {
        if (!origin || !selected || !map) return;
        clearRoutes('Calculando alternativas…'); byId('calculate').disabled = true; byId('calculate').textContent = 'Calculando…';
        const coordinates = origin.lng + ',' + origin.lat + ';' + selected.longitud + ',' + selected.latitud;
        const url = '' + (document.body.dataset.osrmUrl || 'https://router.project-osrm.org').replace(/\/$/, '') + '/route/v1/driving/' + coordinates + '?alternatives=true&overview=full&geometries=geojson&steps=false';
        try {
            const result = await routeRequest.run(url, 15000);
            if (result.stale) return;
            routes = core.routes(result.data);
            if (!routes.length) throw new Error('No hay rutas válidas para estos puntos. Prueba otro origen o agencia.');
            const fastest = core.bestIndex(routes, 'fastest'), shortest = core.bestIndex(routes, 'shortest');
            routes.forEach(function (route, index) {
                const button = document.createElement('button'); button.className = 'route-button'; button.type = 'button';
                const label = document.createElement('span'), name = document.createElement('strong'), description = document.createElement('small'), metrics = document.createElement('span');
                name.textContent = 'Ruta ' + (index + 1);
                description.textContent = [index === fastest ? 'Más rápida disponible' : '', index === shortest ? 'Más corta disponible' : ''].filter(Boolean).join(' · ') || 'Alternativa';
                metrics.className = 'route-metrics'; metrics.textContent = core.distance(route.distance) + ' · ' + core.duration(route.duration);
                label.append(name, description); button.append(label, metrics); button.addEventListener('click', function () { drawRoute(index); }); routeList.appendChild(button);
            });
            byId('fastest').disabled = false; byId('shortest').disabled = false; drawRoute(fastest);
            if (routes.length === 1) routeStatus.textContent += ' OSRM devolvió una sola ruta; ambos criterios seleccionan esta alternativa.';
            byId('calculate').textContent = 'Volver a calcular'; updateCalculate();
        } catch (error) {
            const text = 'No se pudieron calcular rutas. ' + error.message;
            clearRoutes(text); message(text, true);
        }
    }
    byId('reload').addEventListener('click', loadAgencies);
    byId('agency-search').addEventListener('input', renderList);
    byId('calculate').addEventListener('click', calculate);
    byId('origin-form').addEventListener('submit', function (event) {
        event.preventDefault(); const point = core.point(byId('origin-lat').value, byId('origin-lng').value);
        if (!point) { byId('location-status').textContent = 'Introduce una latitud entre −90 y 90 y una longitud entre −180 y 180.'; return; }
        setOrigin(point, 'Origen manual');
    });
    byId('locate').addEventListener('click', function () {
        if (!navigator.geolocation) { byId('location-status').textContent = 'Este navegador no dispone de geolocalización. Fija el origen manualmente.'; return; }
        if (!window.isSecureContext) { byId('location-status').textContent = 'La ubicación requiere HTTPS o localhost. Puedes fijar el origen manualmente.'; return; }
        const current = ++geoVersion;
        byId('locate').disabled = true; byId('locate').textContent = 'Obteniendo ubicación…'; byId('location-status').textContent = 'Autoriza el acceso a tu ubicación en el navegador.';
        navigator.geolocation.getCurrentPosition(function (position) {
            if (current !== geoVersion) return;
            const point = core.point(position.coords.latitude, position.coords.longitude);
            if (point) setOrigin(point, 'Ubicación actual');
            else { byId('locate').disabled = false; byId('locate').textContent = 'Usar mi ubicación'; byId('location-status').textContent = 'La ubicación recibida no es válida. Fija el origen manualmente.'; }
        }, function (error) {
            if (current !== geoVersion) return;
            byId('locate').disabled = false; byId('locate').textContent = 'Usar mi ubicación'; byId('location-status').textContent = core.geoError(error);
        }, {enableHighAccuracy: true, timeout: 10000, maximumAge: 60000});
    });
    try {
        if (!window.L) throw new Error('No se pudo cargar Leaflet. Revisa la conexión a Internet y actualiza la página.');
        // Evita que ajustes consecutivos de origen, agencia y ruta se solapen.
        map = L.map('map', {zoomAnimation: false, fadeAnimation: false, markerZoomAnimation: false}).setView([-1.4, -78.4], 7);
        L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {maxZoom: 19, attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'}).addTo(map);
        routeRenderer = L.canvas({padding: 0.2});
        markers = L.layerGroup().addTo(map);
        map.on('click', function (event) { setOrigin({lat: event.latlng.lat, lng: event.latlng.lng}, 'Origen marcado en el mapa'); });
        // Leaflet debe recalcular su tamaño cuando cambia la rejilla responsive.
        if (window.ResizeObserver) {
            mapResizeObserver = new ResizeObserver(function () { map.invalidateSize({pan: false, debounceMoveend: true}); });
            mapResizeObserver.observe(byId('map'));
            window.addEventListener('pagehide', function () { mapResizeObserver.disconnect(); }, {once: true});
        }
    } catch (error) { byId('location-status').textContent = error.message; byId('locate').disabled = true; }
    loadAgencies();
}());
