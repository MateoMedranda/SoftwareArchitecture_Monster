DIAGRAMAS DE SECUENCIA DE EUREKABANK

Abre 03_SECUENCIA.prj en PowerDesigner. 03_DIAGRAMA_SECUENCIA.prj contiene los mismos catorce modelos completos.

Se incluyen inicialización de clientes, acceso RESTful y SOAP, operaciones bancarias, conversión de monedas, pagos QR, historial y comprobantes, comercios, generación de QR, anulación, agencias y rutas.

Cada archivo puede contener varios escenarios. Despliega el modelo en el explorador de PowerDesigner para abrirlos. DS_PAGO_QR muestra el pago, el reintento y la concurrencia con la misma clave. DS_GESTION_COMERCIOS_QR muestra registro, generación de imagen y anulación. DS_AGENCIAS_RUTAS muestra catálogo, GPS, origen manual y errores de OSRM.

Los escenarios distinguen llamadas REST con JSON de llamadas SOAP con XML y Fault. Son alternativas, no llamadas consecutivas. Las flechas de retorno se muestran discontinuas.

La persistencia corresponde a MySQL. Frankfurter suministra tasas informativas; OSRM suministra rutas. Cerrar sesión borra la sesión local del cliente. Las operaciones financieras muestran confirmación y rollback sin saldos parciales.

Se mantienen las fuentes, colores y símbolos originales. Los nombres que hablaban de longitud, masa o temperatura se corrigieron para describir las funciones actuales.
