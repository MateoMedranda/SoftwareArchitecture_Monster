# Crear la base con Docker

Abre una terminal en esta carpeta y ejecuta:

```powershell
docker compose up -d --wait
```

Docker inicia MySQL 8.0 en el contenedor `eurekabank_rest_mysql`. La conexión desde Windows es `127.0.0.1:3308`, la base es `eurekabank_db` y el usuario de la aplicación es `MONSTER`. Las contraseñas y el puerto de MySQL están en `.env`.

La primera vez se ejecutan los dos archivos SQL: se crean las 11 tablas, se cargan los datos de demostración y se dejan los permisos necesarios para Java. SOAP y RESTful usan la misma base.

Si el volumen ya tiene una base, sus datos se conservan. Los SQL de inicio solo se ejecutan cuando el volumen está vacío.

## Empezar de nuevo

Estos comandos borran la base compartida y todos sus datos. Úsalos solo cuando quieras recuperar los datos iniciales:

```powershell
docker compose down -v
docker compose up -d --wait
```

Para detener MySQL sin borrar los datos:

```powershell
docker compose stop
```

En la banca puedes entrar con `MONSTER` / `MONSTER9` o `CLIENTE1` / `Cliente1*2026`. Este Compose administra únicamente MySQL; no cambia el puerto de Payara.
