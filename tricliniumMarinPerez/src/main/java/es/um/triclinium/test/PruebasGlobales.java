package es.um.triclinium.test;

import java.util.List;

import es.um.triclinium.dto.PlatoResumenDTO;
import es.um.triclinium.dto.RestauranteAltaDTO;
import es.um.triclinium.dto.RestauranteDetalleDTO;
import es.um.triclinium.dto.RestauranteModificacionDTO;
import es.um.triclinium.geonames.ClienteGeonames;
import es.um.triclinium.geonames.IProveedorPuntosInteres;
import es.um.triclinium.modelo.PuntoInteres;
import es.um.triclinium.modelo.Restaurante;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.repositorio.FactoriaRepositorios;
import es.um.triclinium.repositorio.IRepositorioRestauranteAdHoc;
import es.um.triclinium.servicio.FactoriaServicios;
import es.um.triclinium.servicio.IServicioRestaurantes;

/**
 * Programa unificado de pruebas para todos los casos de uso de TricliniUM
 * (Ejercicio 1).
 */
public class PruebasGlobales {

	private static final String USUARIO_GEONAMES = "aadd";
	private static final String LINEA_DOBLE = "================================================================================";
	private static final String LINEA_SIMPLE = "--------------------------------------------------------------------------------";

	private static IServicioRestaurantes servicio;

	// Identificadores para las pruebas
	private static String idCasaPepe;
	private static String idPastaNonna;
	private static String idRestauranteVacio;

	// Interfaz funcional para capturar excepciones en los casos de error
	@FunctionalInterface
	private interface AccionPrueba {
		void ejecutar() throws Exception;
	}

	public static void main(String[] args) {
		try {
			imprimirCabeceraGeneral("TRICLINIUM - BATERÍA UNIFICADA DE PRUEBAS DEL SERVICIO");

			servicio = FactoriaServicios.getServicio(IServicioRestaurantes.class);

			// 0. Preparación y limpieza de la BD
			limpiarBaseDeDatos();

			// 1. Prueba aislada del proveedor externo GeoNames
			probarClienteGeonames();

			// 2. Historias de Usuario 1, 2, 3 y 4: Gestión de Restaurantes
			probarGestionRestaurantes();

			// 3. Historias de Usuario 5, 6, 7 y 8: Gestión de Platos y Carta
			probarGestionPlatosYCarta();

			// 4. Historia de Usuario 10: Consulta y filtrado de la carta
			probarConsultasCarta();

			// 5. Historia de Usuario 9: Búsqueda de restaurantes por criterios
			probarBusquedaRestaurantes();

			// 6. Ejercicio 2: Búsqueda de restaurantes de un propietario
			probarRestaurantesPropietario();

			// 7. Control de errores y validaciones
			probarCasosDeError();

			imprimirCabeceraGeneral("FIN DE LAS PRUEBAS - EJECUCIÓN COMPLETADA CON ÉXITO");

		} catch (Exception e) {
			System.err.println("\n[ERROR INESPERADO DURANTE LA EJECUCIÓN PRINCIPAL]");
			e.printStackTrace();
		}
	}

	// =========================================================================
	// 0. LIMPIEZA INICIAL DE LA BASE DE DATOS (JPA)
	// =========================================================================
	private static void limpiarBaseDeDatos() throws Exception {
		imprimirSeccion("0. PREPARACIÓN DEL ENTORNO Y CONEXIÓN JPA");
		IRepositorioRestauranteAdHoc repo = FactoriaRepositorios.getRepositorio(IRepositorioRestauranteAdHoc.class);
		List<Restaurante> existentes = repo.getAll();
		for (Restaurante r : existentes) {
			repo.delete(r);
		}
		System.out.println(
				" -> Conexión JPA verificada. Base de datos limpia (" + existentes.size() + " registros eliminados).");
	}

