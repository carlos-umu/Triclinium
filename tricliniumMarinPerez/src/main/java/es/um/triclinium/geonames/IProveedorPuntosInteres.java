package es.um.triclinium.geonames;

import java.util.List;

import es.um.triclinium.modelo.PuntoInteres;
/*
 * Contrato con el proveedor  de puntos de interés
 * 
 * Se crea para que el servicio dependa de esta interfaz y no de 
 * Geonames directamente, es decir si en el futuro cambia el proveedor
 * no afectaría, el servicio no se toca.
 */

public interface IProveedorPuntosInteres {

	List<PuntoInteres> obtenerPuntoDeInteresMasCercanos(double latitud, double longitud, int numeroDePuntosSolicitados)
			throws GeonamesException;
}
