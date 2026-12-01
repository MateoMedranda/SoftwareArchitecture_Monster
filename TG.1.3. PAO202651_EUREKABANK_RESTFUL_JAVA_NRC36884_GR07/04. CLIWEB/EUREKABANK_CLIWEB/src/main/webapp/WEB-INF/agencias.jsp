<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Agencias y rutas · EurekaBank</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/eureka.css">
  <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" integrity="sha256-p4NxAoJBhIIN+hmNHrzRCf9tD/miZyoHS5obTRR9BMY=" crossorigin="">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/mapa.css">
  <script defer src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js" integrity="sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo=" crossorigin=""></script>
  <script defer src="${pageContext.request.contextPath}/resources/js/mapa-core.js"></script>
  <script defer src="${pageContext.request.contextPath}/resources/js/mapa.js"></script>
</head>
<body class="agencias-page" data-agencias-url="${pageContext.request.contextPath}/agencias/datos">
  <header class="topbar">
    <a class="brand" href="${pageContext.request.contextPath}/login.xhtml"><img class="brand-logo small" src="${pageContext.request.contextPath}/resources/img/logo.png" alt=""><b>EUREKABANK</b></a>
    <nav aria-label="Navegación principal"><a href="${pageContext.request.contextPath}/login.xhtml">Ingresar a mi banca</a><a href="${pageContext.request.contextPath}/panel.xhtml">Mi panel</a><span aria-current="page">Agencias y rutas</span></nav>
  </header>
  <main class="shell mapa-shell">
    <section class="mapa-intro"><p class="eyebrow">CERCA DE TI</p><h1>Encuentra tu agencia</h1><p>Consulta las agencias de EurekaBank y compara cómo llegar desde tu ubicación.</p></section>
    <div id="map-status" class="alert" role="status" aria-live="polite">Preparando el mapa…</div>
    <div class="mapa-layout">
      <aside class="mapa-controls">
        <section class="surface mapa-section" aria-labelledby="origen-title">
          <p class="eyebrow">01 · PUNTO DE PARTIDA</p><h2 id="origen-title">¿Desde dónde sales?</h2>
          <p class="mapa-note">Al calcular una ruta, las coordenadas de origen y destino se envían a OSRM para obtener el recorrido. EurekaBank no guarda tu ubicación.</p>
          <button id="locate" type="button" class="primary">Usar mi ubicación</button>
          <p id="location-status" class="mapa-note" role="status" aria-live="polite">También puedes marcar tu origen con un clic en el mapa o introducir coordenadas.</p>
          <form id="origin-form" class="origin-form">
            <div><label for="origin-lat">Latitud</label><input class="field" id="origin-lat" name="latitud" type="number" step="any" min="-90" max="90" placeholder="-0.180653" required></div>
            <div><label for="origin-lng">Longitud</label><input class="field" id="origin-lng" name="longitud" type="number" step="any" min="-180" max="180" placeholder="-78.467834" required></div>
            <button type="submit" class="ghost">Fijar origen</button>
          </form>
        </section>
        <section class="surface mapa-section" aria-labelledby="agencias-title">
          <div class="mapa-heading"><div><p class="eyebrow">02 · DESTINO</p><h2 id="agencias-title">Agencias</h2></div><button id="reload" type="button" class="ghost">Actualizar</button></div>
          <label class="search-label" for="agency-search">Buscar por nombre, ciudad o dirección</label>
          <input id="agency-search" class="field" type="search" placeholder="Ej. Quito" autocomplete="off">
          <p id="agency-count" class="mapa-note" role="status"></p>
          <div id="agencies" class="agencies-list"></div>
        </section>
      </aside>
      <div class="mapa-content">
        <section class="mapa-frame" aria-label="Mapa de agencias"><div id="map" tabindex="0" aria-label="Mapa interactivo. Selecciona un marcador para consultar la agencia; haz clic en otro punto para fijar tu origen."></div></section>
        <section id="selected-agency" class="surface mapa-section" aria-labelledby="selected-title" hidden><p class="eyebrow">AGENCIA SELECCIONADA</p><h2 id="selected-title"></h2><dl id="agency-details" class="agency-details"></dl><button id="calculate" class="primary" type="button" disabled>Calcular rutas</button><p class="mapa-note">Elige un punto de partida para calcular tu recorrido.</p></section>
        <section class="surface mapa-section" aria-labelledby="routes-title"><p class="eyebrow">03 · TU RECORRIDO</p><h2 id="routes-title">Compara las rutas</h2><p id="routes-status" class="mapa-note" role="status" aria-live="polite">Selecciona una agencia y un punto de partida.</p><div class="route-actions"><button id="fastest" type="button" class="ghost" disabled>Más rápida</button><button id="shortest" type="button" class="ghost" disabled>Más corta</button></div><div id="routes" class="routes-list"></div><p class="mapa-note">Comparamos las alternativas devueltas por OSRM. Los tiempos son estimados y no incluyen tráfico en tiempo real.</p></section>
      </div>
    </div>
    <noscript><p class="alert error">Activa JavaScript para consultar agencias, utilizar el mapa y calcular rutas.</p></noscript>
  </main>
</body>
</html>
