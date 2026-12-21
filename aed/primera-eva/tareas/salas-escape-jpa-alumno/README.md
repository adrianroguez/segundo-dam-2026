# Ejercicio de Spring Data JPA · Catálogo de salas de escape

Una empresa de ocio ofrece salas de escape de arqueología, ciencia ficción, espionaje y terror. Completa las ocho operaciones REST del catálogo con Spring Data JPA, Hibernate y SQLite. Las búsquedas permiten consultar las salas y seleccionar la más barata que admite a un grupo y cabe en su tiempo disponible.

## 1. Arranca la plantilla

```bash
mvn clean test
mvn clean spring-boot:run
```

La API usa `http://localhost:8080/api/v1/salas` y Swagger UI está en `/swagger-ui/index.html`. El esqueleto ya se puede arrancar. Las operaciones y conversiones marcadas como pendientes se completan durante el ejercicio.

La aplicación abre `data/salas.sqlite3`. Hibernate usa el dialecto SQLite y accede al esquema suministrado. La opción `spring.jpa.hibernate.ddl-auto=none` evita que lo regenere al arrancar. Para restaurar los diez registros iniciales, detén la aplicación y copia el respaldo sobre la base de prácticas o ejecuta `sqlite3 data/salas.sqlite3 < data/salas-inicial.sql`. Ambas opciones sustituyen los datos modificados.

## 2. Contrato HTTP

Las rutas de esta tabla son relativas a `/api/v1/salas`. Usa un entero positivo para `id`. Los datos de respuesta se devuelven en JSON.

| Operación | Resultado esperado |
|---|---|
| `GET` en la ruta base | `200` con las salas ordenados por ID ascendente. Si el catálogo está vacío, devuelve `[]`. |
| `GET /{id}` | `200` con la sala. `400` si el ID es inválido. `404` si la sala no existe. |
| `POST` en la ruta base | `201` con la sala guardada y su ID generado. `400` si el cuerpo es inválido. |
| `PUT /{id}` | `200` con la sala actualizada, conservando su ID. `400` si el ID o el cuerpo son inválidos. `404` si la sala no existe. |
| `DELETE /{id}` | `204` sin cuerpo. `400` si el ID es inválido. `404` si la sala no existe. |
| `GET /busquedas/nombre` | `200` con las salas que coinciden o `[]`. `400` si el filtro falta o es inválido. |
| `GET /busquedas/tematica-y-duracion` | `200` con las salas que coinciden o `[]`. `400` si falta un filtro o es inválido. |
| `GET /busquedas/mas-barata-para-grupo` | `200` con la sala elegida. `400` si falta un filtro o es inválido. `404` si ninguna sala cumple los filtros. |

### Cuerpo del alta y la actualización

Envía `Content-Type: application/json`. Los seis campos de `SalaRequest` son obligatorios en ambas operaciones. En el `PUT`, el ID de la URL identifica la sala y el cuerpo proporciona sus seis valores completos.

| Campo JSON | Valores válidos |
|---|---|
| `nombre` | Cadena de hasta 120 caracteres con al menos un carácter que no sea espacio en blanco. |
| `tematica` | Cadena de hasta 60 caracteres con al menos un carácter que no sea espacio en blanco. |
| `precioCentimos` | Precio de la sala completa en céntimos. Entero de 0 a 1 000 000. |
| `minJugadores` | Entero de 1 a 20. |
| `maxJugadores` | Entero de 1 a 20 y mayor o igual que `minJugadores`. |
| `duracionMinutos` | Entero de 1 a 600. |

```json
{
  "nombre": "Expedición ártica revisada",
  "tematica": "Ciencia ficción",
  "precioCentimos": 2950,
  "minJugadores": 1,
  "maxJugadores": 4,
  "duracionMinutos": 50
}
```

### Salas cuyo nombre contiene un texto

`GET /busquedas/nombre`

