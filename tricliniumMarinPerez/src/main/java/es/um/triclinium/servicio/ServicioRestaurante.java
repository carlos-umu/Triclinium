package es.um.triclinium.servicio;

import java.util.ArrayList;
import java.util.List;

import es.um.triclinium.dto.PlatoResumenDTO;
import es.um.triclinium.dto.RestauranteAltaDTO;
import es.um.triclinium.dto.RestauranteDetalleDTO;
import es.um.triclinium.dto.RestauranteModificacionDTO;
import es.um.triclinium.dto.RestauranteResumenDTO;
import es.um.triclinium.geonames.ClienteGeonames;
import es.um.triclinium.geonames.GeonamesException;
import es.um.triclinium.geonames.IProveedorPuntosInteres;
import es.um.triclinium.modelo.Plato;
import es.um.triclinium.modelo.PuntoInteres;
import es.um.triclinium.modelo.Restaurante;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.repositorio.EntidadNoEncontradaException;
import es.um.triclinium.repositorio.FactoriaRepositorios;
import es.um.triclinium.repositorio.IRepositorioRestauranteAdHoc;
import es.um.triclinium.repositorio.RepositorioException;

/*
 * Aquí es donde se incluyen las reglas de negocio del enunciado
 * El servicio no sabe como se guardan los datos, de eso se encarga el repositorio
 * solo conoce las interfaces.
 * 
 * 1º)Validar parametros ->2º)Tocar base de datos
 * */
public class ServicioRestaurante implements IServicioRestaurantes {

	private static final String USUARIO_GEONAMES = "aadd";
	private final IRepositorioRestauranteAdHoc repositorio = FactoriaRepositorios
			.getRepositorio(IRepositorioRestauranteAdHoc.class);
	private final IProveedorPuntosInteres proveedorPuntosInteres;

	public ServicioRestaurante() {
		this(new ClienteGeonames(USUARIO_GEONAMES));
	}

	public ServicioRestaurante(IProveedorPuntosInteres proveedorPuntosInteres) {
		if (proveedorPuntosInteres == null) {
			throw new IllegalArgumentException("El proveedor de puntos de interes no debe ser null.");
		}
		this.proveedorPuntosInteres = proveedorPuntosInteres;
	}

	// ------------------------------------------------------------------
	// Dar de alta un restaurante
	// ------------------------------------------------------------------
	@Override
	public String darDeAltaUnRestaurante(RestauranteAltaDTO r) throws RepositorioException {

		// Validación
		comprobarNoNulo(r, "restaurante");
		comprobarTexto(r.getNombre(), "nombre");
		comprobarTexto(r.getPropietario(), "propietario");
		comprobarTexto(r.getDescripcion(), "descripción");
		comprobarTexto(r.getTelefono(), "teléfono");
		comprobarTexto(r.getDireccionPostal(), "dirección");
		comprobarLatitud(r.getLatitud());
		comprobarLongitud(r.getLongitud());

		if (r.getTipoCocina() == null) {
			throw new IllegalArgumentException("El tipo de cocina no puede ser nulo.");
		}

		// Crear entidad sin id y guardarla
		Restaurante restaurante = new Restaurante(r.getNombre(), r.getPropietario(), r.getDescripcion(),
				r.getTelefono(), r.getDireccionPostal(), r.getLatitud(), r.getLongitud(), r.getHorario(),
				r.getTipoCocina());

		// Devolver identificador asignado
		return repositorio.add(restaurante);
	}

	// ------------------------------------------------------------------
	// Asignar Max puntos de interés a un restaurante
	// ------------------------------------------------------------------
	@Override
	public void asignarPuntosDeInteresMasCercanosRestaurante(String idRestaurante, int max)
			throws RepositorioException, EntidadNoEncontradaException, GeonamesException {

		// Validación
		comprobarId(idRestaurante);
		if (max <= 0) {
			throw new IllegalArgumentException("El numero maximo de puntos de interes debe ser mayor que 0.");

		}

		// Obtención de puntos de interes de un restaurante
		Restaurante restaurante = repositorio.getById(idRestaurante);

		List<PuntoInteres> puntosInteresDelRestaurante = proveedorPuntosInteres
				.obtenerPuntoDeInteresMasCercanos(restaurante.getLatitud(), restaurante.getLongitud(), max);

		// Remplazar y guardar
		restaurante.setPuntosInteres(puntosInteresDelRestaurante);// Se machacan porque asi lo pide el enunciado
		repositorio.update(restaurante);
	}

