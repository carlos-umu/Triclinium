package es.um.triclinium.repositorio;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import es.um.triclinium.dto.PlatoResumenDTO;
import es.um.triclinium.dto.RestauranteResumenDTO;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.utils.EntityManagerHelper;

/**
 * 
 * - Hereda de RepositorioRestaurantesJPA las operaciones CRUD. - Implementa de
 * RepositorioRestaurantesAdHoc las consultas específicas.
 *
 * Patrón : 1. obtener el EntityManager 2. crear y ejecutar la consulta 3. si
 * hay un fallo técnico (RuntimeException) -> RepositorioException 4. en el
 * finally, cerrar siempre el EntityManager
 */
public class RepositorioRestauranteAdHocJPA extends RepositorioRestauranteJPA implements IRepositorioRestauranteAdHoc {

	private static final String DTO_RESTAURANTE = "es.um.triclinium.dto.RestauranteResumenDTO";
	private static final String DTO_PLATO = "es.um.triclinium.dto.PlatoResumenDTO";

	@Override
	public List<RestauranteResumenDTO> buscarRestaurantes(String nombre, TipoCocina tipoCocina, Double precioMedioMax,
			String direccion) throws RepositorioException {

		EntityManager em = EntityManagerHelper.getEntityManager();

		try {
			// Crear DTO por cada fila
			StringBuilder jpql = new StringBuilder(
					"SELECT new " + DTO_RESTAURANTE + "(r.id,r.nombre,r.tipoCocina,r.direccion, AVG(p.precio))"
							+ " FROM Restaurante r LEFT JOIN r.carta p WITH p.enCarta=true ");
			// Añadir criterios que no son null
			List<String> condiciones = new ArrayList<>();

			if (nombre != null) {
				condiciones.add("LOWER(r.nombre) LIKE :nombre");
			}
			if (tipoCocina != null) {
				condiciones.add("r.tipoCocina = :tipoCocina"); // (no lo pasamos a minusculas y "=" por ser enum)
			}
			if (direccion != null) {
				condiciones.add("LOWER(r.direccion) LIKE :direccion");
			}

			if (!condiciones.isEmpty()) {
				jpql.append("WHERE ").append(String.join(" AND ", condiciones)).append(" ");
			}

			jpql.append("GROUP BY r.id, r.nombre, r.tipoCocina, r.direccion ");

			// Filtrar por el valor calculado
			if (precioMedioMax != null) {
				jpql.append("HAVING AVG(p.precio) <= :precioMedioMax ");
			}
			jpql.append("ORDER BY r.nombre");

			// Crear consulta tipada
			TypedQuery<RestauranteResumenDTO> query = em.createQuery(jpql.toString(), RestauranteResumenDTO.class);

			// Dar valor a los parametros
			if (nombre != null) {
				query.setParameter("nombre", "%" + nombre.toLowerCase() + "%");
			}
			if (tipoCocina != null) {
				query.setParameter("tipoCocina", tipoCocina);
			}
			if (direccion != null) {
				query.setParameter("direccion", "%" + direccion.toLowerCase() + "%");
			}
			if (precioMedioMax != null) {
				query.setParameter("precioMedioMax", precioMedioMax);
			}

			return query.getResultList();

		} catch (RuntimeException e) {
			throw new RepositorioException("Error al buscar restaurantes", e);

		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

	@Override
	public List<PlatoResumenDTO> getPlatosExcluidosCarta(String idRestaurante)
			throws RepositorioException, EntidadNoEncontradaException {

		EntityManager em = EntityManagerHelper.getEntityManager();

		try {

			// Comprobar existe el restaurante aunque no tenga platos
			comprobarQueExiste(em, idRestaurante);

			// Invocamos a la consulta nombrada
			TypedQuery<PlatoResumenDTO> query = em.createNamedQuery("Restaurante.platosExcluidos",
					PlatoResumenDTO.class);

			query.setParameter("id", idRestaurante);

			return query.getResultList();

		} catch (RuntimeException e) {
			throw new RepositorioException("Error al recuperar los platos excluidos ", e);

		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

	@Override
	public List<PlatoResumenDTO> getPlatosIncluidosCarta(String idRestaurante, Double precioMaximo, String categoria,
			String texto) throws RepositorioException, EntidadNoEncontradaException {

		EntityManager em = EntityManagerHelper.getEntityManager();

		try {

			// Comprobar existe el restaurante aunque no tenga platos
			comprobarQueExiste(em, idRestaurante);

			// Una vez comprobamos que existe sacamos los platos de su carta y solo los que
			// esten en carta
			StringBuilder jpql = new StringBuilder(
					"SELECT new " + DTO_PLATO + "(p.id, p.nombre, p.descripcion, p.precio, p.categoria) "
							+ "FROM Restaurante r JOIN r.carta p " + "WHERE r.id = :id AND p.enCarta = true ");

			// Aplicar filtros opcionales
			if (precioMaximo != null) {
				jpql.append("AND p.precio <= :precioMaximo ");
			}
			if (categoria != null) {
				jpql.append("AND LOWER(p.categoria) = :categoria ");
			}
			if (texto != null) {
				jpql.append("AND (LOWER(p.nombre) LIKE :texto OR LOWER(p.descripcion) LIKE :texto) ");
			}

			jpql.append("ORDER BY p.categoria, p.nombre");

			TypedQuery<PlatoResumenDTO> query = em.createQuery(jpql.toString(), PlatoResumenDTO.class);

			query.setParameter("id", idRestaurante);

			if (precioMaximo != null) {
				query.setParameter("precioMaximo", precioMaximo);
			}
			if (categoria != null) {
				query.setParameter("categoria", categoria.toLowerCase());
			}
			if (texto != null) {
				query.setParameter("texto", "%" + texto.toLowerCase() + "%");
			}

			return query.getResultList();

		} catch (RuntimeException e) {
			throw new RepositorioException("Error al consultar los platos de la carta ", e);

		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

	// Métodos ejercicio 2:

	@Override
	public List<RestauranteResumenDTO> restaurantesDe(String propietario) throws RepositorioException {

		EntityManager em = EntityManagerHelper.getEntityManager();

		try {
			// Un DTO por restaurante, con la media de los precios de los platos que están
			// en carta
			String jpql = "SELECT new " + DTO_RESTAURANTE + "(r.id, r.nombre, r.tipoCocina, r.direccion, AVG(p.precio))"
					+ " FROM Restaurante r LEFT JOIN r.carta p WITH p.enCarta = true"
					+ " WHERE LOWER(r.propietario) = :propietario"
					+ " GROUP BY r.id, r.nombre, r.tipoCocina, r.direccion" + " ORDER BY r.nombre";

			// El propietario se compara sin distinguir mayúsculas
			TypedQuery<RestauranteResumenDTO> query = em.createQuery(jpql, RestauranteResumenDTO.class);
			query.setParameter("propietario", propietario.toLowerCase());

			return query.getResultList();

		} catch (RuntimeException e) {
			throw new RepositorioException("Error al recuperar los restaurantes del propietario " + propietario, e);

		} finally {
			EntityManagerHelper.closeEntityManager();
		}

	}

	// Método auxiliar

	/**
	 * En caso de no existir con ese id manda entidad no encontrada sino se
	 * devolveria una lista vacia y no se distinguiria un restaurante inexistente de
	 * uno sin platos
	 * 
	 * Es una excepción comprobada y no en tiempo de ejecución
	 */

	private void comprobarQueExiste(EntityManager em, String id) throws EntidadNoEncontradaException {
		Long cuantos = em.createQuery("SELECT COUNT (r) FROM Restaurante r WHERE r.id = :id", Long.class)
				.setParameter("id", id).getSingleResult();
		if (cuantos == 0) {
			throw new EntidadNoEncontradaException(id + " no existe en el repositorio.");
		}
	}

}
