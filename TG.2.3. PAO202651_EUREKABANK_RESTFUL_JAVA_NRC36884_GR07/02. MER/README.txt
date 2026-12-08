MER vigente: 8 tablas, 68 columnas y 9 relaciones del DDL del taller.

Abrir MER_EUREKABANK_MASHUP.html para seleccionar tablas, consultar su SQL y
cambiar zoom. SVG y PNG son las versiones de imagen. Funcionan sin Internet.

Modelos PowerDesigner alineados:
  MER_EUREKABANK_TALLER_FISICO.pdm
  MER_EUREKABANK_TALLER_LOGICO.ldm
  MER_EUREKABANK_TALLER_CONCEPTUAL.cdm

01_MER.prj apunta a estos tres modelos. Los modelos sin TALLER son anteriores;
el fisico antiguo estaba abierto y bloqueado y no se sobrescribio.

El DDL autoritativo es ../03. BDD/EUREKABANK_MASHUP.sql, extraido del documento.
Los modelos tienen el perfil visual heredado MySQL 5.0 de PowerDesigner 16.1;
no generar el SQL de despliegue MySQL 8.4 a partir de ese perfil antiguo.

No hay vistas ni tablas auxiliares. Agencias contiene directamente nombre,
direccion, provincia, coordenadas, horario, servicios y estado. QR se mantiene
con establecimientos, codigos_qr y pagos. No hay tablas de tasas o de control.

actualizar_mer.py regenera los modelos TALLER y la vista HTML desde el SQL y
el manifiesto ../03. BDD/especificacion_taller.json. Requiere Python y lxml.
Los originales anteriores al Mashup se conservaron en respaldo_pre_mashup.