	// ------------------------------------------------------------------
	// Modificar un restaurante
	// ------------------------------------------------------------------
	@Override
	public void modificarRestaurante(String idRestaurante, RestauranteModificacionDTO r)
			throws RepositorioException, EntidadNoEncontradaException {

		// Validación

		comprobarId(idRestaurante);
		comprobarNoNulo(r, "restaurante");
		if (r.getHorario() == null && r.getTelefono() == null && r.getDescripcion() == null
				&& r.getDireccionPostal() == null && r.getLatitud() == null && r.getLongitud() == null) {
			throw new IllegalArgumentException("No se ha indicado ningun dato a modificar");
		}

		// Recuperar y modificar campos no nulos que quieren ser modificados
		Restaurante restaurante = repositorio.getById(idRestaurante);

		if (r.getHorario() != null) {
			comprobarTexto(r.getHorario(), "horario");
			restaurante.setHorario(r.getHorario());
		}
		if (r.getTelefono() != null) {
			comprobarTexto(r.getTelefono(), "teléfono");
			restaurante.setTelefono(r.getTelefono());
		}
		if (r.getDescripcion() != null) {
			comprobarTexto(r.getDescripcion(), "descripción");
			restaurante.setDescripcion(r.getDescripcion());
		}
		if (r.getDireccionPostal() != null) {
			comprobarTexto(r.getDireccionPostal(), "dirección");
			restaurante.setDireccion(r.getDireccionPostal());
		}
		if (r.getLatitud() != null)
			comprobarLatitud(r.getLatitud());
		if (r.getLongitud() != null)
			comprobarLongitud(r.getLongitud());

		// OJO -> si las coordenadas cambian se eliminan los puntos de interes
		boolean coordenadasHanCambiado = false;

		if (r.getLatitud() != null && Double.compare(r.getLatitud(), restaurante.getLatitud()) != 0) {
			restaurante.setLatitud(r.getLatitud());
			coordenadasHanCambiado = true;
		}
		if (r.getLongitud() != null && Double.compare(r.getLongitud(), restaurante.getLongitud()) != 0) {
			restaurante.setLongitud(r.getLongitud());
			coordenadasHanCambiado = true;
		}
		// El cambio de coordenadas implica la eliminación de los puntos de interés
		if (coordenadasHanCambiado) {
			restaurante.setPuntosInteres(new ArrayList<PuntoInteres>());
		}

		repositorio.update(restaurante);

	}

	// ------------------------------------------------------------------
	// Recuperar un restaurante dado su idRestaurante
	// ------------------------------------------------------------------
	@Override
	public RestauranteDetalleDTO recuperarRestaurante(String idRestaurante)
			throws RepositorioException, EntidadNoEncontradaException {
		comprobarId(idRestaurante);

		return new RestauranteDetalleDTO(repositorio.getById(idRestaurante));
	}

	// ------------------------------------------------------------------
	// Añadir un plato al restaurante
	// ------------------------------------------------------------------
	@Override
	public void darDeAltaUnPlato(String idRestaurante, PlatoResumenDTO p)
			throws RepositorioException, EntidadNoEncontradaException {
		// Primero validar
		comprobarId(idRestaurante);
		comprobarNoNulo(p, "plato");
		comprobarTexto(p.getNombre(), "nombre");
		comprobarTexto(p.getDescripcion(), "descripción");
		comprobarPrecio(p.getPrecio());
		comprobarTexto(p.getCategoria(), "categoría");

		// Luego recuperar el restaurante y guardarlo
		Restaurante restaurante = repositorio.getById(idRestaurante);
		Plato plato = new Plato(p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getCategoria());
		restaurante.addPlato(plato);

		repositorio.update(restaurante);

	}

	// ------------------------------------------------------------------
	// Modificar un plato del restaurante
	// ------------------------------------------------------------------
	@Override
	public void modificarPlato(String idRestaurante, PlatoResumenDTO p)
			throws RepositorioException, EntidadNoEncontradaException {

		// Validar
		comprobarId(idRestaurante);
		comprobarNoNulo(p, "plato");
		comprobarTexto(p.getId(), "idPlato");

		if (p.getNombre() == null && p.getDescripcion() == null && p.getPrecio() == null && p.getCategoria() == null) {
			throw new IllegalArgumentException("No se ha indicado ningun dato a modificar");
		}
		// Los datos que vienen deben ser válidos, los que son null no se tocan
		if (p.getNombre() != null)
			comprobarTexto(p.getNombre(), "nombre");
		if (p.getDescripcion() != null)
			comprobarTexto(p.getDescripcion(), "descripción");
		if (p.getPrecio() != null)
			comprobarPrecio(p.getPrecio());
		if (p.getCategoria() != null)
			comprobarTexto(p.getCategoria(), "categoría");

		// Recuperar y guardar
		Restaurante restaurante = repositorio.getById(idRestaurante);
		restaurante.modificarPlato(p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getCategoria());
		repositorio.update(restaurante);

	}

