package es.um.triclinium.repositorio;

import java.util.List;

import es.um.triclinium.dto.PlatoResumenDTO;
import es.um.triclinium.dto.RestauranteResumenDTO;
import es.um.triclinium.modelo.Restaurante;
import es.um.triclinium.modelo.TipoCocina;

/**
 * Interfaz del repositorio AdHoc
 *
 * Extiende el (add, update, delete, getById, getAll, getIds) con las consultas
 * mas específicas del proyecto.
 */

public interface IRepositorioRestauranteAdHoc extends IRepositorioString<Restaurante> {

	List<RestauranteResumenDTO> buscarRestaurantes(String nombre, TipoCocina tipoCocina, Double precioMedioMax,
			String direccion) throws RepositorioException;

	List<PlatoResumenDTO> getPlatosExcluidosCarta(String idRestaurante)
			throws RepositorioException, EntidadNoEncontradaException;

	// Posibilidad de filtros al devolver la carta
	List<PlatoResumenDTO> getPlatosIncluidosCarta(String idRestaurante, Double precioMaximo, String categoria,
			String texto) throws RepositorioException, EntidadNoEncontradaException;

	// Ejercicio 2: Para devolver todos los restaurantes de un propietario
	List<RestauranteResumenDTO> restaurantesDe(String propietario) throws RepositorioException;
}
