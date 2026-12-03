# Imagen multi-stage de producción para FAC-ms_security (Spring Boot 4 + Java 17).
# Las variables de entorno (SERVER_PORT, DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET,
# FIREBASE_PROJECT_ID, CORS_ALLOWED_ORIGINS, MAIL_*, PASSWORD_RESET_*, TWO_FACTOR_*,
# PROFILE_PHOTOS_DIR, DISCORD_*, SEED_ADMIN_PASSWORD, SEED_SIMULATOR_PASSWORD)
# llegan en runtime vía --env-file o docker-compose; nunca se copian a la imagen.
# IMPORTANTE: JWT_SECRET, DB_*, MAIL_* y las contraseñas seed deben definirse
# en el compose/env-file; los valores por defecto son solo para desarrollo.
# Firebase no requiere archivos de credenciales: solo valida tokens con las claves
# públicas de Google (JWKS) usando FIREBASE_PROJECT_ID.

# ---- Etapa build: compila y empaqueta el jar ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Capa cacheable de dependencias
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
# El application.properties real está en .gitignore (tiene secretos) y no existe en
# un clon limpio; se empaqueta el .example, que lee todo de variables de entorno.
RUN cp src/main/resources/application.properties.example src/main/resources/application.properties
RUN mvn -B -DskipTests package && cp target/*.jar /build/app.jar

# ---- Etapa runtime: solo JRE ----
FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app \
    && mkdir -p /app/uploads/profile-photos \
    && chown -R app:app /app

COPY --from=build --chown=app:app /build/app.jar /app/app.jar

ENV PROFILE_PHOTOS_DIR=/app/uploads/profile-photos
VOLUME ["/app/uploads/profile-photos"]

USER app
EXPOSE 8181
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