	// =========================================================================
	// 1. PRUEBA DEL PROVEEDOR EXTERNO GEONAMES
	// =========================================================================
	private static void probarClienteGeonames() {
		imprimirSeccion("1. PRUEBA DEL CLIENTE EXTERNO GEONAMES (API DOM XML)");
		IProveedorPuntosInteres proveedor = new ClienteGeonames(USUARIO_GEONAMES);

		probarConsultaGeonames(proveedor, "Murcia Centro (máx 3)", 37.984123, -1.129180, 3);
		probarConsultaGeonames(proveedor, "Madrid Puerta del Sol (máx 2)", 40.416920, -3.702440, 2);
		probarConsultaGeonames(proveedor, "Océano Atlántico - Sin resultados (máx 5)", 30.0, -40.0, 5);
	}

	private static void probarConsultaGeonames(IProveedorPuntosInteres proveedor, String titulo, double lat, double lng,
			int max) {
		System.out.println("\n [GeoNames] " + titulo + " [lat=" + lat + ", lng=" + lng + "]");
		try {
			List<PuntoInteres> puntos = proveedor.obtenerPuntoDeInteresMasCercanos(lat, lng, max);
			if (puntos.isEmpty()) {
				System.out.println("   (0 puntos de interés encontrados)");
			} else {
				for (int i = 0; i < puntos.size(); i++) {
					PuntoInteres p = puntos.get(i);
					System.out.printf("   %d. %-38s | %6.3f km | %s%n", (i + 1), recortaTexto(p.getNombre(), 38),
							p.getDistancia(), p.getUrlWikipedia());
				}
			}
		} catch (Exception e) {
			System.out.println("   -> ERROR GeoNames: " + e.getMessage());
		}
	}

	// =========================================================================
	// 2. GESTIÓN DE RESTAURANTES (HU 1, 2, 3 y 4)
	// =========================================================================
	private static void probarGestionRestaurantes() throws Exception {
		imprimirSeccion("2. GESTIÓN DE RESTAURANTES (ALTA, PUNTOS DE INTERÉS, MODIFICACIÓN Y CONSULTA)");

		// --- HU 1: Alta de restaurantes ---
		imprimirSubseccion("HU 1: Dar de alta restaurantes");
		idCasaPepe = servicio.darDeAltaUnRestaurante(
				new RestauranteAltaDTO("Casa Pepe", "Pepe García", "Cocina tradicional murciana", "968111222",
						"Calle Mayor 1, Murcia", 37.984123, -1.129180, "L-D 12:00-23:00", TipoCocina.ESPANOLA));
		System.out.println(" [+] Creado 'Casa Pepe' con ID: " + idCasaPepe);

		idPastaNonna = servicio.darDeAltaUnRestaurante(
				new RestauranteAltaDTO("Pasta Nonna", "Marco Rossi", "Auténtica pasta fresca italiana", "968333444",
						"Calle del Carmen 15, Cartagena", 37.6051, -0.9862, "M-D 13:00-23:30", TipoCocina.ITALIANA));
		System.out.println(" [+] Creado 'Pasta Nonna' con ID: " + idPastaNonna);

		idRestauranteVacio = servicio.darDeAltaUnRestaurante(
				new RestauranteAltaDTO("El Rincón Japonés", "Kenji Sato", "Sushi bar de próxima apertura", "968555666",
						"Gran Vía 20, Murcia", 37.9861, -1.1305, "J-D 20:00-00:00", TipoCocina.JAPONESA));
		System.out.println(" [+] Creado 'El Rincón Japonés' (sin platos) con ID: " + idRestauranteVacio);

		// --- HU 4: Recuperar restaurante recién creado (0 puntos de interés) ---
		imprimirSubseccion("HU 4: Recuperar restaurante recién creado (sin puntos de interés)");
		mostrarDetalleRestaurante(servicio.recuperarRestaurante(idCasaPepe));

		// --- HU 2: Asignar puntos de interés y comprobar reemplazo ---
		imprimirSubseccion("HU 2: Asignar 5 puntos de interés a 'Casa Pepe'");
		servicio.asignarPuntosDeInteresMasCercanosRestaurante(idCasaPepe, 5);
		mostrarDetalleRestaurante(servicio.recuperarRestaurante(idCasaPepe));

		imprimirSubseccion("HU 2: Reasignar 3 puntos de interés (debe reemplazar los 5 anteriores)");
		servicio.asignarPuntosDeInteresMasCercanosRestaurante(idCasaPepe, 3);
		mostrarDetalleRestaurante(servicio.recuperarRestaurante(idCasaPepe));

		// --- HU 3 (Caso A): Modificar datos sin cambiar coordenadas (mantiene puntos
		// de interés) ---
		imprimirSubseccion("HU 3 (Caso A): Modificar teléfono y horario (conserva los puntos de interés)");
		RestauranteModificacionDTO modSinCoordenadas = new RestauranteModificacionDTO("Cocina murciana renovada",
				"968999000", null, null, null, "L-S 13:00-22:30");
		servicio.modificarRestaurante(idCasaPepe, modSinCoordenadas);
		mostrarDetalleRestaurante(servicio.recuperarRestaurante(idCasaPepe));

		// --- HU 3 (Caso B): Modificar coordenadas (DEBE eliminar los puntos de
		// interés) ---
		imprimirSubseccion("HU 3 (Caso B): Modificar coordenadas geográficas (elimina puntos de interés)");
		RestauranteModificacionDTO modConCoordenadas = new RestauranteModificacionDTO(null, null,
				"Plaza Circular 2, Murcia", 37.9922, -1.1307, null);
		servicio.modificarRestaurante(idCasaPepe, modConCoordenadas);
		mostrarDetalleRestaurante(servicio.recuperarRestaurante(idCasaPepe));
	}

