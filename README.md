# 🔐 SignerSystem

Sistema de **firma digital** basado en microservicios, construido con Java 17 y Spring Boot.
Permite gestionar claves criptográficas, subir archivos y firmar/verificar documentos digitalmente
usando algoritmos RSA y ECDSA.

---

## 🏗️ Arquitectura

```
SignerSystem/
├── AuthService/      → Autenticación y autorización (JWT con claves RSA + Spring WebFlux)
└── digitalSigner/    → Gestión de claves, archivos y firmas digitales
```

Ambos servicios son **reactivos** (Spring WebFlux + R2DBC), **independientes** entre sí
(cada uno con su propio Gradle build y Docker Compose), y se comunican mediante JWT:
el `AuthService` emite tokens firmados con RSA y el `digitalSigner` los valida
con la clave pública correspondiente.

---

## 🧰 Stack Tecnológico

| Componente        | Tecnología                        |
|-------------------|-----------------------------------|
| Lenguaje          | Java 17                           |
| Framework         | Spring Boot 3.5.11                |
| Programación      | Reactiva — Spring WebFlux + R2DBC |
| Seguridad         | Spring Security + JWT (RSA)       |
| JWT               | JJWT 0.12.6                       |
| Criptografía      | BouncyCastle 1.83 (RSA / ECDSA)   |
| Base de datos     | PostgreSQL 15                     |
| Build             | Gradle (proyectos independientes) |
| Infraestructura   | Docker + Docker Compose           |

---

## 🚀 Inicio Rápido

### Prerrequisitos
- Java 17+
- Docker & Docker Compose

### Levantar infraestructura

Cada servicio tiene su propio `docker-compose.yaml`. Levántalos de forma independiente:

```bash
# AuthService — base de datos + pgAdmin
cd AuthService
docker-compose up -d

# digitalSigner — base de datos + pgAdmin
cd digitalSigner
docker-compose up -d
```

#### Contenedores de AuthService

| Contenedor               | Puerto host | Descripción                    |
|--------------------------|-------------|--------------------------------|
| `authentication_signer_db` | 5444      | PostgreSQL (`authdb`)          |
| `auth_pg`                | 7711        | pgAdmin para AuthService       |

#### Contenedores de digitalSigner

| Contenedor         | Puerto host | Descripción                    |
|--------------------|-------------|--------------------------------|
| `digital_signer_db` | 5438       | PostgreSQL (`signer_db`)       |
| `signer_pg_admin`  | 7766        | pgAdmin para digitalSigner     |

### Compilar y ejecutar

```bash
# Dentro de cada directorio de servicio
./gradlew build
./gradlew bootRun
```

| Servicio       | Puerto |
|----------------|--------|
| AuthService    | 8080   |
| digitalSigner  | 9191   |

---

## 🔒 Auth Service (`localhost:8080`)

### Endpoints

| Método | Endpoint              | Acceso  | Descripción                          |
|--------|-----------------------|---------|--------------------------------------|
| POST   | `/api/auth/register`  | Público | Registrar nuevo usuario              |
| POST   | `/api/auth/login`     | Público | Iniciar sesión, obtener tokens       |
| POST   | `/api/auth/refresh`   | Público | Renovar access token con refresh token |
| POST   | `/api/auth/logout`    | Público | Revocar refresh token                |

### Ejemplos

```bash
# Registrar usuario
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "secret"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "secret"}'

# Renovar token
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken": "<refresh_token>"}'

# Logout
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Content-Type: application/json" \
  -d '{"refreshToken": "<refresh_token>"}'
```

### Tokens JWT

| Parámetro         | Valor                     |
|-------------------|---------------------------|
| Algoritmo         | RSA (claves PEM)          |
| Access token      | 15 minutos (900 s)        |
| Refresh token     | 7 días (604 800 s)        |
| Claims incluidos  | `sub` (userId), `username`, `roles`, `type` |

Los refresh tokens se persisten en BD y se invalidan al hacer logout o al rotar.

---

## 📡 Digital Signer (`localhost:9191`)

Todos los endpoints requieren autenticación mediante **Bearer Token** (JWT emitido por el AuthService).

```
Authorization: Bearer <access_token>
```

### Archivos

| Método | Endpoint           | Descripción                              |
|--------|--------------------|------------------------------------------|
| POST   | `/api/files/upload` | Subir un archivo (multipart/form-data)  |

```bash
curl -X POST http://localhost:9191/api/files/upload \
  -H "Authorization: Bearer <token>" \
  -F "file=@documento.pdf"
```

> Tamaño máximo de archivo: **500 KB**

### Claves Criptográficas

