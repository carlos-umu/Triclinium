# Manual de usuario de TricliniUM

Aplicaciones Distribuidas · Universidad de Murcia

· Carlos Pérez Pérez

· Andrés Marín Pérez

## 1. Puesta en marcha

TricliniUM es una aplicación web para **gestionar restaurantes y consultar su carta**, para arrancarla:

**Requisitos:** Java 11, Maven, MySQL 8 y la codificación UTF-8.

1. **Crear el esquema.** Ejecuta en MySQL el script `sqlScripCreateSchema.sql`, que crea el esquema `tricliniumMarinPerez`.

2. **Configurar la conexión.** En `src/main/resources/META-INF/persistence.xml` están el usuario y la contraseña de MySQL (por defecto, `root` y `admin`). Cámbialos si los tuyos son otros.

3. **Cargar datos de ejemplo (opcional).** Ejecuta la clase `es.um.triclinium.test.PruebasGlobales`. Esta prueba borra los datos existentes y crea cuatro restaurantes de ejemplo. Necesita conexión a internet.

4. **Arrancar la aplicación.** En la carpeta del proyecto `tricliniumMarinPerez`, ejecuta `mvn jetty:run` y abre `http://localhost:8080` en el navegador.

## 2. Acceso a la aplicación

La aplicación se abre en la pantalla de acceso, donde se indica un **nombre de usuario** y un **rol**; **no hay contraseña**, porque el inicio de sesión es **simulado**.

1. Escribe tu nombre de usuario.
2. Elige el rol con el que quieres entrar: **Propietario** o **Cliente**.
3. Pulsa **Entrar**.

![Figura 1. Pantalla de acceso](evidencias/01-login.png)

Si falta el nombre o el rol, aparecen mensajes en rojo y no se accede.

![Figura 2. Mensajes de error al entrar sin datos](evidencias/02-login-error.png)

Al entrar, el propietario llega a **Mis restaurantes** y el cliente a **Buscar restaurantes**. El menú superior solo muestra las opciones del rol elegido, junto con el nombre del usuario y la opción **Cerrar sesión**.

Para cambiar de rol hay que cerrar la sesión y entrar de nuevo con el otro.

## 3. Zona del propietario

El propietario consulta sus restaurantes, crea otros nuevos y añade platos a cada uno.

### Mis restaurantes

Es la página de inicio del propietario. Una tabla **lista sus restaurantes con el nombre, la dirección, el tipo de cocina, el precio medio y el identificador**. El precio medio es la media de los platos incluidos en la carta; si el restaurante aún no tiene platos, aparece *Sin platos*. Al pulsar en **la cabecera de una columna se ordena la tabla**.

Cada fila tiene el botón **Añadir plato** y, sobre la tabla, el botón **Nuevo restaurante**.

![Figura 3. Mis restaurantes](evidencias/03-mis-restaurantes.png)

### Crear un restaurante

Se accede con **Nuevo restaurante**, desde el **menú o desde la tabla**. Todos los campos marcados con \* son **obligatorios**: *nombre, tipo de cocina, descripción, teléfono, dirección postal, latitud (entre -90 y 90) y longitud (entre -180 y 180)*. El horario es **opcional**. Las coordenadas se escriben con punto decimal. El propietario se toma de la sesión, de modo que cada restaurante queda asociado a quien lo crea.

![Figura 4. Formulario de nuevo restaurante](evidencias/04-nuevo-restaurante.png)

Si falta un dato o es incorrecto, el campo se **marca** y el restaurante **no se crea**. Al crearlo, la aplicación vuelve a *Mis restaurantes* y muestra un mensaje de confirmación.

![Figura 5. Restaurante creado, con su mensaje de confirmación](evidencias/05-restaurante-creado.png)

### Añadir un plato

Se pulsa **Añadir plato** en la fila del restaurante. El formulario pide *nombre, categoría, descripción y precio*. Tras añadirlo, se vuelve a *Mis restaurantes* con un mensaje de confirmación y el precio medio ya actualizado. **Solo se pueden añadir platos a restaurantes propios**.

![Figura 6. Formulario de nuevo plato](evidencias/06-nuevo-plato.png)

![Figura 7. Plato añadido, con el precio medio actualizado](evidencias/07-plato-anadido.png)

## 4. Zona del cliente

El cliente busca restaurantes y consulta la carta del que le interesa.

### Buscar restaurantes