	// ------------------------------------------------------------------
	// Excluir o incluir de nuevo un plato en la carta
	// ------------------------------------------------------------------
	@Override
	public void modificarPlatoEnCarta(String idRestaurante, String idPlato, boolean enCarta)
			throws RepositorioException, EntidadNoEncontradaException {

		comprobarId(idRestaurante);
		comprobarTexto(idPlato, "idPlato");

		Restaurante restaurante = repositorio.getById(idRestaurante);
		restaurante.modificarPlatoEnCarta(idPlato, enCarta);

		repositorio.update(restaurante);
	}

	// ------------------------------------------------------------------
	// Lista de los platos excluidos de la carta
	// ------------------------------------------------------------------
	@Override
	public List<PlatoResumenDTO> recuperarPlatosExcluidos(String idRestaurante)
			throws RepositorioException, EntidadNoEncontradaException {

		comprobarId(idRestaurante);

		return repositorio.getPlatosExcluidosCarta(idRestaurante);
	}

	// ------------------------------------------------------------------
	// Buscar restaurantes
	// ------------------------------------------------------------------
	@Override
	public List<RestauranteResumenDTO> buscarRestaurantesUsandoCriterios(String nombre, TipoCocina tipoCocina,
			Double precioMedioMax, String direccion) throws RepositorioException {

		String nombreBusqueda = validadorTextoOpcional(nombre, "nombre");
		String direccionBusqueda = validadorTextoOpcional(direccion, "direccion");
		validadorPrecioMaximoOpcional(precioMedioMax, "precio medio máximo");

		return repositorio.buscarRestaurantes(nombreBusqueda, tipoCocina, precioMedioMax, direccionBusqueda);
	}

	// ------------------------------------------------------------------
	// Consultar platos de la carta
	// ------------------------------------------------------------------

	@Override
	public List<PlatoResumenDTO> consultarPlatosIncluidosEnLaCarta(String idRestaurante, Double precioMax,
			String categoria, String texto) throws RepositorioException, EntidadNoEncontradaException {

		comprobarId(idRestaurante);
		validadorPrecioMaximoOpcional(precioMax, "precio máximo");
		String categoriaBuscada = validadorTextoOpcional(categoria, "categoria");
		String textoBusqueda = validadorTextoOpcional(texto, "texto");

		return repositorio.getPlatosIncluidosCarta(idRestaurante, precioMax, categoriaBuscada, textoBusqueda);
	}

	// ------------------------------------------------------------------
	// Consultar restaurantes de un propietario
	// ------------------------------------------------------------------
	@Override
	public List<RestauranteResumenDTO> verRestaurantesCreados(String propietario) throws RepositorioException {
		comprobarTexto(propietario, "propietario");
		return repositorio.restaurantesDe(propietario);
	}

	// ------------------------------------------------------------------
	// Funciones de comprobacion de parametros
	// ------------------------------------------------------------------
	private static void comprobarTexto(String valor, String campo) {
		if (valor == null || valor.trim().isEmpty()) {
			throw new IllegalArgumentException("El campo " + campo + " no debe ser nulo ni vacio.");
		}
	}

	private static void comprobarId(String id) {
		comprobarTexto(id, "idRestaurante");
	}

	private static void comprobarNoNulo(Object valor, String campo) {
		if (valor == null) {
			throw new IllegalArgumentException("El campo " + campo + " no debe ser nulo.");
		}
	}

	private static void comprobarPrecio(Double precio) {
		if (precio == null || precio.isNaN() || precio <= 0) {
			throw new IllegalArgumentException("El precio debe ser mayor que 0");
		}
	}

	private static void comprobarLatitud(Double latitud) {
		if (latitud == null || latitud.isNaN() || latitud < -90 || latitud > 90) {
			throw new IllegalArgumentException("La latitud debe estar entre -90º y 90º.");
		}
	}

	private static void comprobarLongitud(Double longitud) {
		if (longitud == null || longitud.isNaN() || longitud < -180 || longitud > 180) {
			throw new IllegalArgumentException("La longitud debe estar entre -180º y 180º.");
		}
	}

	private static String validadorTextoOpcional(String valor, String campo) {
		// null -> valido
		// campo vacio -> no valido
		// subcadena -> valido
		if (valor == null) {
			return null;
		}
		comprobarTexto(valor, campo);
		return valor.trim();
	};

	private static void validadorPrecioMaximoOpcional(Double precio, String campo) {
		// null -> valido
		// negativo o NaN -> no valido
		if (precio != null && (Double.isNaN(precio) || precio < 0)) {
			throw new IllegalArgumentException("El campo " + campo + " no puede ser negativo");
		}
	}

}
