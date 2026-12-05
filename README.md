# FAC Gestión Deportiva – Microservicio de seguridad (ms_security)

El frontend está en su propio repositorio:
https://github.com/Cherrysoospace/FAC-gestionDeportiva-vistas

## Docker

Construir la imagen (contexto `backend/`):

```bash
docker build -t fac-ms-security ./backend
```

Ejecutar (las variables llegan en runtime; ver `backend/src/main/resources/application.properties.example`):

```bash
docker run --rm --env-file backend/.env -p 8181:8181 \
  -v ms_security_photos:/app/uploads/profile-photos fac-ms-security
```

Notas:
- La imagen nunca incluye secretos: `JWT_SECRET`, `DB_*`, `MAIL_*` y las contraseñas seed (`SEED_*`) deben definirse en el env-file o en el compose.
- Dentro de docker-compose, `DB_URL` debe apuntar al servicio MySQL (p. ej. `jdbc:mysql://mysql:3306/...`), no a `localhost`, y `CORS_ALLOWED_ORIGINS` al origen del frontend.
- Las fotos de perfil se guardan en `/app/uploads/profile-photos`; móntalo como volumen para persistirlas.

## Ejecución con Docker (sistema completo)

El `docker-compose.yml` de esta carpeta levanta los tres repos con un solo comando: `mysql-security`,
`mysql-sports` (dos bases separadas, con volumen y healthcheck), `ms-security` (8181),
`ms-sports-migrations` (aplica las migraciones y termina), `ms-sports` (3001, también los sockets de la
pizarra y del chat), `frontend` (3000) y `simulator` (perfil `simulador`, no arranca por defecto).

### Requisitos

- Docker Desktop (o Docker Engine) con Compose v2: `docker compose version`.
- Los tres repos clonados como carpetas hermanas:
  ```text
  Desktop/
    Proyecto-FAC-gestionDeportiva/      (este repo: ms_security + docker-compose.yml)
    FAC-ms_sports/ms-sports/            (ms-sports)
    FAC-gestionDeportiva-vistas/        (frontend)
  ```
  Si tus carpetas se llaman distinto, cambia `MS_SPORTS_DIR` y `VISTAS_DIR` en el `.env`.
- Puertos libres: 3000, 3001, 8181, 3307 y 3308.

### Primer arranque

```bash
cp .env.docker.example .env      # llena las claves (el .env no se sube a git)
docker compose up --build        # o -d para dejarlo en segundo plano
```

Cuando todo esté `healthy` (`docker compose ps`):

- Frontend: http://localhost:3000 (usuario sembrado `admin@uc.edu.co` con la clave `SEED_ADMIN_PASSWORD`).
- ms-sports: http://localhost:3001/gestion-deportiva/health
- ms_security: http://localhost:8181

Datos de ejemplo de deportes (opcional, una vez):

```bash
docker compose run --rm ms-sports-migrations npm run seed:sports
```

### Simulador de posiciones (HU-GC-09)

```bash
docker compose --profile simulador run --rm simulator <matchId>
# o con SIMULATOR_MATCH_ID en el .env:
docker compose --profile simulador up simulator
```

### Logs, reinicio y limpieza

```bash
docker compose logs -f ms-sports          # logs de un servicio (ms-security, frontend, ...)
docker compose restart ms-sports          # reiniciar un servicio
docker compose up -d --build frontend     # reconstruir tras cambiar código o NEXT_PUBLIC_*
docker compose down                       # detener (conserva las bases)
docker compose down -v                    # reiniciar desde cero: borra bases y fotos
```

Notas:

- Entre contenedores se usan los nombres de servicio (`http://ms-security:8181`); las `NEXT_PUBLIC_*`
  las usa el navegador y por eso van con `localhost`. Se incrustan al compilar el frontend: si las
  cambias, reconstruye `frontend`.
- Pagos con ePayco: ePayco debe alcanzar `EPAYCO_CONFIRMATION_URL` desde internet. Expón ms-sports con
  `ngrok http 3001` y pon la URL https de ngrok (ver `.env.docker.example`).
