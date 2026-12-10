# Modelos de PowerDesigner

Abre directamente el modelo que necesites:

- `MER_EUREKABANK.cdm`: modelo conceptual.
- `MER_EUREKABANK LOGICO.ldm`: modelo lógico.
- `MER_EUREKABANK FISICO.pdm`: modelo físico.

Los tres representan la misma base MySQL: 11 tablas, 72 columnas y 12 relaciones. Incluyen usuarios, cuentas, pagos QR y agencias.

Para crear y cargar la base, usa `../03. BDD/Manual` o `../03. BDD/Docker`.

PowerDesigner 16.1 muestra el perfil MySQL 5.0 que trae instalado. La estructura está ajustada a MySQL 8.0; usa los scripts de BDD para crear la base, en lugar de generar SQL con ese perfil antiguo.
