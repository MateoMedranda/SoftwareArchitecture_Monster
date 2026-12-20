# Especificación de requisitos — TicketPremium

Actores: Cliente y Administrador. Autenticación por sesión Bearer, registro CLIENTEn y control de rol. Compra de entradas con ocupantes, asientos exclusivos, reserva temporal, efectivo/descuento, crédito/amortización y QR/débito real. Administración de partidos y catálogos. Reportes de ventas y ocupación. Mapas y conversión monetaria en web/móvil. Arquitectura MVC independiente por cliente, REST JSON HTTP y persistencia MySQL.

Reglas: partidos futuros; 30 entradas máximo; reserva 10 minutos; QR 5 minutos y propiedad del cliente; IVA15%, descuento efectivo12%; crédito3–18 cuotas, evaluación bancaria y un crédito activo por cliente. Operaciones financieras e inventario transaccionales e idempotentes. Contraseñas PBKDF2-SHA256 y sesiones con caducidad.

