package es.um.triclinium.repositorio;

import es.um.triclinium.modelo.Restaurante;

/**
 * Repositorio JPA con solo operaciones CRUD.
 *
 * Hereda add, update, delete, getById, getAll y getIds.
 *
 * Las consultas específicas están en RepositorioRestaurantesAdHocJPA,
 */
public class RepositorioRestauranteJPA extends RepositorioJPA<Restaurante>{

	@Override
	public Class<Restaurante> getClase() {
		return Restaurante.class;
	}
}