| Parámetro obligatorio | Valores válidos |
|---|---|
| `texto` | Cadena de hasta 120 caracteres con al menos un carácter que no sea espacio en blanco. |

Busca el texto como fragmento literal del nombre en cualquier posición. La comparación distingue mayúsculas, minúsculas y tildes. Los caracteres `%` y `_` se tratan como texto literal. Ordena el resultado por ID ascendente.

### Salas por temática y duración máxima

`GET /busquedas/tematica-y-duracion`

| Parámetro obligatorio | Valores válidos |
|---|---|
| `tematica` | Cadena de hasta 60 caracteres con al menos un carácter que no sea espacio en blanco. |
| `maxMinutos` | Entero de 1 a 600. |

Busca salas de la temática exacta cuya duración sea menor o igual que el máximo. Ordena por duración ascendente y, en caso de empate, por ID ascendente.

### Sala más barata para un grupo

`GET /busquedas/mas-barata-para-grupo`

| Parámetro obligatorio | Valores válidos |
|---|---|
| `jugadores` | Entero de 1 a 20. |
| `maxMinutos` | Entero de 1 a 600. |

Una sala admite al grupo si alcanza el mínimo y no supera el máximo. Las dos comparaciones deben aplicarse en SQL. Entre las que admiten al grupo y tienen una duración menor o igual que el máximo, devuelve la de menor precio. Si hay empate, devuelve la de menor ID. La consulta debe entregar como máximo una fila.

## 3. Qué debes implementar

Usa **lower camelCase** para métodos, variables y nombres de pruebas. Las rutas, los campos JSON y las columnas SQL mantienen sus nombres.

| Paso | Archivos | Trabajo del alumnado |
| --- | --- | --- |
| 1. Entidad y conversiones | `SalaEntity`, `Sala`, `SalaApiMapper`, `SalaEntityMapper` y `SalaDominioMapper` | Revisa la entidad anotada y relaciona sus atributos con las columnas. Completa `actualizarDatos`, los accesores pendientes del dominio y las conversiones de petición, entidad, dominio y respuesta. Una sala nueva llega a JPA con ID nulo. |
| 2. Consultas JPA | `SalaSpringDataRepository` | Sustituye los métodos `default` por declaraciones con `@Query` y parámetros enlazados. Resuelve en la base la búsqueda literal, los límites, la ordenación y el desempate. Declara el borrado con `@Modifying` para obtener el número de filas afectadas. |
| 3. Adaptador de persistencia | `SalaJpaRepository` | Implementa `ISalaRepository` usando Spring Data. Usa el ID generado por `save` y conserva el ID en una actualización. Carga la entidad, cambia sus datos dentro de una transacción de escritura y deja que Hibernate persista los cambios. La búsqueda individual solicita la primera página de tamaño 1. |
| 4. Servicio y controlador | `SalaService` y `SalaJpaController` | Completa las ocho operaciones. En el alta combina la clave de persistencia con los datos validados. Valida ID, filtros y cuerpo, incluido el intervalo de jugadores. Traduce listas vacías a `200` con `[]` y ausencias individuales a `404`. El borrado válido responde `204` sin cuerpo. |
| 5. Documentación | Controlador e interfaces `ISalaService` e `ISalaRepository` | Describe las ocho rutas en OpenAPI y el significado de los parámetros y retornos en Javadoc. |

La entidad `SalaEntity` distingue un registro nuevo mediante `Long id` nulo y lleva `@GeneratedValue(strategy = GenerationType.IDENTITY)`. El `PUT` sobre un ID ausente devuelve `404` y deja la tabla igual. Conserva los demás registros al actualizar o borrar.

Para la búsqueda literal, revisa cómo expresar la posición de un fragmento en JPQL. Prueba letras con y sin tilde, mayúsculas, `%` y `_`. En una consulta JPQL se usan los nombres de atributos de Java. Por ejemplo, `duracionMinutos` es el atributo asociado a la columna `duracion_minutos`.

### Cómo se transforman los datos

