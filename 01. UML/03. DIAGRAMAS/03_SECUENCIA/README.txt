DIAGRAMAS DE SECUENCIA DE TICKETPREMIUM Y FEDFUTBOL

Abre 03_SECUENCIA.prj en PowerDesigner. 03_DIAGRAMA_SECUENCIA.prj contiene los mismos catorce modelos completos.

Se incluyen inicialización de clientes, autenticación RESTful, catálogo de
partidos y localidades, consulta de asientos, compra, facturación, crédito,
reportes, pagos QR, conversión de monedas y rutas a estadios.

Cada archivo puede contener varios escenarios. Despliega el modelo en el
explorador de PowerDesigner para abrirlos. DS_PAGO_QR muestra la intención de
pago, el callback, el reintento y la concurrencia. DS_AGENCIAS_RUTAS representa
estadios, GPS, origen manual y errores de OSRM.

Los escenarios muestran llamadas REST con JSON, respuestas HTTP y errores 400,
401 y 409. Las flechas de retorno se muestran discontinuas.

La persistencia corresponde a MySQL. FedFutbol suministra partidos,
localidades y disponibilidad; Frankfurter suministra tasas informativas y
OSRM suministra rutas. Cerrar sesión borra la sesión local del cliente. Las
compras y reservas muestran confirmación y rollback sin estados parciales.

Se mantienen las fuentes, colores y símbolos originales. Los nombres que hablaban de longitud, masa o temperatura se corrigieron para describir las funciones actuales.