	// =========================================================================
	// 3. GESTIÓN DE PLATOS Y CARTA (HU 5, 6, 7 y 8)
	// =========================================================================
	private static void probarGestionPlatosYCarta() throws Exception {
		imprimirSeccion("3. GESTIÓN DE PLATOS Y CARTA (ALTA, MODIFICACIÓN, INCLUSIÓN/EXCLUSIÓN)");

		// --- HU 5: Alta de platos ---
		imprimirSubseccion("HU 5: Dar de alta platos en 'Casa Pepe' y 'Pasta Nonna'");
		servicio.darDeAltaUnPlato(idCasaPepe,
				new PlatoResumenDTO(null, "Paella Huertana", "Arroz con verduras de la huerta", 14.0, "ARROCES"));
		servicio.darDeAltaUnPlato(idCasaPepe,
				new PlatoResumenDTO(null, "Gazpacho", "Sopa fría de tomate y pepino", 6.0, "ENTRANTES"));
		servicio.darDeAltaUnPlato(idCasaPepe,
				new PlatoResumenDTO(null, "Zarangollo", "Revuelto de calabacín y cebolla", 8.0, "ENTRANTES"));
		servicio.darDeAltaUnPlato(idCasaPepe,
				new PlatoResumenDTO(null, "Cordero Asado", "Paletilla de cordero al horno de leña", 22.0, "CARNES"));

		servicio.darDeAltaUnPlato(idPastaNonna,
				new PlatoResumenDTO(null, "Pizza Margarita", "Tomate San Marzano y mozzarella", 9.5, "PIZZAS"));
		servicio.darDeAltaUnPlato(idPastaNonna,
				new PlatoResumenDTO(null, "Espaguetis Carbonara", "Con guanciale y pecorino", 10.5, "PASTAS"));

		imprimirListaPlatos("Carta inicial de 'Casa Pepe' (todos los platos se crean incluidos):",
				servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, null, null));