El alta convierte el DTO a datos del dominio y prepara una entidad sin ID. Spring Data guarda esa entidad y Hibernate le asigna el ID generado en SQLite.

`SalaRequest → DatosSala → SalaEntity (ID nulo) → save → SQLite`

El servicio usa el ID generado para crear el dominio. El controlador envía su representación JSON con el estado `201`.

`ID generado + DatosSala → Sala → SalaResponse → HTTP 201`

Al consultar, Hibernate materializa la entidad. Los mappers conservan los siete campos hasta que se construye la respuesta.

`SQLite → SalaEntity → Sala → SalaResponse → JSON`

| Columna SQLite | Campo en `SalaEntity` | Campo en `Sala` | Campo JSON |
| --- | --- | --- | --- |
| `id` | `id` | `identificador` | `id` |
| `nombre` | `nombre` | `titulo` | `nombre` |
| `tematica` | `tematica` | `tematicaDeEscape` | `tematica` |
| `precio_centimos` | `precioCentimos` | `costeEnCentimos` | `precioCentimos` |
| `min_jugadores` | `minJugadores` | `jugadoresMinimos` | `minJugadores` |
| `max_jugadores` | `maxJugadores` | `jugadoresMaximos` | `maxJugadores` |
| `duracion_minutos` | `duracionMinutos` | `minutosDeJuego` | `duracionMinutos` |

## 4. Pruebas que debes superar

La suite incluye pruebas unitarias, parametrizadas y de integración. La plantilla compila y los casos que llaman a operaciones pendientes fallan hasta que las completes. Puedes ejecutar un bloque al terminar cada capa.

| Bloque | Comando | Comprobaciones |
| --- | --- | --- |
| Mappers | `mvn "-Dtest=Sala*MapperTest" test` | Campos de entrada y salida, ID nulo en alta y conservación del ID en actualización. |
| Servicio | `mvn -Dtest=SalaServiceTest test` | Delegación, uso de la clave generada y tratamiento de ausencias. |
| Repositorio unitario | `mvn -Dtest=SalaJpaRepositoryUnitTest test` | Paginación de una fila, ID obtenido de `save` y número de filas eliminadas. |
| Integración JPA | `mvn -Dtest=SalaJpaRepositoryTest test` | Entidad y SQLite reales, consultas, orden, topes, escritura y actualización confirmada tras el commit. |
| Controlador MVC | `mvn -Dtest=SalaJpaControllerTest test` | JSON y estados `200`, `201`, `204`, `400` y `404`. |
| Flujo completo | `mvn -Dtest=SalasApiTest test` | Alta, lectura, actualización y borrado con el ID real. Los rechazos conservan los datos. |
| Entrega final | `mvn clean verify` | Suite completa y empaquetado. |

Las pruebas de integración usan bases SQLite temporales. Las lecturas de comprobación son independientes de la transacción probada. Maven deja el detalle en `target/surefire-reports/`.

## 5. Casos de comprobación manual

Ejecuta los casos de búsqueda sobre los datos iniciales. Para comprobar alta, actualización y borrado en secuencia, usa el ID que devuelva el alta.