| Método | Endpoint                   | Descripción                  |
|--------|----------------------------|------------------------------|
| POST   | `/api/keys/generate/rsa`   | Generar par de claves RSA    |
| POST   | `/api/keys/generate/ecdsa` | Generar par de claves ECDSA  |

```bash
# Generar claves RSA (parámetros: keySize, keyPairName)
curl -X POST "http://localhost:9191/api/keys/generate/rsa?keySize=2048&keyPairName=MiClave" \
  -H "Authorization: Bearer <token>"

# Generar claves ECDSA (parámetro: curve)
curl -X POST "http://localhost:9191/api/keys/generate/ecdsa?curve=secp256r1" \
  -H "Authorization: Bearer <token>"
```

### Firma Digital

| Método | Endpoint                    | Descripción                       |
|--------|-----------------------------|-----------------------------------|
| POST   | `/api/signature/sign/rsa`   | Firmar un archivo con RSA         |
| POST   | `/api/signature/verify/rsa` | Verificar una firma existente     |

```bash
# Firmar archivo (body JSON: fileId y keyPairId)
curl -X POST http://localhost:9191/api/signature/sign/rsa \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"fileId": 1, "keyPairId": 1}'

# Verificar firma (query param: signatureId)
curl -X POST "http://localhost:9191/api/signature/verify/rsa?signatureId=1" \
  -H "Authorization: Bearer <token>"
```

La verificación devuelve:
```json
{
  "valid": true,
  "message": "...",
  "algorithm": "SHA256withRSA",
  "fileHash": "<sha256>",
  "signedAt": "..."
}
```

---

## 🗄️ Base de Datos

### AuthService (`localhost:5444` — `authdb`)

| Tabla            | Columnas principales                                              |
|------------------|-------------------------------------------------------------------|
| `users`          | id (UUID), email, password (BCrypt), roles, enabled, created_at  |
| `refresh_tokens` | id (UUID), user_id (FK), token, expires_at, revoked              |

### digitalSigner (`localhost:5438` — `signer_db`)

| Tabla              | Columnas principales                                                         |
|--------------------|------------------------------------------------------------------------------|
| `users`            | id (VARCHAR 36), username, created_at                                        |
| `key_pairs`        | id, user_id (FK), key_pair_name, algorithm, key_size, public_key, private_key, created_at |
| `uploaded_files`   | id, user_id (FK), original_name, storage_path, file_size, uploaded_at       |
| `signature_records`| id, file_id (FK), key_pair_id (FK), algorithm, file_hash, signature (Base64), created_at |

### pgAdmin

| Servicio       | URL                        | Email           | Password  |
|----------------|----------------------------|-----------------|-----------|
| AuthService    | http://localhost:7711      | admin@admin.com | admin123  |
| digitalSigner  | http://localhost:7766      | admin@admin.com | admin123  |

---

## 📁 Estructura del Proyecto

```
SignerSystem/
├── AuthService/
│   ├── docker-compose.yaml
│   ├── build.gradle
│   └── src/main/java/com/security/AuthService/
│       ├── AuthServiceApplication.java
│       ├── infrastructure/
│       │   ├── entrypoints/reactiveweb/
│       │   │   ├── controller/AuthController.java
│       │   │   └── dto/  (AuthResponse, LoginRequest, RegisterRequest, RefreshRequest)
│       │   ├── drivenadapters/r2dbc/
│       │   │   ├── entity/   (User, RefreshToken)
│       │   │   └── repository/ (UserRepository, RefreshTokenRepository)
│       │   └── security/
│       │       ├── AuthService.java
│       │       ├── config/SecurityConfig.java
│       │       ├── filter/JwtAuthenticationWebFilter.java
│       │       └── jwt/ (JwtService, RefreshTokenService)
│       └── resources/
│           ├── application.yaml
│           └── certs/ (private-key.pem, public-key.pem)
│
└── digitalSigner/
    ├── docker-compose.yaml
    ├── build.gradle
    └── src/main/java/com/digitalSigner/
        ├── DigitalSignerApplication.java
        ├── domain/service/
        │   ├── FileService.java
        │   ├── KeyPairService.java
        │   ├── SignatureService.java
        │   └── StorageService.java (interfaz)
        ├── infrastructure/
        │   ├── config/ (SecurityConfig, JwtAuthenticationFilter)
        │   ├── entrypoints/ (FileUploadController, KeyController, SignatureController)
        │   └── drivenadapters/
        │       ├── r2dbc/ (entidades y repositorios R2DBC)
        │       └── storage/LocalStorageService.java
        └── util/crypto/
            ├── DigitalSignatureUtil.java
            └── KeyGeneratorUtil.java
```
