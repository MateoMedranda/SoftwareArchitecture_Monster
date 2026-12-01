# Parte 3 de EurekaBank Agencias y rutas

El módulo combina las agencias almacenadas en MySQL con Leaflet, OpenStreetMap, la geolocalización del navegador y OSRM. El taller exige al menos cinco agencias con coordenadas válidas, entidad JPA, repositorio de agencias activas, servicio REST JSON, alternativas de ruta y selección por menor duración o distancia. La referencia es `01. UML/01. ERS/TALLER MASHUP EUREKABANK JAVA_MySQL.docx`, sección Parte práctica tres.

## Contrato de consulta

`GET /EUREKABANK-RESTFUL/api/agencias` es público, sin JWT. Devuelve HTTP 200 y un arreglo JSON de agencias activas con coordenadas válidas; si no hay coincidencias, devuelve `[]`. Cada elemento contiene `id` (BIGINT representado como entero int64), `codigo`, `nombre`, `direccion`, `ciudad`, `provincia`, `telefono`, `horario`, `servicios`, `latitud` y `longitud`. Los tres datos descriptivos opcionales pueden ser nulos. El contrato está en `04. SERVIDOR/EUREKABANK/src/main/webapp/openapi.yaml`.

Si la consulta no está disponible, devuelve HTTP 503 con JSON de error (`codigo`, `mensaje`, `detalle`), sin detalles de conexión ni trazas internas. No se publican campos administrativos. Esta consulta no registra ni modifica agencias; el caso MAP03 se prepara con una inserción controlada en una base de pruebas.

## Matriz funcional del taller

La tabla conserva los resultados esperados del taller. La sección Estado de verificación distingue los casos ejecutados de los pendientes. Registrar fecha, entorno, pasos, resultado observado y evidencia para cada ejecución.

| Caso | Acción o condición | Resultado esperado |
| --- | --- | --- |
| MAP01 | Abrir el módulo de agencias | Se muestra el mapa. |
| MAP02 | Consultar agencias | Se recuperan las agencias activas. |
| MAP03 | Registrar una agencia válida en la base de pruebas y actualizar | Aparece en la consulta y en el mapa. |
| MAP04 | Marcar una agencia como inactiva y actualizar | No aparece en el mapa. |
| MAP05 | Autorizar geolocalización | Se muestra la ubicación del cliente. |
| MAP06 | Denegar geolocalización | Se informa que no se obtuvo ubicación; se conserva el uso del mapa. |
| MAP07 | Seleccionar una agencia | Se muestran sus datos. |
| MAP08 | Calcular rutas | Se presentan las alternativas disponibles del proveedor. |
| MAP09 | Seleccionar la ruta más rápida | Se dibuja la alternativa con menor duración. |
| MAP10 | Seleccionar la ruta más corta | Se dibuja la alternativa con menor distancia. |
| MAP11 | Simular indisponibilidad del servicio de rutas | Se informa del error sin bloquear el sistema. |
| MAP12 | Preparar una agencia con coordenadas inválidas | Se excluye del resultado y se registra el problema. |

## Inicio del entorno local

Desde la raíz del repositorio, copiar `.development.env.example` a `04. SERVIDOR/.development.env` y completar la configuración local. El ejemplo usa MySQL en `127.0.0.1:3308`, base `eurekabank_db`; ajustar usuario, contraseña y secreto JWT para el entorno.

```powershell
Copy-Item -LiteralPath '.development.env.example' -Destination '04. SERVIDOR/.development.env'
& '.\04. SERVIDOR\iniciar-parte3.ps1' -JavaHome 'C:/Program Files/Java/jdk-25.0.4'
```

Si el archivo de configuración ya existe, editarlo en lugar de sobrescribirlo. El script admite `-PayaraHome`, `-Maven` y `-JavaHome` para instalaciones diferentes. Inicia Docker Compose, compila ambos WAR y crea o reutiliza el dominio local `target/parte3-domains/eurekabank-parte3`. Despliega en el puerto HTTP `18080`, con administración en `18048`.

- Interfaz: `http://localhost:18080/EUREKABANK_CLIWEB_RESTFUL/agencias`.
- API: `http://127.0.0.1:18080/EUREKABANK-RESTFUL/api/agencias`.
- Verificación de datos: `& '.\04. SERVIDOR\verificar-parte3.ps1'`. El script crea una agencia temporal, prueba su visibilidad y filtrado y la elimina en `finally`.
- Pruebas de selección de rutas: `node --test '04. CLIWEB/EUREKABANK_CLIWEB/src/test/js/mapa-core.test.cjs'`.

## Persistencia e integración con la base existente

`UnidadPersistenciaAgencias` implementa `PersistenceUnitInfo` y crea la unidad Hibernate `agenciasPU` programáticamente, sin `persistence.xml`. Usa transacciones `RESOURCE_LOCAL` y el `DataSource` existente. `PersistenciaAgencias` administra una fábrica compartida, crea un `EntityManager` para cada consulta y cierra la fábrica al detenerse la aplicación. La configuración `hibernate.hbm2ddl.auto=validate` valida el esquema; no crea ni modifica tablas.

