# Ticket Premium Monster — Java RESTful / MySQL

Proyecto independiente del examen .NET. Sigue la estructura de TG.2.3 EUREKABANK Java: Maven/Jakarta REST, cliente web JSF, escritorio Swing, consola Java y Android Java. Todos los clientes contienen código propio en ec.edu.monster.modelos, controladores, servicios, configuracion y vistas.

## Levantar todo

1. Iniciar Docker Desktop. Se utiliza MySQL 8.4 en localhost:3309 y Payara en localhost:9083, evitando el SQL Server del examen.
2. En PowerShell, desde la raíz, ejecutar: powershell -ExecutionPolicy Bypass -File ".\04. SERVIDOR\iniciar-proyecto.ps1". Java 17 y Maven deben estar instalados; el script acepta -JavaHome y -Maven si están en otra ruta. Con WAR/JAR ya compilados puede usarse -SinCompilar.
3. Abrir http://localhost:9083/TICKETPREMIUM_CLIWEB_RESTFUL/ cuando Payara haya desplegado los dos WAR. Salud REST: http://localhost:9083/TICKETPREMIUM_RESTFUL/api/health.
4. Escritorio: abrir su pom.xml en NetBeans y ejecutar TicketPremiumEscritorio. También java -jar "04. CLIESC/TICKETPREMIUM_CLIESC/target/TICKETPREMIUM_CLIESC_RESTFUL.jar".
5. Consola: abrir su pom.xml en NetBeans y ejecutar TicketPremiumConsola. También java -jar "04. CLICON/TICKETPREMIUM_CLICON/target/TICKETPREMIUM_CLICON_RESTFUL.jar". Primero pide iniciar sesión y luego permite comprar por opciones numeradas.
6. Android: abrir 04. CLIMOV/TICKETPREMIUM_CLIMOV en Android Studio con JDK17/SDK35. Compilar con gradlew.bat :app:assembleDebug. Instalar app/build/outputs/apk/debug/app-debug.apk. Botón ⚙ cambia y guarda la URL; en emulador 10.0.2.2, en teléfono la IP LAN de la PC. Teléfono y PC deben compartir red y el puerto 9083 debe ser accesible.

## Credenciales iniciales

MONSTER es administrador. CLIENTE1, CLIENTE2, CLIENTE3 y CLIENTE4 son clientes. Contraseña inicial para todos: MONSTER9. Se almacenan hashes PBKDF2 con sal. Nuevas altas reciben automáticamente el siguiente CLIENTEn.

## Archivos .env

- 03. BDD/Docker/.env: puerto/contraseña/usuario del MySQL local. Docker inicializa los scripts solo al crear un volumen nuevo. Cambiar la contraseña del archivo no modifica usuarios de una base ya creada.
- 04. SERVIDOR/TICKETPREMIUM/.env: MYSQL_HOST, MYSQL_PORT, MYSQL_USER, MYSQL_PASSWORD, MYSQL_SSL_MODE y MYSQL_DATABASE; PUBLIC_WEB_URL es la dirección de la web incrustada en QR. SERVICES_FIFA, SERVICES_BANCO y SERVICE_KEY enlazan los recursos internos. En Docker los overrides de docker-compose.payara.yml tienen prioridad; al cambiar a nube actualizar también esos overrides de host/puerto.
- Cada cliente .env: TICKETPREMIUM_API_URL. Para Android se carga al compilar; el botón ⚙ guarda una preferencia local con prioridad. En Payara Docker el cliente web utiliza el override interno localhost:8080 del compose.
- Las tres bases TicketPremiumDB, FifaDB y BancoDB deben existir en el mismo servidor MySQL: las ventas usan una sola transacción JDBC para inventario, crédito, factura y débito. Para MySQL en nube crear las tres bases con Manual/01-inicializar.sql, conceder permisos al usuario y usar MYSQL_SSL_MODE=REQUIRED (o VERIFY_IDENTITY con CA configurada). Este proyecto no usa SQL Server ni credenciales de AWS del examen.

## Probar la compra

1. Iniciar CLIENTE1/MONSTER9. Buscar un equipo, abrir partido futuro, seleccionar localidad y asientos libres e indicar ocupantes.
2. Revisar carrito y forma de pago: EFECTIVO aplica 12% de descuento y 15% IVA; CREDITO permite 3 a 18 cuotas, evaluando cupo real en BancoDB. CLIENTE1 y CLIENTE2 tienen movimientos iniciales para evaluar crédito; no se permite otro crédito mientras haya uno activo.
3. Web/móvil muestran equivalencia monetaria en el pago. Son cotizaciones informativas; la factura y débito se registran en USD. Requiere internet al proveedor Frankfurter.
4. Para QR elegir QR, generar código y escanear desde cámara con la misma cuenta autenticada. En web abrir Pago QR/Permitir cámara (localhost o HTTPS); en Android usar Leer QR. Seleccionar cuenta y confirmar expresamente. Se debita saldo y acredita TP-RECAUDACION con comprobante, factura y asientos en la misma transacción. Escanear por sí solo no cobra. El QR caduca en 5 minutos; reservas en 10. No es una simulación ni una pasarela externa.
5. Mis compras muestra factura, entradas, comprobante bancario o amortización. El carrito es local a cada cliente; las reservas y compras sí están centralizadas en MySQL.
6. Mapas en web/móvil: buscar estadio, tocar el mapa para establecer origen, arrastrar marcador o usar GPS y calcular ruta. Leaflet/OpenStreetMap/OSRM requieren internet. Si no hay conexión por carretera se muestra el error correspondiente.
7. MONSTER entra a Administración: Ver Partidos, Registrar Partido, editar equipos/fecha/estadio y eliminar cuando no existen ventas o reservas. Hay catálogos de estadios, localidades, países y clientes; roles/contraseñas no se cambian desde CRUD genérico. Reportes de ventas/ocupación.

Los 106 partidos iniciales están en 2027. Catálogo, reserva, QR y compra rechazan partidos cuya fecha ya pasó. No hay modo de pruebas ni saltos de esa regla. Escritorio y consola muestran compra/efectivo/crédito, sin mapa, QR o conversión.

## Estructura

01. UML: ERS, ECUD y diagramas de casos, actividad, secuencia, clases y arquitectura.
02. MER: esquema y relaciones MySQL.
03. BDD: Manual y Docker.
04. CLICON/TICKETPREMIUM_CLICON: Maven consola MVC.
04. CLIESC/TICKETPREMIUM_CLIESC: Maven Swing MVC.
04. CLIMOV/TICKETPREMIUM_CLIMOV: Android Java MVC.
04. CLIWEB/TICKETPREMIUM_CLIWEB: Maven JSF MVC.
04. SERVIDOR/TICKETPREMIUM: Maven WAR RESTful con recursos Ticket/FIFA/Banco, servicios y DAO.
05. DOCUMENTACION: manual y verificación. postman: colección REST.

## Desarrollo / despliegue

Maven Java17: mvn clean package en servidor y clientes. WAR de servidor TICKETPREMIUM_RESTFUL.war, WAR web TICKETPREMIUM_CLIWEB_RESTFUL.war. NetBeans reconoce los pom.xml; asociar Payara6/JakartaEE10. Si usa Payara local en otro puerto ajustar .env y URLs; desplegar servidor y web. No se requiere ejecutar un proceso por cliente.

Para actualizar WAR en Docker: compilar y docker compose -f "04. SERVIDOR/docker-compose.payara.yml" up -d --force-recreate. Revisar docker logs ticketpremium_java_payara. Detener con 04. SERVIDOR/detener-proyecto.ps1: mantiene datos.

