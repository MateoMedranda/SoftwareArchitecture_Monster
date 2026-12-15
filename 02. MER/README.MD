## Modelos MER generados

Se generaron los modelos conceptual (`.cdm`) y lógico (`.ldm`) a partir de los modelos físicos (`.pdm`) de esta carpeta:

- `MODELO FISICO BANCO DB.pdm` → `MODELO CONCEPTUAL BANCO DB.cdm` y `MODELO LOGICO BANCO DB.ldm`
- `MODELO FISICO FIFA.pdm` → `MODELO CONCEPTUAL FIFA.cdm` y `MODELO LOGICO FIFA.ldm`
- `MODELO FISICO MASHUPS.pdm` → `MODELO CONCEPTUAL MASHUPS.cdm` y `MODELO LOGICO MASHUPS.ldm`
- `MODELO FISICO TICKET PREMIUM.pdm` → `MODELO CONCEPTUAL TICKET PREMIUM.cdm` y `MODELO LOGICO TICKET PREMIUM.ldm`

### Solución al error de PowerDesigner

En `Generate Conceptual Data Model` o `Generate Logical Data Model`:

1. Abrir la pestaña **Detail**.
2. Desmarcar **Check model**.
3. Volver a **General**, asignar el nombre del modelo y generar.
4. Guardar el resultado como archivo `.cdm` o `.ldm` dentro de esta carpeta.

La validación automática bloqueaba la generación del modelo bancario por campos `IDENTITY/AUTO_INCREMENT` presentes en el PDM. Desactivar esa validación permite conservar la estructura y relaciones definidas en los modelos físicos; no modifica los archivos `.pdm` originales.

`MODELO FISICO.pdb` se conserva como archivo auxiliar y no fue utilizado como fuente de generación.
