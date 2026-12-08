# Crear la base manualmente

Abre `01-inicializar.sql` en MySQL Workbench con una conexión de administrador y ejecuta el archivo completo.

El script borra `eurekabank_db`, crea sus 11 tablas y carga todos los datos de demostración. Úsalo cuando quieras empezar desde cero. También prepara el usuario de conexión `MONSTER`, con contraseña `MONSTER9`.

Datos de acceso a la banca:

- Administrador: `MONSTER` / `MONSTER9`.
- Cliente: `CLIENTE1` / `Cliente1*2026`.
- Cajero: `CAJERO1` / `Cajero1*2026`.

Se incluyen cinco cuentas, un comercio, tres códigos QR, un pago de ejemplo con sus dos movimientos y nueve agencias. Ocho agencias están activas y una está inactiva. Las contraseñas de la banca se guardan como hashes SHA-256, tal como requiere el servidor Java.

Puedes ejecutar este archivo tanto en un MySQL instalado en tu equipo como en el MySQL de Docker. Solo necesitas conectarte a la instancia correcta. SOAP y RESTful comparten esta base.
