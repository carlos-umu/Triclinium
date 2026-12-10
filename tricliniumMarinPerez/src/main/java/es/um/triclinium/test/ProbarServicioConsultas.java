package es.um.triclinium.test;

import java.util.List;

import es.um.triclinium.dto.PlatoResumenDTO;
import es.um.triclinium.dto.RestauranteAltaDTO;
import es.um.triclinium.modelo.Restaurante;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.repositorio.FactoriaRepositorios;
import es.um.triclinium.repositorio.IRepositorioRestauranteAdHoc;
import es.um.triclinium.servicio.FactoriaServicios;
import es.um.triclinium.servicio.IServicioRestaurantes;

public class ProbarServicioConsultas {

	private static IServicioRestaurantes servicio;
	private static String idPepe;
	private static String idNonna;

	// Interfaz auxiliar para poder pasar lambdas que lanzan excepciones
	private interface Accion {
		void ejecutar() throws Exception;
	}

	public static void main(String[] args) throws Exception {
		servicio = FactoriaServicios.getServicio(IServicioRestaurantes.class);

		limpiarBaseDeDatos();
		crearDatosPrueba();

		System.out.println("\n--- PRUEBAS DE BÚSQUEDA DE RESTAURANTES ---");
		imprimirResultados("Todos los restaurantes:",
				servicio.buscarRestaurantesUsandoCriterios(null, null, null, null));
		imprimirResultados("Búsqueda por nombre 'Pepe':",
				servicio.buscarRestaurantesUsandoCriterios("pepe", null, null, null));
		imprimirResultados("Búsqueda italiana precio <= 10.0:",
				servicio.buscarRestaurantesUsandoCriterios(null, TipoCocina.ITALIANA, 10.0, null));

		System.out.println("\n--- PRUEBAS DE CARTA ---");
		imprimirResultados("Carta completa Casa Pepe:",
				servicio.consultarPlatosIncluidosEnLaCarta(idPepe, null, null, null));
		imprimirResultados("Entrantes en Casa Pepe:",
				servicio.consultarPlatosIncluidosEnLaCarta(idPepe, null, "ENTRANTES", null));
		imprimirResultados("Platos excluidos Casa Pepe:", servicio.recuperarPlatosExcluidos(idPepe));

		System.out.println("\n--- PRUEBAS DE ERRORES ---");
		probarError("Buscar restaurante con nombre vacío",
				() -> servicio.buscarRestaurantesUsandoCriterios("   ", null, null, null));
		probarError("Consultar carta de restaurante inexistente",
				() -> servicio.consultarPlatosIncluidosEnLaCarta("id-falso", null, null, null));
		probarError("Consultar carta con precio negativo",
				() -> servicio.consultarPlatosIncluidosEnLaCarta(idPepe, -5.0, null, null));
	}

	private static void limpiarBaseDeDatos() throws Exception {
		System.out.println("Borrando base de datos...");
		IRepositorioRestauranteAdHoc repo = FactoriaRepositorios.getRepositorio(IRepositorioRestauranteAdHoc.class);
		for (Restaurante r : repo.getAll()) {
			repo.delete(r);
		}
	}

	private static void crearDatosPrueba() throws Exception {
		System.out.println("Creando restaurantes y platos...");

		idPepe = servicio.darDeAltaUnRestaurante(new RestauranteAltaDTO("Casa Pepe", "Pepe", "Casera", "123", "Murcia",
				37.9, -1.1, "L-D", TipoCocina.ESPANOLA));
		servicio.darDeAltaUnPlato(idPepe, new PlatoResumenDTO(null, "Paella", "Arroz", 12.0, "ARROCES"));
		servicio.darDeAltaUnPlato(idPepe, new PlatoResumenDTO(null, "Gazpacho", "Sopa", 5.0, "ENTRANTES"));

		// Añadimos y excluimos un plato
		servicio.darDeAltaUnPlato(idPepe, new PlatoResumenDTO(null, "Cordero", "Asado", 18.0, "CARNES"));
		String idCordero = servicio.consultarPlatosIncluidosEnLaCarta(idPepe, null, null, "Cordero").get(0).getId();
		servicio.modificarPlatoEnCarta(idPepe, idCordero, false);

		idNonna = servicio.darDeAltaUnRestaurante(new RestauranteAltaDTO("Pasta Nonna", "Marco", "Italiana", "456",
				"Cartagena", 37.6, -0.9, "M-D", TipoCocina.ITALIANA));
		servicio.darDeAltaUnPlato(idNonna, new PlatoResumenDTO(null, "Pizza", "Margarita", 9.0, "PIZZAS"));
	}

	private static void imprimirResultados(String titulo, List<?> lista) {
		System.out.println("> " + titulo + " (" + lista.size() + " resultados)");
		for (Object o : lista) {
			System.out.println("   - " + o.toString());
		}
	}

	private static void probarError(String descripcion, Accion accion) {
		try {
			accion.ejecutar();
			System.out.println("[FALLO] " + descripcion + " -> No lanzó excepción.");
		} catch (Exception e) {
			System.out.println("[OK] " + descripcion + " -> Lanzó: " + e.getClass().getSimpleName());
		}
	}
}