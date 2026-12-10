-- MySQL ya creo MONSTER con la clave indicada en .env.
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'MONSTER'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON eurekabank_db.* TO 'MONSTER'@'%';
