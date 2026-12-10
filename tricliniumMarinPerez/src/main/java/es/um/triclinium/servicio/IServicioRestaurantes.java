package es.um.triclinium.servicio;

import java.util.List;

import es.um.triclinium.dto.PlatoResumenDTO;
import es.um.triclinium.dto.RestauranteAltaDTO;
import es.um.triclinium.dto.RestauranteDetalleDTO;
import es.um.triclinium.dto.RestauranteModificacionDTO;
import es.um.triclinium.dto.RestauranteResumenDTO;
import es.um.triclinium.geonames.GeonamesException;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.repositorio.EntidadNoEncontradaException;
import es.um.triclinium.repositorio.RepositorioException;

/*
 * Al igual que el servicio de encuestas, todas las operaciones validan los parametros 
 * y lanzan excepciones si no lo cumplen
 * */
public interface IServicioRestaurantes {

	/*
	 * Esta operación recibe la información del nombre, propietario, descripción,
	 * teléfono, dirección postal, coordenadas geográficas, horario y tipo de
	 * cocina. La aplicación proporcionará un identificador único al restaurante.
	 * Devuelve el identificador asignado.
	 */
	String darDeAltaUnRestaurante(RestauranteAltaDTO restaurante) throws RepositorioException;

	/*
	 * Esta operación recibe como parámetros el identificador de un restaurante y un
	 * número entero max mayor que cero, que indica el número máximo de puntos de
	 * interés que se desean asociar. La operación obtiene de una fuente externa los
	 * puntos de interés cercanos a las coordenadas del restaurante y establece como
	 * puntos de interés del restaurante los max más cercanos ordenados de menor a
	 * mayor distancia. Si la fuente externa proporciona menos de max puntos de
	 * interés, se asociarán todos ellos. La asignación reemplaza a los puntos de
	 * interés que el restaurante tuviera previamente.
	 */
	void asignarPuntosDeInteresMasCercanosRestaurante(String idRestaurante, int max)
			throws RepositorioException, EntidadNoEncontradaException, GeonamesException;

	/*
	 * Esta operación recibe como parámetro el identificador de un restaurante y los
	 * datos a modificar del mismo. Se puede modificar su horario, teléfono,
	 * descripción, dirección y coordenadas geográficas. El cambio de coordenadas
	 * implica eliminar los puntos de interés asociados al restaurante.
	 */
	void modificarRestaurante(String idRestaurante, RestauranteModificacionDTO restaurante)
			throws RepositorioException, EntidadNoEncontradaException;

	/*
	 * Esta operación recibe como parámetro el identificador de un restaurante y
	 * devuelve toda su información: nombre, propietario, descripción, teléfono,
	 * dirección, coordenadas, horario, tipo de cocina y puntos de interés
	 * asociados.
	 */
	RestauranteDetalleDTO recuperarRestaurante(String idRestaurante)
			throws RepositorioException, EntidadNoEncontradaException;

	/*
	 * Esta operación recibe como parámetros el identificador del restaurante y la
	 * información del plato, incluyendo nombre, descripción, categoría y precio.
	 * Por defecto el plato se creará como incluido en la carta.
	 */
	void darDeAltaUnPlato(String idRestaurante, PlatoResumenDTO plato)
			throws RepositorioException, EntidadNoEncontradaException;

	/*
	 * Esta operación recibe como parámetro el identificador de un restaurante, el
	 * identificador de un plato y los datos a modificar del mismo. Se podrá
	 * modificar el nombre, descripción, el precio y la categoría del plato.
	 */

	void modificarPlato(String idRestaurante, PlatoResumenDTO plato)
			throws RepositorioException, EntidadNoEncontradaException;

	/*
	 * Esta operación recibe como parámetro el identificador de un restaurante, el
	 * identificador de un plato y el nuevo estado del plato. Permite incluir o
	 * excluir el plato de la carta del restaurante.
	 */
	void modificarPlatoEnCarta(String idRestaurante, String idPlato, boolean enCarta)
			throws RepositorioException, EntidadNoEncontradaException;

	/*
	 * Esta operación recibe como parámetro el identificador de un restaurante y
	 * devuelve el listado resumen con los platos que actualmente no están incluidos
	 * en su carta. Para cada plato se indicará id, nombre, descripción, precio y
	 * categoría.
	 */
	List<PlatoResumenDTO> recuperarPlatosExcluidos(String idRestaurante)
			throws RepositorioException, EntidadNoEncontradaException;

	/*
	 * Permite buscar restaurantes usando los criterios de nombre, tipo de cocina,
	 * precio medio máximo y/o texto de dirección. Devuelve un listado resumen de
	 * los restaurantes que cumplan todos los criterios indicados. Para cada
	 * restaurante se indicará id, nombre, tipo de cocina, dirección y precio medio.
	 * Todos los parámetros son opcionales; si no se indica ninguno, se devuelven
	 * todos los restaurantes.
	 * 
	 * Nombre y dirección: coincidencia textual parcial (el nombre o la dirección
	 * contienen el texto indicado) sin distinguir mayúsculas y minúsculas.
	 * 
	 * Tipo de cocina: se cumple si es igual a la indicada.
	 * 
	 * Precio medio máximo: se cumple el criterio si el precio medio del restaurante
	 * es menor o igual al indicado. El precio medio es la media aritmética de los
	 * precios de los platos que están actualmente incluidos en la carta. Los
	 * restaurantes sin ningún plato en carta no tienen precio medio, por lo que no
	 * cumplen este filtro.
	 */
	List<RestauranteResumenDTO> buscarRestaurantesUsandoCriterios(String nombre, TipoCocina tipoCocina,
			Double precioMedioMax, String direccion) throws RepositorioException;

	/*
	 * Esta operación recibe el identificador de un restaurante y permite consultar
	 * los platos incluidos actualmente en su carta. La consulta podrá aplicar
	 * filtros sobre los platos por precio máximo, categoría y/o texto de búsqueda.
	 * Devuelve un listado resumen con los platos incluidos en la carta del
	 * restaurante que cumplan todos los filtros indicados. Todos los filtros son
	 * opcionales; si no se indica ninguno, se devuelve la carta completa. Para cada
	 * plato se indicará id, nombre, descripción, precio y categoría.
	 * 
	 * Precio: se cumple el criterio si el precio del plato es menor o igual al
	 * indicado.
	 * 
	 * Categoría: debe coincidir con la del plato, sin distinguir mayúsculas y
	 * minúsculas.
	 * 
	 * Texto: se cumple el criterio si el nombre o descripción del plato contienen
	 * el texto indicado, sin distinguir mayúsculas y minúsculas.
	 */
	List<PlatoResumenDTO> consultarPlatosIncluidosEnLaCarta(String idRestaurante, Double precioMax, String categoria,
			String texto) throws RepositorioException, EntidadNoEncontradaException;

	/*
	 * Esta operación recibe el identificador de un usuario (propietario de algún
	 * restaurante) y permite consultar sus restaurantes. Devolviendo para cada uno
	 * su id, nombre, dirección, tipo de cocina y precio medio.
	 */
	List<RestauranteResumenDTO> verRestaurantesCreados(String propietario) throws RepositorioException;
}
