(function () {
    "use strict";

    function iniciarMapa() {
        const contenedor = document.getElementById("stadium-map");
        const datos = document.getElementById("map-data");
        const estado = document.getElementById("map-status");
        if (!contenedor || !datos) return;

        if (!window.L || !window.ticketMap) {
            if (estado) estado.textContent = "No se pudo cargar el mapa. Comprueba tu conexión a Internet y vuelve a cargar la página.";
            return;
        }

        try {
            window.ticketMap.init(JSON.parse(datos.textContent));
            window.requestAnimationFrame(function () {
                window.ticketMap.map.invalidateSize();
            });
        } catch (error) {
            if (estado) estado.textContent = "No se pudo inicializar el mapa. Vuelve a cargar la página.";
            console.error("No se pudo inicializar el mapa de estadios.", error);
        }
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", iniciarMapa, { once: true });
    } else {
        iniciarMapa();
    }
}());