La base del taller y el SQL antiguo de la parte bancaria tienen modelos diferentes. Esta entrega incorpora el catálogo público de agencias, accesible desde el inicio de sesión y el dashboard, sin modificar la autenticación existente ni presentar esa integración como una migración completa de la parte 1. El funcionamiento del catálogo se valida mediante su API pública.

## Ejecución y evidencias adicionales

1. Compilar el servidor y el cliente web y desplegarlos en Payara con el perfil de base de pruebas. Confirmar conexión JPA y datos cargados sin reiniciar ni borrar volúmenes ajenos a la prueba.
2. Consultar el endpoint sin `Authorization`: comprobar HTTP 200, `application/json`, estructura, coordenadas y correspondencia con las agencias activas de MySQL. Verificar que no aparezcan agencias inactivas ni campos administrativos.
3. Ejecutar MAP01–MAP12. Preparar MAP03, MAP04 y MAP12 únicamente en una base descartable o mediante cambios que puedan revertirse. Conservar sus valores originales y restaurarlos después.
4. Probar el servicio OSRM real y guardar estado HTTP, `code`, cantidad de rutas, distancias y duraciones. La petición usa coordenadas en orden **longitud,latitud**, `alternatives=true` y geometría GeoJSON. No asumir que cada par de puntos produce más de una ruta ni que existe información de tráfico en tiempo real.
5. Usar respuestas HTTP controladas para probar dos alternativas en las que menor distancia y menor duración correspondan a rutas diferentes. Probar también una única alternativa, arreglo vacío, respuesta no JSON, error HTTP y tiempo de espera. Las respuestas controladas permiten verificar la aplicación; no acreditan la disponibilidad real del proveedor.
6. Probar geolocalización permitida, denegada y con tiempo de espera. En un dispositivo remoto, usar HTTPS para las capacidades del navegador; comprobar la configuración efectiva del entorno.
7. Simular un fallo de consulta de agencias en el entorno de pruebas y comprobar HTTP 503 con JSON de error y mensaje recuperable en la interfaz. Distinguir este fallo de un resultado válido sin agencias (`200 []`).
8. Adjuntar capturas del mapa, marcadores, detalles y rutas; conservar las respuestas HTTP y registros de pruebas. Verificar que las coordenadas personales no queden en registros ni se almacenen permanentemente.

## Criterios de integración

La selección “más rápida” minimiza `duration` y “más corta” minimiza `distance` entre las alternativas entregadas por OSRM. Mostrar distancia, tiempo estimado y recorrido, sin prometer un óptimo global entre todas las rutas posibles. Informar al usuario de que el cálculo de rutas envía las coordenadas al proveedor externo; solicitar permiso para obtener su ubicación y ofrecer entrada manual.

El módulo debe representar datos descriptivos como texto para impedir inyección de HTML y mantener la atribución de OpenStreetMap. Un fallo del mapa, geolocalización o rutas debe permitir seguir consultando la información disponible.

## Estado de verificación

Verificación local realizada el 30 de noviembre de 2026:

| Comprobación | Resultado observado |
| --- | --- |
| Pruebas JavaScript de selección y validación de rutas | 10 de 10 aprobadas. |
| Compilación del servidor y cliente web | Ambos WAR compilados y desplegados en Payara. |
| API de agencias y persistencia | El backend desplegado devolvió ocho agencias activas. |
| MAP01 y MAP02 en Edge | Se visualizaron el mapa y las agencias del backend. |
| MAP05 y MAP06 en Edge | Se probaron permiso de ubicación concedido y denegado. |
| MAP07 en Edge | Se seleccionó una agencia y se mostraron sus datos. |
| MAP08 con OSRM real | Se obtuvo y dibujó una ruta de aproximadamente 69 km; el proveedor devolvió una alternativa para ese recorrido. |
| MAP08, MAP09 y MAP10 con respuestas controladas | Dos rutas permitieron comprobar selección por menor duración y menor distancia. |
| MAP11 en Edge | Se probó la indisponibilidad del servicio de rutas y su manejo en la interfaz. |
| MAP03, MAP04 con cambio de estado y MAP12 | Aprobados contra REST y MySQL reales: una agencia temporal apareció, se ocultó al desactivarla y se excluyó con latitud inválida; el registro se eliminó al terminar. |

El script de verificación terminó correctamente y comprobó que el catálogo volvió a sus ocho agencias activas después de limpiar el registro temporal. La exclusión de coordenadas inválidas registra el identificador de la agencia en el servidor.

Las pruebas con respuestas controladas verifican el comportamiento de la aplicación; la consulta real acredita la integración con OSRM para el recorrido observado. El caso de error 503 por indisponibilidad de MySQL no se provocó sobre el contenedor compartido. La base local Docker sirve para desarrollo; el requisito de MySQL en la nube requiere su propia evidencia de despliegue.
