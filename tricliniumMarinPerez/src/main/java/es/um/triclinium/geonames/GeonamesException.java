package es.um.triclinium.geonames;

/*
 * Fuente para los errores de la fuente externa de puntos
 * de interés (tipicos como sin conexion, usuario no valido ...)
 * */
public class GeonamesException extends Exception {

	private static final long serialVersionUID = 1L;

	public GeonamesException(String msg) {
		super(msg);
	}

	public GeonamesException(String msg, Throwable causa) {
		super(msg, causa);
	}
}
