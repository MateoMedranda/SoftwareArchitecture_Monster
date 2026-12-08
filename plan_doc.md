# Plan: Completar manual SOAP_EUREKABANK_JAVA_SOAP_GR07

## Objetivo
Completar el manual `05. DOCUMENTACION/SOAP_EUREKABANK_JAVA_SOAP_GR07.docx` del proyecto `TG.1.1. PAO202651_EUREKABANK_SOAP_JAVA_NRC36884_GR07`, adaptando las explicaciones al sistema real y generando las tablas de código Java para cada componente, manteniendo el formato existente (SOAP, MVC, tablas con borde y fuente Courier New).

## Alcance y límites
- Editar únicamente documentación/manual y el script auxiliar `conv_a_word_java.py` (o una copia parametrizada).
- No modificar código fuente en `04. SERVIDOR`, `04. CLIESC`, `04. CLICON`, `04. CLIWEB`, `04. CLIMOV`.
- Mantener SOAP, MVC y el formato de manual actual; solo cambiar texto explicativo y títulos de tablas de código.

## Mapeo de carpetas a sufijo de tabla
| Carpeta | Sufijo de título |
| --- | --- |
| `04. SERVIDOR` | Servidor |
| `04. CLIESC` | Cliente Escritorio |
| `04. CLICON` | Cliente Consola |
| `04. CLIWEB` | Cliente Web |
| `04. CLIMOV` | Cliente Movil |

## Orden de generación (respeta el orden de títulos del manual)
1. Servidor
2. Cliente Escritorio
3. Cliente Consola
4. Cliente Web
5. Cliente Movil

## Tareas
1. Hacer copia de respaldo del manual actual.
2. Revisar el manual sección por sección y marcar textos genéricos/placeholders que deban adaptarse al sistema (login, cuentas, transacciones, disponibilidad, pertenencia, roles, MVC).
3. Adaptar el texto explicativo de cada sección al sistema real, conservando encabezados, figuras, tablas y estilo; solo cambiar el contenido textual.
4. Actualizar `conv_a_word_java.py` para aceptar parámetros de sufijo y número inicial de tabla (o crear un wrapper), manteniendo Courier New 8pt, fondo D9D9D9 y `Table Grid`.
5. Normalizar el sufijo base a `Cliente Escritorio` (capitalización exacta) para el caso por defecto.
6. Generar tablas de código por carpeta, en el orden definido, usando solo las fuentes Java de `src/main/java` (servidor/escritorio/consola/web) y `app/src/main/java` (móvil).
7. Insertar las tablas generadas en las secciones correspondientes del manual, manteniendo el orden de títulos y numeración global continua.
8. Actualizar el índice de tablas y las referencias cruzadas si cambia la numeración.
9. Validar el documento final: abrir el `.docx`, verificar encabezados, orden de secciones, sufijos de tabla, numeración continua y ausencia de textos genéricos sin adaptar.

## Riesgos y consideraciones
- El script recorre recursivamente todos los `.java`; conviene filtrar a código fuente para evitar incluir clases generadas o de prueba si no corresponden a la narrativa.
- La numeración de tablas debe ser global; ejecutar el script por carpeta sin control de contador reiniciaría la numeración.
- Algunos nombres de clases incluyen caracteres acentuados; verificar codificación UTF-8 al generar tablas.
- Las rutas contienen espacios; usar rutas entrecomilladas o variables en el script.

## Validación
- Revisión manual del `.docx` renderizado.
- Verificación de títulos de tabla: `Tabla N. Clase X - <Sufijo>`.
- Verificación de que cada sección cliente/servidor tenga su bloque de código correspondiente.
- Verificación de que no queden referencias a `Cliente escritorio` en secciones que correspondan a otro cliente.
