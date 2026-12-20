# Pruebas de integración locales

Requieren el proyecto Java iniciado en localhost:9083, Node.js y las credenciales iniciales. Utilizan los partidos QA-JAVA / QA-PASADO y ejecutan compras reales únicamente sobre esos fixtures. No ejecutar contra una base de producción.

Desde esta carpeta:

1. node verificar.cjs
2. node verificar-web-compra.cjs
3. Retirar solo los fixtures y revertir sus débitos en el contenedor local del proyecto:

```powershell
Get-Content -Raw -LiteralPath '.\limpiar-solo-qa.sql' | docker exec -i ticketpremium_java_mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot'
```

La prueba inicial presupone los 106 partidos de la carga original y ausencia de crédito activo para CLIENTE2. La limpieza se limita a registros relacionados con los identificadores QA y los ocupantes/clave QA-JAVA; conserva las demás compras. Los JSON adjuntos registran la ejecución realizada durante la implementación.
