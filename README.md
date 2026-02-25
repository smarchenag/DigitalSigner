# 🔐 DigitalSigner

   Sistema de **firma digital** basado en microservicios, construido con Java 17 y Spring Boot.
   Permite gestionar claves criptográficas, subir archivos y firmar/verificar documentos digitalmente
   usando algoritmos RSA y ECDSA.

   ---

   ## 🏗️ Arquitectura


  SignerSystem/ ├── auth-service/ → Autenticación y autorización (Spring Security + WebFlux) └── digital-signer/ → Gestión de claves, archivos y firmas digitales


   Ambos servicios son **reactivos** (Spring WebFlux + R2DBC) y se comunican
   a través de HTTP, con bases de datos PostgreSQL independientes.

   ---

   ## 🧰 Stack Tecnológico

   | Componente        | Tecnología                          |
   |-------------------|-------------------------------------|
   | Lenguaje          | Java 17                             |
   | Framework         | Spring Boot 3.5.11                  |
   | Programación      | Reactiva — Spring WebFlux + R2DBC   |
   | Seguridad         | Spring Security                     |
   | Criptografía      | BouncyCastle (RSA / ECDSA)          |
   | Base de datos     | PostgreSQL 15                       |
   | Build             | Gradle (multi-project)              |
   | Infraestructura   | Docker + Docker Compose             |

   ---

   ## 🚀 Inicio Rápido

   ### Prerrequisitos
   - Java 17+
   - Docker & Docker Compose

   ### Levantar infraestructura

   ```bash
   docker-compose up -d

  Esto levanta:

  ┌────────────────┬────────┬───────────────────────────────┐
  │ Contenedor     │ Puerto │ Descripción                   │
  ├────────────────┼────────┼───────────────────────────────┤
  │ auth-db        │ 5439   │ PostgreSQL para AuthService   │
  ├────────────────┼────────┼───────────────────────────────┤
  │ signer-db      │ 5438   │ PostgreSQL para DigitalSigner │
  ├────────────────┼────────┼───────────────────────────────┤
  │ auth-service   │ 8081   │ Servicio de autenticación     │
  ├────────────────┼────────┼───────────────────────────────┤
  │ digital-signer │ 8080   │ Servicio de firma digital     │
  ├────────────────┼────────┼───────────────────────────────┤
  │ pgAdmin        │ 7766   │ Administración de BD          │
  └────────────────┴────────┴───────────────────────────────┘

  Compilar y ejecutar

   # Compilar todos los servicios
   ./gradlew build

   # Ejecutar un servicio específico
   ./gradlew :auth-service:bootRun
   ./gradlew :digital-signer:bootRun

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  📡 API Reference — Digital Signer (localhost:8080)

  Archivos

  ┌────────┬───────────────────┬──────────────────┐
  │ Método │ Endpoint          │ Descripción      │
  ├────────┼───────────────────┼──────────────────┤
  │ POST   │ /api/files/upload │ Subir un archivo │
  └────────┴───────────────────┴──────────────────┘

   curl -X POST http://localhost:8080/api/files/upload \
     -F "file=@documento.pdf"

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  Claves Criptográficas

  ┌────────┬──────────────────────────┬─────────────────────────────┐
  │ Método │ Endpoint                 │ Descripción                 │
  ├────────┼──────────────────────────┼─────────────────────────────┤
  │ POST   │ /api/keys/generate/rsa   │ Generar par de claves RSA   │
  ├────────┼──────────────────────────┼─────────────────────────────┤
  │ POST   │ /api/keys/generate/ecdsa │ Generar par de claves ECDSA │
  └────────┴──────────────────────────┴─────────────────────────────┘

   # Generar claves RSA (2048 bits por defecto)
   curl -X POST "http://localhost:8080/api/keys/generate/rsa?keySize=2048&keyPairName=MiClave"

   # Generar claves ECDSA (curva secp256r1)
   curl -X POST "http://localhost:8080/api/keys/generate/ecdsa?curve=secp256r1"

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  Firma Digital

  ┌────────┬──────────────────────────────┬───────────────────────────────┐
  │ Método │ Endpoint                     │ Descripción                   │
  ├────────┼──────────────────────────────┼───────────────────────────────┤
  │ POST   │ /api/signature/sign/rsa      │ Firmar un archivo con RSA     │
  ├────────┼──────────────────────────────┼───────────────────────────────┤
  │ POST   │ /api/signature/sign/text/rsa │ Firmar texto con RSA (prueba) │
  ├────────┼──────────────────────────────┼───────────────────────────────┤
  │ POST   │ /api/signature/verify/rsa    │ Verificar una firma RSA       │
  └────────┴──────────────────────────────┴───────────────────────────────┘

   # Firmar archivo
   curl -X POST http://localhost:8080/api/signature/sign/rsa \
     -H "Content-Type: application/json" \
     -d '{"fileId": "1", "keyPairId": "1"}'

   # Firmar texto (útil para pruebas)
   curl -X POST http://localhost:8080/api/signature/sign/text/rsa \
     -H "Content-Type: application/json" \
     -d '{"text": "Documento importante"}'

   # Verificar firma
   curl -X POST http://localhost:8080/api/signature/verify/rsa \
     -H "Content-Type: application/json" \
     -d '{
       "text": "Documento importante",
       "signature": "<base64>",
       "publicKey": "<base64>"
     }'

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  🔒 Seguridad — Auth Service (localhost:8081)

  El servicio de autenticación protege todos los endpoints mediante Spring Security WebFlux.

  ┌────────────────┬─────────────┐
  │ Ruta           │ Acceso      │
  ├────────────────┼─────────────┤
  │ /api/auth/**   │ Público     │
  ├────────────────┼─────────────┤
  │ Cualquier otra │ Autenticado │
  └────────────────┴─────────────┘

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  🗄️ Administración de Base de Datos

  Accede a pgAdmin en http://localhost:7766

   Email:    admin@admin.com
   Password: admin123

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  📁 Estructura del Proyecto

   SignerSystem/
   ├── auth-service/
   │   └── src/main/java/com/security/
   │       ├── AuthServiceApplication.java
   │       └── config/SecurityConfig.java
   │
   ├── digital-signer/
   │   └── src/main/java/com/digitalSigner/
   │       ├── domain/service/
   │       │   ├── FileService.java
   │       │   ├── KeyPairService.java
   │       │   ├── SignatureService.java
   │       │   └── StorageService.java
   │       ├── infrastructure/
   │       │   ├── entrypoints/          ← Controllers REST
   │       │   └── drivenadapters/       ← R2DBC repositories
   │       └── util/crypto/
   │           ├── DigitalSignatureUtil.java
   │           └── KeyGeneratorUtil.java
   │
   ├── docker-compose.yaml
   ├── build.gradle
   └── settings.gradle