		// --- HU 6: Modificar los datos de un plato ---
		imprimirSubseccion("HU 6: Modificar datos de un plato (nombre, descripción, precio y categoría)");
		PlatoResumenDTO platoPaella = servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, null, "Paella")
				.get(0);
		System.out.println(" -> Antes de modificar: " + formatearPlato(platoPaella));

		PlatoResumenDTO paellaModificada = new PlatoResumenDTO(platoPaella.getId(), "Arroz y Costillejas",
				"Arroz tradicional con costillejas", 12.0, "ARROCES");
		servicio.modificarPlato(idCasaPepe, paellaModificada);

		PlatoResumenDTO platoTrasMod = servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, null, "Costillejas")
				.get(0);
		System.out.println(" -> Después de modificar: " + formatearPlato(platoTrasMod));

		// --- HU 7 y HU 8: Excluir e incluir platos en la carta y consultar excluidos
		// ---
		imprimirSubseccion("HU 7 y HU 8: Excluir plato de la carta y consultar platos excluidos");
		String idCordero = servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, null, "Cordero").get(0).getId();
		System.out.println(" -> Excluyendo 'Cordero Asado' (ID: " + idCordero + ") de la carta de Casa Pepe...");
		servicio.modificarPlatoEnCarta(idCasaPepe, idCordero, false);

		imprimirListaPlatos("Platos EXCLUIDOS de 'Casa Pepe':", servicio.recuperarPlatosExcluidos(idCasaPepe));
		imprimirListaPlatos("Platos INCLUIDOS actualmente en 'Casa Pepe':",
				servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, null, null));

		imprimirSubseccion("HU 7: Volver a incluir un plato y excluirlo de nuevo para pruebas de precio medio");
		servicio.modificarPlatoEnCarta(idCasaPepe, idCordero, true);
		System.out.println(" -> 'Cordero Asado' re-incluido. Platos excluidos ahora: "
				+ servicio.recuperarPlatosExcluidos(idCasaPepe).size());
		servicio.modificarPlatoEnCarta(idCasaPepe, idCordero, false);
		System.out.println(
				" -> 'Cordero Asado' excluido nuevamente. (Precio medio de Casa Pepe queda en (12 + 6 + 8) / 3 = 8.67 EUR)");
	}

	// =========================================================================
	// 4. CONSULTA Y FILTRADO DE LA CARTA (HU 10)
	// =========================================================================
	private static void probarConsultasCarta() throws Exception {
		imprimirSeccion("4. CONSULTA Y FILTRADO DE LA CARTA DE UN RESTAURANTE (HU 10)");

		imprimirListaPlatos("1. Carta completa de Casa Pepe (sin filtros):",
				servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, null, null));

		imprimirListaPlatos("2. Filtro por categoría 'entrantes' (case-insensitive):",
				servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, "entrantes", null));

		imprimirListaPlatos("3. Filtro por precio máximo <= 8.0 EUR:",
				servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, 8.0, null, null));

		imprimirListaPlatos("4. Filtro por texto 'calabacín' (en nombre o descripción, case-insensitive):",
				servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, null, "CALABACÍN"));

		imprimirListaPlatos("5. Filtro combinado (categoría 'ENTRANTES' + precio <= 6.50 + texto 'tomate'):",
				servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, 6.50, "ENTRANTES", "tomate"));
	}

	// =========================================================================
	// 5. BÚSQUEDA DE RESTAURANTES POR CRITERIOS (HU 9)
	// =========================================================================
	private static void probarBusquedaRestaurantes() throws Exception {
		imprimirSeccion("5. BÚSQUEDA DE RESTAURANTES POR CRITERIOS (HU 9)");

		imprimirListaRestaurantes("1. Todos los restaurantes (sin filtros):",
				servicio.buscarRestaurantesUsandoCriterios(null, null, null, null));

		imprimirListaRestaurantes("2. Filtro por nombre parcial 'pepe' (case-insensitive):",
				servicio.buscarRestaurantesUsandoCriterios("pepe", null, null, null));

		imprimirListaRestaurantes("3. Filtro por dirección parcial 'murcia' (case-insensitive):",
				servicio.buscarRestaurantesUsandoCriterios(null, null, null, "murcia"));

		imprimirListaRestaurantes("4. Filtro por TipoCocina.ITALIANA:",
				servicio.buscarRestaurantesUsandoCriterios(null, TipoCocina.ITALIANA, null, null));

		imprimirListaRestaurantes(
				"5. Filtro por precio medio <= 9.0 EUR (Casa Pepe = 8.67 EUR entra; Rincón Japonés sin platos NO entra):",
				servicio.buscarRestaurantesUsandoCriterios(null, null, 9.0, null));

		imprimirListaRestaurantes(
				"6. Filtro combinado (Cocina ITALIANA + precio medio <= 10.0 EUR + dirección 'cartagena'):",
				servicio.buscarRestaurantesUsandoCriterios(null, TipoCocina.ITALIANA, 10.0, "cartagena"));
	}

	// =========================================================================
	// 6. RESTAURANTES DE UN PROPIETARIO (EJERCICIO 2)
	// =========================================================================
	private static void probarRestaurantesPropietario() throws Exception {
		imprimirSeccion("6. RESTAURANTES CREADOS POR UN PROPIETARIO (EJERCICIO 2)");

		// Segundo restaurante de Pepe, sin platos, para comprobar varios resultados,
		// el orden por nombre y el precio medio nulo (LEFT JOIN)
		imprimirSubseccion("Preparación: alta de un segundo restaurante de 'Pepe García' (sin platos)");
		String idCasaPepeII = servicio.darDeAltaUnRestaurante(
				new RestauranteAltaDTO("Bodega de Pepe", "Pepe García", "Tapas y vinos de la tierra", "968777888",
						"Calle Trapería 5, Murcia", 37.9850, -1.1300, "L-S 19:00-00:00", TipoCocina.ESPANOLA));
		System.out.println(" [+] Creado 'Bodega de Pepe' con ID: " + idCasaPepeII);

		imprimirListaRestaurantes(
				"1. Restaurantes de 'Pepe García' (2, ordenados por nombre; Bodega sin precio medio, Casa Pepe = 8.67 EUR):",
				servicio.verRestaurantesCreados("Pepe García"));

		imprimirListaRestaurantes("2. Restaurantes de 'Kenji Sato' (1 restaurante sin platos en carta):",
				servicio.verRestaurantesCreados("Kenji Sato"));

		imprimirListaRestaurantes("3. Propietario sin restaurantes 'Ana López' (lista vacía, sin excepción):",
				servicio.verRestaurantesCreados("Ana López"));

		imprimirListaRestaurantes(
				"4. 'pepe garcía' en minúsculas (MySQL compara sin distinguir mayúsculas ni acentos):",
				servicio.verRestaurantesCreados("pepe garcía"));
	}

	// =========================================================================
	// 7. PRUEBAS DE VALIDACIÓN Y CONTROL DE ERRORES
	// =========================================================================
	private static void probarCasosDeError() throws Exception {
		imprimirSeccion("7. CONTROL DE ERRORES Y VALIDACIÓN DE PARÁMETROS");

		probarError("Alta de restaurante con nombre nulo o vacío",
				() -> servicio.darDeAltaUnRestaurante(new RestauranteAltaDTO("   ", "Pepe", "Desc", "968000000",
						"Murcia", 37.9, -1.1, "L-D", TipoCocina.ESPANOLA)));
		probarError("Alta de restaurante con latitud nula",
				() -> servicio.darDeAltaUnRestaurante(new RestauranteAltaDTO("Sin coordenadas", "Pepe", "Desc",
						"968000000", "Murcia", null, -1.1, "L-D", TipoCocina.ESPANOLA)));
		probarError("Recuperar restaurante con ID inexistente",
				() -> servicio.recuperarRestaurante("id-inexistente-999"));

		probarError("Asignar puntos de interés con max <= 0",
				() -> servicio.asignarPuntosDeInteresMasCercanosRestaurante(idCasaPepe, 0));

		probarError("Asignar puntos de interés a restaurante inexistente",
				() -> servicio.asignarPuntosDeInteresMasCercanosRestaurante("id-inexistente-999", 3));

		probarError("Alta de plato con precio negativo", () -> servicio.darDeAltaUnPlato(idCasaPepe,
				new PlatoResumenDTO(null, "Plato Erróneo", "Desc", -5.0, "OTROS")));

		probarError("Modificar estado de un plato inexistente en carta",
				() -> servicio.modificarPlatoEnCarta(idCasaPepe, "id-plato-falso", false));

		probarError("Buscar restaurantes con texto de nombre en blanco",
				() -> servicio.buscarRestaurantesUsandoCriterios("   ", null, null, null));

		probarError("Consultar carta de un restaurante inexistente",
				() -> servicio.consultarPlatosIncluidosEnLaCarta("id-falso", null, null, null));

		probarError("Consultar carta con precio máximo negativo",
				() -> servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, -10.0, null, null));

		probarError("Ver restaurantes de un propietario nulo", () -> servicio.verRestaurantesCreados(null));

		probarError("Ver restaurantes de un propietario en blanco", () -> servicio.verRestaurantesCreados("   "));

		// Un plato real de Casa Pepe para modificarlo con datos inválidos
		String idPlatoReal = servicio.consultarPlatosIncluidosEnLaCarta(idCasaPepe, null, null, null).get(0).getId();

		probarError("Alta de restaurante con DTO nulo", IllegalArgumentException.class,
				() -> servicio.darDeAltaUnRestaurante(null));
		probarError("Alta de plato con DTO nulo", IllegalArgumentException.class,
				() -> servicio.darDeAltaUnPlato(idCasaPepe, null));
		probarError("Alta de plato con precio nulo", IllegalArgumentException.class,
				() -> servicio.darDeAltaUnPlato(idCasaPepe, new PlatoResumenDTO(null, "Plato", "Desc", null, "OTROS")));
		probarError("Alta de plato inválido en restaurante inexistente", IllegalArgumentException.class, () -> servicio
				.darDeAltaUnPlato("id-inexistente-999", new PlatoResumenDTO(null, "Plato", "Desc", -1.0, "OTROS")));
		probarError("Modificar plato con DTO nulo", IllegalArgumentException.class,
				() -> servicio.modificarPlato(idCasaPepe, null));
		probarError("Modificar plato con precio negativo", IllegalArgumentException.class,
				() -> servicio.modificarPlato(idCasaPepe, new PlatoResumenDTO(idPlatoReal, null, null, -3.0, null)));
		probarError("Modificar plato con nombre en blanco", IllegalArgumentException.class,
				() -> servicio.modificarPlato(idCasaPepe, new PlatoResumenDTO(idPlatoReal, "   ", null, null, null)));
		probarError("Modificar plato sin ningún dato", IllegalArgumentException.class,
				() -> servicio.modificarPlato(idCasaPepe, new PlatoResumenDTO(idPlatoReal, null, null, null, null)));
		probarError("Modificar restaurante con DTO nulo", IllegalArgumentException.class,
				() -> servicio.modificarRestaurante(idCasaPepe, null));
		probarError("Modificar restaurante sin ningún dato", IllegalArgumentException.class, () -> servicio
				.modificarRestaurante(idCasaPepe, new RestauranteModificacionDTO(null, null, null, null, null, null)));
	}

	// =========================================================================
	// MÉTODOS AUXILIARES DE FORMATEO POR CONSOLA
	// =========================================================================

	private static void imprimirCabeceraGeneral(String titulo) {
		System.out.println("\n" + LINEA_DOBLE);
		System.out.println("  " + titulo);
		System.out.println(LINEA_DOBLE);
	}

	private static void imprimirSeccion(String titulo) {
		System.out.println("\n" + LINEA_DOBLE);
		System.out.println("  " + titulo);
		System.out.println(LINEA_SIMPLE);
	}

	private static void imprimirSubseccion(String subtitulo) {
		System.out.println("\n>>> " + subtitulo);
	}

	private static void mostrarDetalleRestaurante(RestauranteDetalleDTO r) {
		System.out.println("  +----------------------------------------------------------------------------");
		System.out.printf("  | Nombre:       %-25s | Propietario: %s%n", r.getNombre(), r.getPropietario());
		System.out.printf("  | Cocina:       %-25s | Teléfono:    %s%n", r.getTipoCocina(), r.getTelefono());
		System.out.printf("  | Dirección:    %-25s | Horario:     %s%n", r.getDireccion(), r.getHorario());
		System.out.printf("  | Coordenadas:  lat %.6f, lng %.6f%n", r.getLatitud(), r.getLongitud());
		System.out.printf("  | Descripción:  %s%n", r.getDescripcion());
		System.out.println("  | Puntos de interés (" + r.getPuntosInteres().size() + "):");
		if (r.getPuntosInteres().isEmpty()) {
			System.out.println("  |    (Ninguno asociado)");
		} else {
			for (int i = 0; i < r.getPuntosInteres().size(); i++) {
				PuntoInteres p = r.getPuntosInteres().get(i);
				System.out.printf("  |    %d. %-35s (%6.3f km) -> %s%n", (i + 1), recortaTexto(p.getNombre(), 35),
						p.getDistancia(), p.getUrlWikipedia());
			}
		}
		System.out.println("  +----------------------------------------------------------------------------");
	}

	private static void imprimirListaPlatos(String titulo, List<PlatoResumenDTO> platos) {
		System.out.println("\n  * " + titulo + " [" + platos.size() + " plato(s)]");
		if (platos.isEmpty()) {
			System.out.println("      (Sin resultados)");
			return;
		}
		for (PlatoResumenDTO p : platos) {
			System.out.println("      - " + formatearPlato(p));
		}
	}

	private static String formatearPlato(PlatoResumenDTO p) {
		return String.format("%-22s | %-10s | %6.2f EUR | %s (ID: %s)", p.getNombre(), p.getCategoria(), p.getPrecio(),
				p.getDescripcion(), p.getId());
	}

	private static void imprimirListaRestaurantes(String titulo, List<?> restaurantes) {
		System.out.println("\n  * " + titulo + " [" + restaurantes.size() + " resultado(s)]");
		if (restaurantes.isEmpty()) {
			System.out.println("      (Sin resultados)");
			return;
		}
		for (Object r : restaurantes) {
			System.out.println("      - " + r.toString());
		}
	}

	private static void probarError(String descripcion, AccionPrueba accion) {
		probarError(descripcion, Exception.class, accion);
	}

	private static void probarError(String descripcion, Class<? extends Exception> esperada, AccionPrueba accion) {
		try {
			accion.ejecutar();
			System.out.printf("  [FALLO] %-52s -> NO lanzó excepción%n", descripcion);
		} catch (Exception e) {
			// Un NullPointerException nunca es respuesta válida: significa que faltó
			// validar
			if (e instanceof NullPointerException || !esperada.isInstance(e)) {
				System.out.printf("  [FALLO] %-52s -> lanzó %s (se esperaba %s)%n", descripcion,
						e.getClass().getSimpleName(), esperada.getSimpleName());
			} else {
				System.out.printf("  [OK]    %-52s -> Capturada %s: %s%n", descripcion, e.getClass().getSimpleName(),
						e.getMessage());
			}
		}
	}

	private static String recortaTexto(String texto, int max) {
		if (texto == null) {
			return "";
		}
		return texto.length() <= max ? texto : texto.substring(0, max - 3) + "...";
	}
}