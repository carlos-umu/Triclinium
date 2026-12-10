package es.um.triclinium.geonames;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import es.um.triclinium.modelo.PuntoInteres;

/*
 * Clase encargada de obtener los puntos de interes de Geonames
 * con findNearbyWikipedia 
 *  
 * 1.Crear url de la request
 * 2.Usar la api Dom
 * 3.Comprobar errores
 * 4.Convertir los objetos en un array de puntosInteres
 * 
 * */

public class ClienteGeonames implements IProveedorPuntosInteres {

	private static final String URL_BASE = "http://api.geonames.org/findNearbyWikipedia";
	private static final String IDIOMA = "ES";
	private static final int RADIO_KM = 20;
	private static final int MAX_FILAS_DEVUELTAS = 500;
	private static final int LONGITUD_MAX_DESCRIPCION = 1000;

	private final String usuario;

	public ClienteGeonames(String usuario) {
		this.usuario = usuario;
	}

	/*
	 * Se encarga de devolver los puntos de interes mas cercanos, le pasas latitud,
	 * longitud y numero de puntos maximo que quieres que te devuelva, comprueba que
	 * sea almenos un punto creala url , lee el xml, comprueba si hay errores y
	 * extrae los puntos de interes, ordenandolos por distancia y en caso de que
	 * sean mas los devueltos que los solicitados se crea una subcadena con solo los
	 * solicitados
	 */
	@Override
	public List<PuntoInteres> obtenerPuntoDeInteresMasCercanos(double latitud, double longitud,
			int numeroDePuntosSolicitados) throws GeonamesException {

		if (numeroDePuntosSolicitados <= 0) {
			throw new IllegalArgumentException("El número de puntos de interés solicitados debe ser mayor que 0.");
		}

		String url = contruirUrl(latitud, longitud, numeroDePuntosSolicitados);
		Document documento = leerXml(url);
		comprobarSiGeonamesDevolvioError(documento);

		List<PuntoInteres> puntosInteresDelDocumento = extraerPuntosDeInteresDelDocumentoXML(documento);

		puntosInteresDelDocumento.sort(Comparator.comparingDouble(PuntoInteres::getDistancia));

		if (puntosInteresDelDocumento.size() > numeroDePuntosSolicitados) {
			puntosInteresDelDocumento = new ArrayList<>(
					puntosInteresDelDocumento.subList(0, numeroDePuntosSolicitados));
		}
		return puntosInteresDelDocumento;
	}

	private String contruirUrl(double latitud, double longitud, int numeroDePuntosSolicitados) {
		return String.format(Locale.ROOT, "%s?username=%s&lang=%s&lat=%.6f&lng=%.6f&radius=%d&maxRows=%d", URL_BASE,
				usuario, IDIOMA, latitud, longitud, RADIO_KM, Math.min(numeroDePuntosSolicitados, MAX_FILAS_DEVUELTAS));
	}

	private Document leerXml(String url) throws GeonamesException {
		try {
			DocumentBuilderFactory factoria = DocumentBuilderFactory.newInstance();
			factoria.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			DocumentBuilder analizador = factoria.newDocumentBuilder();
			return analizador.parse(url);
		} catch (ParserConfigurationException | SAXException | IOException e) {
			throw new GeonamesException("No se pudo obtener o interpretar la respuesta de GeoNames", e);
		}
	}

	/*
	 * Cuando falla geonames responde con <status message= "" value =""/>
	 */
	private void comprobarSiGeonamesDevolvioError(Document documento) throws GeonamesException {
		NodeList estados = documento.getElementsByTagName("status");
		if (estados.getLength() > 0) {
			Element status = (Element) estados.item(0);
			throw new GeonamesException("Geonames devolvió un error (código " + status.getAttribute("value") + "): "
					+ status.getAttribute("message"));
		}
	}

	/*
	 * Convierte cada <entry> del XML en un PuntoInteres GetElementbyTagName
	 * devuelve NodeList hay que convertirlo cada uno a element
	 */
	private List<PuntoInteres> extraerPuntosDeInteresDelDocumentoXML(Document documento) throws GeonamesException {
		List<PuntoInteres> puntosDelDocumento = new ArrayList<>();

		NodeList entradas = documento.getElementsByTagName("entry");

		for (int i = 0; i < entradas.getLength(); i++) {
			Element entrada = (Element) entradas.item(i);

			String titulo = texto(entrada, "title");
			String resumen = texto(entrada, "summary");
			String urlWiki = texto(entrada, "wikipediaUrl");
			String distancia = texto(entrada, "distance");

			if (titulo == null || distancia == null) {
				throw new GeonamesException("Respuesta de Geonames con formato inesperado, sin titulo o distancia.");
			}

			double km;
			try {
				km = Double.parseDouble(distancia);
			} catch (NumberFormatException e) {
				throw new GeonamesException("Distancia no valida en la respuesta " + distancia, e);

			}
			puntosDelDocumento
					.add(new PuntoInteres(titulo, recortar(resumen), km, normalizarUrlAnadiendoHttps(urlWiki)));
		}

		return puntosDelDocumento;
	}

	/*
	 * Devuelve el texto del primer hijo o null si no existe
	 */
	private String texto(Element padre, String etiqueta) {

		NodeList nodos = padre.getElementsByTagName(etiqueta);

		if (nodos.getLength() == 0) {
			return null;
		}
		return nodos.item(0).getTextContent().trim();
	}

	/*
	 * Evitar que un resumen largo desborde la columna en la base de datos en caso
	 * de desbordar coge del 0 a la variable longitud maxima establecida arriba
	 */
	private String recortar(String resumen) {

		if (resumen == null || resumen.length() <= LONGITUD_MAX_DESCRIPCION) {
			return resumen;
		}

		return resumen.substring(0, LONGITUD_MAX_DESCRIPCION);
	}

	/*
	 * Geonames devuelve la ruta sin el https:// aqui se lo añadimos o null
	 */
	private String normalizarUrlAnadiendoHttps(String url) {

		if (url == null || url.isEmpty()) {
			return null;
		}

		return url.startsWith("http") ? url : "https://" + url;
	}

}
