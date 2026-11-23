# Documentación de Servicio y Recorrido de Peticiones

Este documento describe la arquitectura en capas del servicio de películas, detallando el recorrido completo para las operaciones **POST** (creación) y **GET por código** (consulta unitaria).

---

## 1. Recorrido de una petición POST (Creación de Película)

### 1.1 Clases por las que pasa la petición y respuesta
1. **Petición HTTP entrante**: El cliente envía un cuerpo JSON a `POST /api/v1/jdbc/peliculas`.
2. **`PeliculaJdbcController`**: Recibe y valida el objeto `PeliculaRequest` mediante Bean Validation (`@Valid`).
3. **`PeliculaApiMapper`**: Transforma `PeliculaRequest` en un objeto del servicio `DatosCreacionPelicula`.
4. **`PeliculaService`**: Invoca el método `crear(DatosCreacionPelicula)`.
5. **`PeliculaDominioMapper`**: Transforma `DatosCreacionPelicula` en la entidad de dominio `Pelicula`.
6. **`PeliculaRepository` / `PeliculaJdbcRepository`**: Invoca el método `insertarSiAusente(Pelicula)`.
7. **`PeliculaEntityMapper`**: Convierte `Pelicula` en `PeliculaEntity`.
8. **`JdbcTemplate` / SQLite**: Ejecuta la sentencia SQL parametrizada:
   ```sql
   INSERT INTO peliculas (pelicula_codigo, titulo_texto, estreno_anio, duracion_minutos)
   VALUES (?, ?, ?, ?) ON CONFLICT(pelicula_codigo) DO NOTHING;
   ```
9. **Retorno de la capa de persistencia**: `JdbcTemplate` devuelve las filas afectadas (`1` si se insertó, `0` si ya existía el código por conflicto).
10. **Retorno del servicio**: Si se insertó (1 fila), devuelve `Optional.of(pelicula)`. Si no, `Optional.empty()`.
11. **Construcción de la respuesta HTTP**:
    - Si el `Optional` contiene la película, `PeliculaApiMapper` la mapea a `PeliculaResponse` y el controlador devuelve `201 Created` con el cuerpo JSON.
    - Si el `Optional` está vacío, el controlador genera un `ProblemDetail` con estado `409 Conflict`.

### 1.2 Mappers que intervienen en cada frontera
- **Frontera Web -> Servicio**: `PeliculaApiMapper.aDatosCreacion(PeliculaRequest) -> DatosCreacionPelicula`.
- **Frontera Servicio -> Dominio**: `PeliculaDominioMapper.aPelicula(DatosCreacionPelicula) -> Pelicula`.
- **Frontera Dominio -> Persistencia JDBC**: `PeliculaEntityMapper.aEntity(Pelicula) -> PeliculaEntity`.
- **Frontera Dominio -> Respuesta Web**: `PeliculaApiMapper.aRespuesta(Pelicula) -> PeliculaResponse`.

### 1.3 Mapeo de nombres de datos en cada capa
| Dato | JSON / API (`controller.api`) | Servicio (`service.modelo`) | Dominio (`model`) | Persistencia (`repository.jdbc`) | Columna SQLite |
|---|---|---|---|---|---|
| Identificador | `codigo` | `referenciaSolicitada` | `identificador` | `codigoFila` | `pelicula_codigo` |
| Título | `titulo` | `nombreSolicitado` | `nombre` | `tituloFila` | `titulo_texto` |
| Año de estreno | `anioEstreno` | `anioSolicitado` | `anioLanzamiento` | `anioFila` | `estreno_anio` |
| Duración | `duracionMinutos` | `minutosSolicitados` | `minutosProyeccion` | `minutosFila` | `duracion_minutos` |

### 1.4 Decisión del código HTTP
- **`201 Created`**: La validación sintáctica de `PeliculaRequest` fue exitosa, la sentencia SQL insertó exactamente 1 fila y el servicio devolvió `Optional.of(pelicula)`.
- **`400 Bad Request`**: Spring Bean Validation detecta fallos en `PeliculaRequest` (código con formato incorrecto, título en blanco, año o duración fuera de rango).
- **`409 Conflict`**: El identificador ya existía en la base de datos; la cláusula SQLite `ON CONFLICT(pelicula_codigo) DO NOTHING` resultó en 0 filas afectadas, el servicio devolvió `Optional.empty()` y el controlador respondió con `ProblemDetail` y código 409.

---

## 2. Recorrido de una petición GET por código

### 2.1 Clases por las que pasa la petición y respuesta
1. **Petición HTTP entrante**: El cliente solicita `GET /api/v1/jdbc/peliculas/{codigo}`.
2. **`PeliculaJdbcController`**: Recibe `@PathVariable String codigo` y valida su formato mediante expresión regular `^PEL[0-9]{3}$`.
3. **`PeliculaService`**: Invoca `obtener(codigo)`.
4. **`PeliculaRepository` / `PeliculaJdbcRepository`**: Invoca `buscarPorCodigo(identificador)`.
5. **`JdbcTemplate` / SQLite**: Ejecuta la consulta SQL:
   ```sql
   SELECT pelicula_codigo, titulo_texto, estreno_anio, duracion_minutos
   FROM peliculas WHERE pelicula_codigo = ?;
   ```
6. **`PeliculaRowMapper`**: Lee las columnas del `ResultSet` por su nombre y construye una instancia de `PeliculaEntity`.
7. **`PeliculaEntityMapper`**: Convierte `PeliculaEntity` en objeto de dominio `Pelicula`.
8. **Retorno del repositorio y servicio**: Devuelve `Optional<Pelicula>` (presente si hubo coincidencia, vacío si no).
9. **`PeliculaApiMapper`**: En caso de estar presente, convierte `Pelicula` en `PeliculaResponse`.
10. **Construcción de la respuesta HTTP**:
    - Si está presente: `200 OK` con `PeliculaResponse` serializado a JSON.
    - Si está vacío: `404 Not Found` con un objeto `ProblemDetail` indicando el código no encontrado.

### 2.2 Mappers que intervienen en cada frontera
- **Frontera SQL -> Entidad JDBC**: `PeliculaRowMapper.mapRow(ResultSet, int) -> PeliculaEntity`.
- **Frontera Entidad JDBC -> Dominio**: `PeliculaEntityMapper.aPelicula(PeliculaEntity) -> Pelicula`.
- **Frontera Dominio -> Respuesta Web**: `PeliculaApiMapper.aRespuesta(Pelicula) -> PeliculaResponse`.

### 2.3 Mapeo de nombres de datos en cada capa
| Dato | Columna SQLite | Persistencia (`repository.jdbc`) | Dominio (`model`) | Respuesta Web (`controller.api`) |
|---|---|---|---|---|
| Identificador | `pelicula_codigo` | `codigoFila` | `identificador` | `codigo` |
| Título | `titulo_texto` | `tituloFila` | `nombre` | `titulo` |
| Año de estreno | `estreno_anio` | `anioFila` | `anioLanzamiento` | `anioEstreno` |
| Duración | `duracion_minutos` | `minutosFila` | `minutosProyeccion` | `duracionMinutos` |

### 2.4 Decisión del código HTTP
- **`200 OK`**: El código cumple el formato y la consulta SQL devolvió la fila correspondiente; el servicio retorna `Optional.of(pelicula)`.
- **`400 Bad Request`**: El código recibido no cumple la expresión regular `^PEL[0-9]{3}$`.
- **`404 Not Found`**: El código tiene formato válido pero no existe en la base de datos; la consulta devuelve 0 filas, el servicio retorna `Optional.empty()` y el controlador produce `ProblemDetail` con estado 404.