Es la página de inicio del cliente. Al entrar se muestran **todos los restaurantes**. Para acotar la lista se pueden usar estos criterios:

- **Nombre** y **Dirección**: basta con escribir una parte del texto; no se distingue entre mayúsculas y minúsculas.

- **Tipo de cocina**: se elige de un desplegable; *Cualquiera* no filtra.

- **Precio medio máximo**: solo salen los restaurantes cuyo precio medio sea **igual o menor**.

![Figura 8. Buscar restaurantes, con todos los restaurantes listados](evidencias/08-buscar.png)

El botón **Buscar** aplica los criterios (también se puede pulsar Enter) y **Limpiar** los borra y vuelve a mostrar todos los restaurantes.

Cada resultado indica el *identificador, el nombre, el tipo de cocina, la dirección y el precio medio*, y se puede **ordenar pulsando en la cabecera de la columna**.

![Figura 9. Búsqueda filtrada por dirección y tipo de cocina](evidencias/09-buscar-filtrado.png)

### Consultar la carta de un restaurante

El botón **Ver carta** de cada fila abre la **carta del restaurante**, con su *nombre, dirección y tipo de cocina*. Solo aparecen los platos incluidos en la carta. Se pueden filtrar así:

![Figura 10. Carta de un restaurante sin filtros](evidencias/10-carta.png)

- **Texto**: busca en el nombre o en la descripción del plato.

- **Categoría**: desplegable con las categorías que existen en esa carta.

- **Precio máximo**: solo salen los platos que cuestan eso o menos.

Cada plato se muestra con su *identificador, nombre, descripción, categoría y precio*. **Filtrar** aplica los criterios, **Limpiar** los quita y **Volver a la búsqueda** regresa al listado de restaurantes.

![Figura 11. Carta filtrada por categoría y precio máximo](evidencias/11-carta-filtrada.png)

## 5. Separación de roles

Cada rol solo puede usar **su propia zona**, aunque escriba la dirección a mano en el navegador.

| Situación | Qué ocurre |
| --- | --- |
| Un usuario sin sesión abre una página de propietario o de cliente | Se le lleva a la pantalla de acceso |
| Un cliente abre una página de propietario | Se le lleva a *Buscar restaurantes* |
| Un propietario abre una página de cliente | Se le lleva a *Mis restaurantes* |
| Un propietario intenta añadir un plato a un restaurante de otro propietario | Aparece el mensaje «No se ha encontrado ese restaurante entre los tuyos.» y no se muestra el formulario |

Para cambiar de rol hay que **cerrar la sesión y entrar de nuevo**.

## 6. Decisiones de diseño

Cada petición sigue siempre el mismo recorrido:

1. La **vista** (`.xhtml`, con JSF y PrimeFaces) nunca llama al servicio directamente.

2. Un **bean** de la capa web (`@Named`, `@ViewScoped`) recibe la acción y llama a `IServicioRestaurantes`.

3. El **servicio** valida los datos y llama al repositorio `IRepositorioRestauranteAdHoc`.

4. El **repositorio** (JPA) consulta o guarda los datos en MySQL.

Las decisiones más relevantes son estas:

- **Inversión de dependencias.** El servicio y el repositorio se piden por su interfaz a `FactoriaServicios` y `FactoriaRepositorios`, que leen la clase concreta de un fichero `.properties`. Ningún bean crea el servicio con `new`.

- **Validación en dos sitios.** El servicio valida siempre y lanza excepciones. La vista repite lo sencillo para marcar los errores a la vez. Los beans llaman al servicio y muestran el mensaje de la excepción.

- **Inicio de sesión simulado.** Un bean de sesión (`SesionBean`) guarda el usuario y su rol. «Conectado» no es un dato aparte: se deduce de que haya usuario y rol.

- **Control de acceso en el servidor.** Un filtro de servlet (`FiltroAcceso`) protege las rutas `/propietario/` y `/cliente/`. Además, el alta de platos comprueba en el bean que el restaurante pertenece al usuario conectado.

- **El propietario no se escribe.** Al crear un restaurante, el propietario se toma de la sesión.

- **Filtros opcionales.** El servicio rechaza los textos en blanco, así que los beans convierten los campos vacíos en `null` antes de llamar a la búsqueda.

- **Carga y mensajes.** Los datos se cargan con `f:viewAction` y no con `@PostConstruct`, para que los errores de carga se vean en pantalla.
