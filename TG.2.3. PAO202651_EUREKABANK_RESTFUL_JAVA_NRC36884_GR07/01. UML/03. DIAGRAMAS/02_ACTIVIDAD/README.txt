DIAGRAMAS DE ACTIVIDAD DE EUREKABANK

Abre 02_ACTIVIDAD.prj en PowerDesigner. 02_DIAGRAMA_ACTIVIDADES.prj contiene los mismos seis modelos completos.

Los modelos de inicio de sesión, depósito y retiro conservan sus archivos. Diagrama_Actividad_Transferencia incluye transferencia, pago QR y anulación. Diagrama_Actividad_Reporte_Movimientos incluye movimientos, historial y comprobantes QR. Diagrama_Actividad_Mashup incluye conversión de monedas, comercios y generación de QR, agencias y rutas.

Despliega cada modelo en el explorador para ver sus diagramas internos. Las columnas muestran quién hace cada paso. Las salidas de las decisiones indican sus condiciones.

Se incluyen cancelación del pago, reintento sin doble cobro, permisos, falta de fondos, rollback, fallo de cotización y ubicación manual cuando no hay GPS. La conversión es informativa y no mueve dinero. Las agencias se leen de MySQL mediante JPA; las rutas se consultan a OSRM desde la interfaz.

Los flujos aplican a Java RESTful y SOAP, tanto en web como en móvil. Se mantienen los colores, fuentes y tipos de símbolos originales.
