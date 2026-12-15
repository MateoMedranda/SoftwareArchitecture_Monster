DIAGRAMAS DE ACTIVIDAD DE TICKETPREMIUM Y FEDFUTBOL

Abre 02_ACTIVIDAD.prj en PowerDesigner. 02_DIAGRAMA_ACTIVIDADES.prj contiene los mismos seis modelos completos.

Los modelos de inicio de sesión, compra y reserva conservan sus archivos.
Diagrama_Actividad_Transferencia representa facturación, crédito, pagos QR y
sincronización de disponibilidad. Diagrama_Actividad_Reporte_Movimientos
representa ventas, compras y comprobantes. Diagrama_Actividad_Mashup incluye
conversión de monedas, QR, mapas y rutas a estadios.

Despliega cada modelo en el explorador para ver sus diagramas internos. Las columnas muestran quién hace cada paso. Las salidas de las decisiones indican sus condiciones.

Se incluyen expiración de reservas QR, reintentos sin doble cobro, permisos,
falta de disponibilidad, rollback, fallo de cotización y ubicación manual
cuando no hay GPS. La conversión es informativa y no altera la factura. Los
estadios se leen de MySQL mediante JPA; las rutas se consultan a OSRM desde el
backend TicketPrem.

Los flujos aplican a Java RESTful con JSON, tanto en web como en móvil,
escritorio y consola. Se mantienen los colores, fuentes y tipos de símbolos
originales.
