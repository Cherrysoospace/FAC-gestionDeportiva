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
