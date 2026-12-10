
package es.um.triclinium.test;

import es.um.triclinium.dto.RestauranteAltaDTO;
import es.um.triclinium.dto.RestauranteDetalleDTO;
import es.um.triclinium.dto.RestauranteModificacionDTO;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.servicio.FactoriaServicios;
import es.um.triclinium.servicio.IServicioRestaurantes;

/**
 * Prueba de los 4 métodos del servicio: alta, asignar puntos de interés,
 * modificar y recuperar.
 */
public class ProbarServicioRestaurante {

	public static void main(String[] args) throws Exception {

		IServicioRestaurantes servicio = FactoriaServicios.getServicio(IServicioRestaurantes.class);

		// ---------------------------------------------------------
		imprimirPorTerminalTitulo("DAR DE ALTA DE UN RESTAURANTE");
		RestauranteAltaDTO restauranteNuevo = new RestauranteAltaDTO("Casa Prueba", "Ana Perez", "Cocina de prueba",
				"968123456", "Calle Mayor 1, Murcia", 37.984123, -1.129180, "L-D 12:00-23:00", TipoCocina.ESPANOLA);

		String id = servicio.darDeAltaUnRestaurante(restauranteNuevo);
		System.out.println("Restaurante creado con id : " + id);

		// ---------------------------------------------------------
		imprimirPorTerminalTitulo("RECUPERAR EL RESTAURANTE RECIEN CREADO CON 0 PUNTOS DE INTERES");
		mostrarDetallesDeUnRestaurante(servicio.recuperarRestaurante(id));

		// ---------------------------------------------------------
		imprimirPorTerminalTitulo("ASIGNAR PUNTOS DE INTERES AL RESTAURANTE RECIEN CREADO");
		servicio.asignarPuntosDeInteresMasCercanosRestaurante(id, 3);
		mostrarDetallesDeUnRestaurante(servicio.recuperarRestaurante(id));

		// ---------------------------------------------------------
		imprimirPorTerminalTitulo("MODIFICAR HOARIO Y TELEFONO DEL RESTAURANTE");
		RestauranteModificacionDTO rModificado = new RestauranteModificacionDTO(null, "968000000", null, null, null,
				"L-S 13:00-22:00");

		servicio.modificarRestaurante(id, rModificado);
		mostrarDetallesDeUnRestaurante(servicio.recuperarRestaurante(id));

		// ---------------------------------------------------------
		imprimirPorTerminalTitulo("MODIFICAR COORDENADAS GEOGRAFICAS");
		RestauranteModificacionDTO rModificado2 = new RestauranteModificacionDTO(null, null, null, 37.60, -0.98, null);

		servicio.modificarRestaurante(id, rModificado2);
		mostrarDetallesDeUnRestaurante(servicio.recuperarRestaurante(id));

		imprimirPorTerminalTitulo("FIN DE LA PRUEBA");
	}

	// ---------------------------------------------------------------
	// Métodos auxiliares para imprimir
	// ---------------------------------------------------------------

	private static void imprimirPorTerminalTitulo(String texto) {
		System.out.println();
		System.out.println("==================================================");
		System.out.println(" " + texto);
		System.out.println("==================================================");
	}

	private static void mostrarDetallesDeUnRestaurante(RestauranteDetalleDTO r) {
		System.out.println("Nombre:      " + r.getNombre());
		System.out.println("Propietario: " + r.getPropietario());
		System.out.println("Descripcion: " + r.getDescripcion());
		System.out.println("Telefono:    " + r.getTelefono());
		System.out.println("Direccion:   " + r.getDireccion());
		System.out.println("Coordenadas: lat " + r.getLatitud() + " | lng " + r.getLongitud());
		System.out.println("Horario:     " + r.getHorario());
		System.out.println("Cocina:      " + r.getTipoCocina());
		System.out.println("Puntos de interes (" + r.getPuntosInteres().size() + "):");
		for (int i = 0; i < r.getPuntosInteres().size(); i++) {
			System.out.println("   " + (i + 1) + ". " + r.getPuntosInteres().get(i).getNombre() + " ("
					+ r.getPuntosInteres().get(i).getDistancia() + " km)");
		}
	}

	/** Acción que puede lanzar excepciones. */
	private interface Accion {
		void ejecutar() throws Exception;
	}

}