# Verificación realizada

Servidor Maven WAR, web JSF WAR, escritorio Swing JAR y consola JAR: compilación correcta con JDK17. Android Java: assembleDebug correcto y APK generado en app/build/outputs/apk/debug/app-debug.apk.

42 comprobaciones REST y renderizado JSF, más 7 comprobaciones del flujo de compra web: iniciar sesión, buscar partido, abrir localidades/asientos, agregar asiento, revisar carrito, comprar y consultar ocupante en factura. Resultados JSON en postman/pruebas.

Se comprobaron contra MySQL real: roles, credenciales, partidos de 2027, administración y sincronización de inventario, reserva exclusiva, descuento e IVA, compra idempotente, privacidad de facturas, QR PNG, propiedad del QR, débito exacto y comprobante sin cobro duplicado, evaluación del cupo CLIENTE2 y amortización hasta saldo cero, rechazo de segundo crédito y partidos anteriores. La imagen QR se decodificó con ZXing y contiene la URL/token del pago. Conversión USD/EUR y una ruta por automóvil al Estadio Azteca respondieron desde los proveedores reales.

La consola ejecutable se inició contra el servidor y mostró el menú después de autenticar CLIENTE1. Las ventanas Swing y la cámara de un teléfono físico requieren comprobación interactiva; compilar el APK o decodificar su QR no verifica el hardware de la cámara.

Se retiraron exclusivamente los partidos y transacciones identificados como QA y se revirtieron sus movimientos bancarios. Estado final: 106 partidos en TicketPremiumDB y FifaDB, 24.380 asientos, sin facturas ni créditos de verificación. Saldos iniciales CLIENTE1 USD20.000 y CLIENTE2 USD10.000.

Los diagramas son fuentes Mermaid organizadas en las cinco categorías de UML. Los .prj/Workspace conservan el índice documental; no se han convertido a modelos .oom nativos ni verificado en PowerDesigner.