| Petición relativa | Resultado esperado |
|---|---|
| `GET` en la ruta base | `200` con los diez salas, ordenados por ID del 1 al 10. |
| `GET /3` | `200` con **Expedición ártica**. |
| `GET /9999` | `404`. |
| `POST` con el cuerpo del ejemplo | `201` con la sala y su ID. Al consultar ese ID, aparecen los mismos datos. |
| `PUT /{id}` sobre la sala recién creada, cambiando su duración a 55 | `200`, mismo ID y duración de 55. Al consultar ese ID, se obtiene la sala actualizada. |
| `PUT /9999` con cuerpo válido | `404`. |
| `DELETE /{id}` sobre la sala creada | `204` sin cuerpo. Al consultar o repetir el borrado, `404`. |
| `GET /0`, `PUT /0` con cuerpo válido y `DELETE /0` | `400` en cada caso. |
| `POST` o `PUT` con mínimo de jugadores mayor que el máximo | `400`. |
| `GET /busquedas/nombre?texto=Templo` | `200` con **1, 2, 5, 8**, en ese orden. |
| `GET /busquedas/nombre?texto=templo` | `200` con `[]`. |
| `GET /busquedas/nombre?texto=%25` | `200` con `[]`. El valor recibido es el carácter literal `%`. |
| `GET /busquedas/nombre?texto=%20` | `400`. El valor recibido es un espacio. |
| `GET /busquedas/tematica-y-duracion?tematica=Arqueología&maxMinutos=75` | `200` con **5, 2, 8, 10, 1**, en ese orden. La sala **1** está justo en el límite. |
| `GET /busquedas/tematica-y-duracion?tematica=Fantasía&maxMinutos=60` | `200` con `[]`. |
| `GET /busquedas/tematica-y-duracion?tematica=Arqueología&maxMinutos=0` | `400`. |
| `GET /busquedas/mas-barata-para-grupo?jugadores=3&maxMinutos=35` | `200` con el ID **6**, que empata en precio con el **9**. |
| `GET /busquedas/mas-barata-para-grupo?jugadores=6&maxMinutos=25` | `200` con el ID **6**, justo en el máximo de jugadores y duración. |
| `GET /busquedas/mas-barata-para-grupo?jugadores=6&maxMinutos=60` | `200` con el ID **2**, que empata a 2.500 céntimos con el **8**. La **5** cuesta menos, pero admite como máximo cinco personas. |
| `GET /busquedas/mas-barata-para-grupo?jugadores=5&maxMinutos=24` | `404`. |
| `GET /busquedas/mas-barata-para-grupo?jugadores=21&maxMinutos=35` | `400`. |

## 6. Rúbrica

### Funcionamiento · 8,50 puntos

| Operación | Criterios | Puntos |
|---|---|---:|
| Listado | Datos y respuesta `200` (0,25), orden ascendente por ID desde el repositorio y lista vacía si procede (0,25). | 0,50 |
| Consulta por ID | Sala correcto y `200` (0,25), casos `400` y `404` (0,25). | 0,50 |
| Alta | Registro persistido en SQLite (0,50), respuesta `201` con la sala y su ID (0,25), validación (0,25). | 1,00 |
| Actualización | Cambios persistidos en SQLite para el mismo ID (0,50), respuesta `200` con los datos actualizados (0,50), casos `400` y `404` (0,25). | 1,25 |
| Borrado | Fila eliminada y respuesta `204` sin cuerpo (0,75), casos `400` y `404` (0,25). | 1,00 |
| Búsqueda por nombre | Coincidencia literal mediante un parámetro JPQL (0,75), orden desde el repositorio (0,25), casos `400` y lista vacía (0,25). | 1,25 |
| Búsqueda por temática y duración | Filtros parametrizados y límite inclusivo en JPQL (0,75), orden y desempate en JPQL (0,50), casos `400` y lista vacía (0,25). | 1,50 |
| Sala más barata para un grupo | Filtros parametrizados por jugadores y duración en SQL (0,75), selección por precio y desempate con una sola fila mediante paginación (0,50), casos `400` y `404` (0,25). | 1,50 |
| **Total** | **4,25 puntos corresponden a las tres búsquedas.** | **8,50** |

### Documentación · 1,50 puntos

Se comprueban tres elementos por operación: Swagger/OpenAPI, Javadoc en `ISalaService` y Javadoc en `ISalaRepository`. La nota de documentación se calcula multiplicando 1,50 por el número de elementos correctos y dividiendo entre 24. Redondea la nota final a dos decimales.

## 7. Entrega

Entrega el proyecto Maven con el código fuente `salas-scape-jpa-TU_NOMBRE`, la configuración, los datos iniciales y este README. Excluye la carpeta `target/`.

```code
mvn clean
```
