# Primer incremento de autenticación — propuesta asistida por IA

Conserva el esqueleto original, MySQL 8 y el contrato de rutas de E03 §8. Se han añadido RF-01 a RF-03 y una primera configuración de seguridad para RNF-03. Es código de desarrollo local pendiente de ejecutar en el equipo. No es una aplicación completa ni una configuración lista para producción.

## Arranque en Windows

1. Instalar JDK 17, Maven 3.9.x, MySQL 8 y Git. Comprobar `java -version`, `mvn -version`, `git --version` en PowerShell. Usar JDK 17 para reproducibilidad.
2. Ejecutar `db/schema.sql` **una única vez** en una base local vacía mediante MySQL Workbench o HeidiSQL conectado a MySQL 8. No a MariaDB. El script original no es idempotente. Si la BD ya existe, comprobar sus tablas; no borrarla sin autorización y copia de seguridad.
3. Con una cuenta administrativa MySQL crear una cuenta local de la aplicación (una sola vez), sustituyendo el marcador por una contraseña local no compartida:
   ```sql
   CREATE USER 'nekomori_app'@'localhost' IDENTIFIED BY 'SUSTITUIR_PASSWORD_LOCAL';
   GRANT SELECT, INSERT, UPDATE, DELETE ON nekomori.* TO 'nekomori_app'@'localhost';
   ```
4. Desde la raíz del proyecto (donde están `backend`, `db` y `docs`), copiar el ejemplo de configuración:
   ```powershell
   Copy-Item backend/src/main/resources/application-local.properties.example backend/src/main/resources/application-local.properties
   $bytes = New-Object byte[] 32
   $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $rng.GetBytes($bytes)
   $rng.Dispose()
   [Convert]::ToBase64String($bytes)
   notepad backend/src/main/resources/application-local.properties
   ```
   Pegar la contraseña local y la clave Base64 generada en el fichero real. No publicar ninguna de las dos ni capturas con ellas. Conservar la clave entre reinicios locales para no invalidar tokens. El fichero real está ignorado por Git; el `.example` no contiene secretos. Cada integrante configura su propia clave y sus credenciales locales.
5. Desde `backend` ejecutar `mvn test` (13 pruebas escritas; no requieren MySQL) y después `mvn spring-boot:run "-Dspring-boot.run.profiles=local"`. Las primeras descargas de Maven requieren Internet. No afirmar que las pruebas pasan hasta comprobar `BUILD SUCCESS`. Abrir `http://localhost:8080/api/health` en el navegador; se espera JSON `{"estado":"ok","app":"NekoMori"}`. El orden de campos puede variar.
6. Con el servidor en ejecución, abrir otro PowerShell en la raíz y ejecutar `powershell -NoProfile -ExecutionPolicy Bypass -File .\docs\probar-auth.ps1` (solo para este proceso y este script revisado). Deben aparecer 9 comprobaciones HTTP correctas. Se crea una cuenta ficticia nueva por ejecución. No imprime la contraseña ni el token. Verificar en MySQL:
   ```sql
   SELECT u.id, u.email, u.nombre_usuario,
          CHAR_LENGTH(u.contrasena_hash) AS longitud_hash,
          LEFT(u.contrasena_hash,4) AS prefijo_hash,
          m.nombre, m.hambre, m.higiene, m.animo, m.monedas
   FROM usuario u JOIN mascota m ON m.usuario_id=u.id
   WHERE u.email LIKE 'neko-%@example.org';
   ```
   Se espera un hash BCrypt de 60 caracteres (prefijo como `$2a$`) y mascota Neko con 50/50/50 y 0 monedas. No mostrar el hash completo. Eliminar únicamente las cuentas ficticias propias si es necesario, nunca cuentas ajenas.
7. Detener servidor con Ctrl+C. Conservar las capturas del resultado real, sin secretos.

## Contrato JSON para Android (propuesta a acordar)

- `POST /api/auth/registro` público. Content-Type: application/json. Campos exactos: `email`, `nombreUsuario`, `contrasena`, `fechaNacimiento` (ISO AAAA-MM-DD). Ejemplo ficticio:
  ```json
  {"email":"demo@example.org","nombreUsuario":"demo","contrasena":"PruebaNeko123!","fechaNacimiento":"2000-01-01"}
  ```
  201 `{"id":1,"nombreUsuario":"demo"}` (id variable); 400 datos inválidos/menor de 14; 409 duplicado. El nombre inicial de mascota es Neko, valores del esquema original.
- `POST /api/auth/login` público. `{"email":"demo@example.org","contrasena":"PruebaNeko123!"}`. 200 `{"token":"<JWT>"}`; 401 credenciales incorrectas; 400 si JSON/campos inválidos. Enviar contraseña de registro y login solo por HTTPS fuera de pruebas locales.
- `GET /api/health` público. 200. Las otras rutas `/api/**` requieren `Authorization: Bearer <JWT>` y token válido. No enviar cabecera con token antiguo a registro/login. Los endpoints de mascota y demás módulos no se han implementado aún: con token válido pueden devolver 404.
- Errores de negocio devuelven `{"mensaje":"..."}`. Los 401 del filtro de seguridad pueden no tener JSON. Android debe contemplar ambos casos. Token firmado HS256, emisor nekomori, sujeto ID del usuario y caducidad 1 hora; Android debe pedir login de nuevo al caducar. No guardar datos personales ni contraseña dentro del JWT.
- Emulador Android Studio: URL base `http://10.0.2.2:8080/` (localhost del PC visto desde el emulador); declarar permiso INTERNET y permitir HTTP solo en configuración de depuración si es necesario. Para el despliegue usar HTTPS. No publicar el servidor de desarrollo en Internet.

## Qué estudiar

`Usuario` representa una fila; `UsuarioRepository` genera consultas JPA a partir de nombres de métodos. La consulta nativa de alta de mascota usa parámetros y los valores DEFAULT del SQL. `AuthDtos` limita los campos de entrada/salida; no se devuelve la entidad con el hash. `AuthController` recibe JSON y valida; `AuthService` aplica edad, unicidad, BCrypt y alta transaccional; `JwtService` firma el token; `SecurityConfig` protege el resto de rutas y valida firma, emisor y tiempos; `ApiExceptionHandler` traduce errores HTTP. El servicio crea usuario y mascota en una transacción para evitar una cuenta sin mascota si falla el segundo INSERT.

`mvn test` ejecuta pruebas unitarias con repositorio simulado y pruebas HTTP con MockMvc más comprobación de JWT real. No comprueba MySQL real ni el cliente Android. Las pruebas del script + SQL comprueban integración local cuando se ejecuten. La clave fija de `AuthWebTest` es únicamente para ese test.

Decisiones nuevas: contraseña de mínimo 8 caracteres y máximo 72 bytes UTF-8 (límite BCrypt), edad calculada con zona Europe/Madrid, token de una hora, mascota inicial Neko. Consensuar estas decisiones con el grupo y reflejarlas en E03. Se conserva Spring Boot 3.3.5 del esqueleto para evitar cambiar el proyecto de base; antes de un despliegue real, actualizar a una versión mantenida, revisar dependencias y añadir HTTPS, limitación de intentos, política de sesión/revocación y pruebas de autorización por usuario. El cierre de sesión en Android aún no está hecho. Los tokens ya emitidos no se revocan al cerrar sesión localmente. La eliminación de cuenta, tienda, mascota, historia y protectoras están pendientes.
