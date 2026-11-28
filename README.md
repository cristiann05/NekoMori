# 🐱 NekoMori – Un amor virtual, una ayuda real

Aplicación Android con una mascota virtual (un gato) y una historia interactiva, conectada a protectoras de animales. Los datos de protectoras y animales son **ficticios**; no hay pasarela de pago real.

> Proyecto Intermodular · 2.º DAM · curso 2026/2027 · **Grupo 8**

## Equipo

| Integrante | Responsabilidad |
|---|---|
| Cristian Ayala Sánchez | Historia (capítulo 1 en JSON) y pantalla de la mascota |
| María Isabel | Proyecto Android Studio, navegación inferior y pantallas según los diseños de Figma |
| Manuel | Backend (API REST): registro e inicio de sesión |

## Tecnologías

- **App**: Android (Kotlin, vistas XML)
- **Backend**: Java 17 + Spring Boot 3.3 (Spring Web y Spring Data JPA)
- **Base de datos**: MySQL 8
- **Gestión**: Trello (tareas) y GitHub (código)

## Estructura del repositorio

```
NekoMori/
├── app/        Proyecto Android (Kotlin + XML)
│   └── src/main/
│       ├── assets/capitulo1.json            Historia del capítulo 1
│       ├── java/es/nekomori/                Mascota.kt, MascotaFragment.kt
│       └── res/layout/fragment_mascota.xml  Pantalla de la mascota
├── backend/    API REST (Spring Boot)
├── db/         schema.sql: tablas y datos de prueba ficticios
└── docs/       Notas, guion de capítulos y diseños exportados
```

## Estado actual

- [x] Esqueleto del backend con `/api/health`, entidad `Usuario` y repositorio
- [x] Esquema MySQL: usuario, mascota, artículo, inventario, progreso de historia, protectora y animal
- [x] Capítulo 1 de la historia en JSON
- [x] Pantalla de la mascota (estado: hambre, higiene, ánimo y monedas) con datos locales
- [ ] Registro e inicio de sesión (API + pantalla + base de datos)
- [ ] Proyecto Android con navegación inferior y pantallas vacías
- [ ] Lector del JSON de historia en la app
- [ ] Tienda, inventario, protectoras y donaciones simbólicas

## Cómo arrancar el backend

1. Instalar **JDK 17** o superior, **Maven** y **MySQL 8**.
2. Crear la base de datos:
   ```bash
   mysql -u root -p < db/schema.sql
   ```
3. Crear `backend/src/main/resources/application-local.properties` con tus credenciales (está en `.gitignore`, no se sube):
   ```properties
   spring.datasource.username=TU_USUARIO
   spring.datasource.password=TU_CONTRASENA
   ```
4. Desde `backend/`:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```
5. Comprobar: <http://localhost:8080/api/health> → `{"estado":"ok","app":"NekoMori"}`

Tests: `mvn test` (desde `backend/`).

## Cómo abrir la app

1. Abrir en Android Studio el proyecto de la carpeta `app/` (Empty Views Activity, Kotlin, paquete `es.nekomori`).
2. Los ficheros de `app/src/main/` ya incluyen la clase `Mascota`, su pantalla y el capítulo 1; al integrarlos con el proyecto de Android Studio, mantener esas rutas.

## Formato de la historia (`capitulo1.json`)

Cada capítulo es un conjunto de **nodos**. Cada nodo tiene un `texto` y una lista de `opciones`:

| Campo | Significado |
|---|---|
| `inicio` | Id del primer nodo |
| `nodos.<id>.texto` | Texto que se muestra |
| `opciones[].siguiente` | Id del nodo al que lleva la opción |
| `opciones[].efecto` | Cambios en la mascota (`hambre`, `higiene`, `animo`) |
| `opciones[].decision` | Se guarda en `progreso_historia.decision` |
| `nombrar_mascota` | `true` si en ese nodo el jugador pone nombre al gato |
| `final` / `recompensa` | Nodo final del capítulo y monedas que se ganan |

## Base de datos

`mascota` guarda `hambre`, `higiene`, `animo` (0-100) y `monedas`; `articulo` define comida y objetos con su efecto. Ver `db/schema.sql`.

## Reglas de trabajo

- Commits pequeños y frecuentes, con mensaje claro (`backend: añade entidad Usuario`).
- Cada integrante trabaja con su usuario de GitHub; las tareas se llevan en Trello.
- No subir contraseñas ni `application-local.properties`.
- El uso de IA se declara en el Anexo II de la memoria.
