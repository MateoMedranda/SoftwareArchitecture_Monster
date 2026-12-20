# Casos de uso detallados

CU01 Iniciar sesión: credenciales correctas generan token con rol; credenciales erróneas rechazan acceso.
CU02 Comprar: consultar partido futuro, escoger asientos y ocupantes, revisar totales, elegir efectivo/crédito/QR, confirmar; venta atómica y factura. Conflicto de asiento revierte operación completa.
CU03 Crédito: verificar cliente bancario/edad/género/depósitos/saldo/ausencia de crédito activo, calcular cupo y amortización; si no califica mostrar motivo.
CU04 QR: generar y reservar, escanear con cámara, validar propietario/vigencia, elegir cuenta propia y confirmar; débito/crédito/comprobante/factura únicos. Reintento devuelve factura original.
CU05 Administrar: MONSTER registra/edita partidos y estadio; sincroniza catálogo FIFA. Eliminar solo sin ventas o reservas.
CU06 Mapas: buscar estadio y elegir origen con clic/GPS, trazar ruta real o informar falta de conexión vial.
CU07 Cotizar: convertir el total USD a moneda elegida usando tipo de cambio del proveedor.

