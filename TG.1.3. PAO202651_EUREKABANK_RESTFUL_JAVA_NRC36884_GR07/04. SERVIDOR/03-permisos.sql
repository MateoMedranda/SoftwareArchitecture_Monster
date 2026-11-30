-- Solo para el contenedor local; no forma parte del esquema para RDS.
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'MONSTER'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON eurekabank_db.* TO 'MONSTER'@'%';
