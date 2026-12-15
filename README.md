# TicketPremium FIFA 2026 - Servicios RESTful Jakarta EE

Servicios desarrollados con **Jakarta EE 11** (JAX-RS + CDI + Jakarta
Persistence), empaquetados como WAR y ejecutables con Payara Micro. No se
despliegan en este momento; solo se valida la compilacion.

## Servicios

| Servicio | Carpeta | Puerto local | Base |
|----------|---------|--------------|------|
| FedFutbol (partidos) | `FedFutbol/` | 8082 | `defaultdb` |
| TicketPrem (tickets) | `TicketPrem/` | 8083 | `defaultdb` |

Ambos servicios comparten la misma base de datos y no colisionan porque usan
tablas con nombres distintos.

## Compilar

```powershell
cd FedFutbol
mvn clean package

cd ..\TicketPrem
mvn clean package
```

Artefactos:

- `FedFutbol/target/FedFutbol.war`
- `TicketPrem/target/TicketPrem.war`

## Base de datos

El esquema y los datos semilla estan en:

- `Scripts/00_UnifiedDB_MySQL.sql` (base unica `defaultdb`)

Para la prueba real en Aiven, configure `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`
(ver `.env.aiven.example`). Para pruebas locales con Docker:

```powershell
docker compose up -d --build
```

- FedFutbol (Payara HTTPS): `https://localhost:8181/FedFutbol/api/partidos`
- TicketPrem (Payara HTTPS): `https://localhost:8181/TicketPrem/api/partidos`
- phpMyAdmin: `http://localhost:8081`

### Payara local desde NetBeans y MySQL Aiven

FedFutbol y TicketPrem leen primero propiedades JVM y luego variables de entorno. La URL predeterminada es el endpoint JDBC de Aiven (`defaultdb`, TLS requerido); `DB_USERNAME` usa `avnadmin` por defecto y `DB_PASSWORD` debe configurarse antes de arrancar Payara. En PowerShell, para iniciar NetBeans con estas variables heredadas:

```powershell
$env:DB_URL = 'jdbc:mysql://mysql-28ed9d7e-arquitectura-7.k.aivencloud.com:10581/defaultdb?sslMode=REQUIRED&allowPublicKeyRetrieval=true&serverTimezone=UTC'
$env:DB_USERNAME = 'avnadmin'
$env:DB_PASSWORD = '<contraseña de Aiven>'
Start-Process 'C:\ruta\a\netbeans64.exe'
```

Detén primero las instancias de Payara/NetBeans ya abiertas y arráncalas desde esa sesión para que el proceso del servidor herede las variables. No guardes la contraseña en `persistence.xml`. La misma configuración también funciona definiendo variables de entorno antes de iniciar el servicio Payara en Docker.

## Especificaciones (Spec-Kit)

- `FedFutbol/spec/` y `TicketPrem/spec/`: alcance, plan, tareas y contrato API.
- `PLAN_IMPLEMENTACION.md`: plan general del proyecto.

### Payara Full en Docker

El archivo `docker-compose.payara.yml` reemplaza el contenedor Payara Full y conserva el nombre `arquitectura_payara`, la imagen `payara/server-full:latest`, los puertos `4848`, `9080:8080`, `8181` y la red Docker externa `arquitectura_network`. Despliega los WAR de `FedFutbol/target` y `TicketPrem/target` desde el workspace. Cada WAR incluye Connector/J y JPA recibe un `MysqlDataSource` con las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`; además, evita reutilizar el keystore de Payara como certificado cliente de Aiven. Primero vuelve a empaquetarlos y crea el archivo local de credenciales:

```powershell
Copy-Item .env.payara.example .env.payara
# Edita .env.payara con la nueva clave de Aiven y una nueva clave de Payara.
mvn -f FedFutbol/pom.xml package -DskipTests
mvn -f TicketPrem/pom.xml package -DskipTests
```

El contenedor actual tiene el mismo nombre y ocupa esos puertos. Reemplazarlo detiene ese Payara; su configuración y aplicaciones internas no tienen volúmenes persistentes según el Inspect revisado. Los WAR que levantará el contenedor nuevo son los dos archivos del workspace indicados arriba. Para reemplazarlo:

```powershell
docker rm -f arquitectura_payara
docker compose --env-file .env.payara -f docker-compose.payara.yml up -d
```

Al recrear Payara puede cambiar el certificado autofirmado de HTTPS. Si Java vuelve a mostrar PKIX, exporta el nuevo certificado desde `https://localhost:8181` e impórtalo al truststore del usuario. El `.env.payara` local está excluido de Git; no compartas sus secretos.

## Clientes

Los clientes web, móvil, consola y escritorio están en `Clientes/`. Sus URLs de Payara, configuración por plataforma y uso están documentados en [`Clientes/README.md`](Clientes/README.md).

## Nota

La prueba funcional de los endpoints queda pendiente para ejecucion manual.
