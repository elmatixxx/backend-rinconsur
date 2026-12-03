# Backend Rincón Sur Analytics (Spring Boot + Supabase)

API REST que consume la app Android **RinconSurAnalytics** mediante **Retrofit**.
Los datos se guardan en **PostgreSQL de Supabase**.

```
App Android (Compose + MVVM)  --Retrofit/JSON-->  Spring Boot :8080  --JDBC-->  Supabase PostgreSQL
```

## 1. Configurar la conexión a Supabase

En Supabase: botón **Connect** → pestaña **Session pooler** → copiar los datos JDBC.
Definir estas variables de entorno (en IntelliJ: *Run > Edit Configurations > Environment variables*):

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:postgresql://aws-0-sa-east-1.pooler.supabase.com:5432/postgres?sslmode=require` |
| `DB_USER` | `postgres.yldygvuouhgxugqxziiw` |
| `DB_PASSWORD` | contraseña de la base de datos (Settings → Database) |

> Se usa el *Session pooler* porque la conexión directa de Supabase solo funciona por IPv6.
> La *publishable key* de Supabase **no** se usa aquí: es para clientes que hablan directo con la API de Supabase.

## 2. Ejecutar

```bash
mvnw.cmd spring-boot:run      # Windows
./mvnw spring-boot:run        # Linux / Mac
```

Hibernate crea las tablas solo (`ddl-auto=update`) y `data.sql` carga los roles y un admin:
**admin@rinconsur.cl / admin123**

Desde el emulador Android la URL base es `http://10.0.2.2:8080/`.
Desde un celular físico: `http://IP_DE_TU_PC:8080/` (misma red WiFi).

## 3. Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/health` | Estado del backend y de la BD |
| GET | `/api/accesos?esComprador=` | Listar muestras (filtro opcional) |
| GET | `/api/accesos/{id}` | Ver una muestra |
| POST | `/api/accesos` | Crear muestra |
| PUT | `/api/accesos/{id}` | Editar muestra |
| DELETE | `/api/accesos/{id}` | Eliminar muestra |
| GET | `/api/accesos/estadisticas` | Totales para el Dashboard |
| GET/POST | `/api/usuarios` | Listar / registrar usuarios |
| GET/PUT/DELETE | `/api/usuarios/{id}` | Ver / editar / eliminar |
| POST | `/api/usuarios/login` | `{ "email": "...", "password": "..." }` |
| GET | `/api/tipo-usuarios` | Catálogo de roles |

Errores siempre con el mismo formato: `{ "timestamp", "status", "message", "errors" }`.

## 4. Pruebas unitarias

```bash
mvnw.cmd test
```

- `service/*Test`: lógica de negocio con **Mockito** (sin base de datos).
- `controller/*Test`: endpoints con **MockMvc** (`@WebMvcTest`), el service se simula con `@MockitoBean`.

## Estructura

`model` → `repository` → `service` → `controller`, más `dto` y `exception` (manejador global de errores).
