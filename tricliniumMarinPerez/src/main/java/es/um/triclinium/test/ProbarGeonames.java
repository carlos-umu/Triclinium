package es.um.triclinium.test;

import java.util.List;

import es.um.triclinium.geonames.ClienteGeonames;
import es.um.triclinium.geonames.GeonamesException;
import es.um.triclinium.geonames.IProveedorPuntosInteres;
import es.um.triclinium.modelo.PuntoInteres;

/*
 * Clase para probar geonames
 * */
public class ProbarGeonames {
	private static final String USUARIO = "aadd";

	public static void main(String[] args) {
		IProveedorPuntosInteres proveedor = new ClienteGeonames(USUARIO);

		// Coordenadas
		double latMurcia = 37.984123153048316;
		double lngMurcia = -1.1291804565199284;

		double latMadrid = 40.41692;
		double lngMadrid = -3.70244;

		// Murcia
		probar(proveedor, "Murcia, 3 puntos más cercanos", latMurcia, lngMurcia, 3);
		probar(proveedor, "Murcia, 10 puntos más cercanos", latMurcia, lngMurcia, 10);

		// Madrid
		probar(proveedor, "Madrid, 2 puntos más cercanos", latMadrid, lngMadrid, 2);
		probar(proveedor, "Madrid, 7 puntos más cercanos", latMadrid, lngMadrid, 7);

		probar(proveedor, "Atlantico, 0 puntos cerca", 30.0, -40.0, 5);

	}

	private static void probar(IProveedorPuntosInteres proveedor, String titulo, double lat, double lng, int max) {
		System.out.println("\n===> " + titulo);
		try {
			List<PuntoInteres> puntos = proveedor.obtenerPuntoDeInteresMasCercanos(lat, lng, max);

			for (PuntoInteres p : puntos) {
				System.out.printf("  %-40s %7.3f km  %s%n", p.getNombre(), p.getDistancia(), p.getUrlWikipedia());
			}

		} catch (GeonamesException e) {
			System.out.println("  -> ERROR: " + e.getMessage());
		}
	}
}
