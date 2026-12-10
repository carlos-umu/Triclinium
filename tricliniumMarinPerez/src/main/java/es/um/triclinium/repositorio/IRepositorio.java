package es.um.triclinium.repositorio;

import java.util.List;

/*
 *  Repositorio para entidades gestionadas con identificador.
 *  El parámetro T representa el tipo de datos de la entidad.
 *  El parámetro K es el tipo del identificador.
 */

public interface IRepositorio<T, K> {
	// Guarda la entidad nueva y devuelve su id
	K add(T entity) throws RepositorioException;

	// Actualiza la entidad existente
	void update(T entity) throws RepositorioException, EntidadNoEncontradaException;

	// Borra la entidad
	void delete(T entity) throws RepositorioException, EntidadNoEncontradaException;

	// Recupera la entidad dado su id
	T getById(K id) throws RepositorioException, EntidadNoEncontradaException;

	// Devuelve una lista con todas las entidades
	List<T> getAll() throws RepositorioException;

	// Devuelve solo los ids de las entidades
	List<K> getIds() throws RepositorioException;
}
