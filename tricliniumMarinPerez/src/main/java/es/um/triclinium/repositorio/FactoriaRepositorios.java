package es.um.triclinium.repositorio;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/*
 * Factoría que encapsula la implementación del repositorio.
 * 
 * Utiliza un fichero de propiedades para cargar la implementación del repositorio.
 * 
 * Abre el fichero, lo carga en propiedades, busca el nombre de interfaz que pides
 * sino esta lanza excepción y si esta se crea el objeto de la clase indicada
 */

public class FactoriaRepositorios {

	private static final String FICHERO = "repositorios.properties";

	@SuppressWarnings("unchecked")
	public static <T> T getRepositorio(Class<T> contrato) {
		try (InputStream in = FactoriaRepositorios.class.getClassLoader().getResourceAsStream(FICHERO)) {
			Properties propiedades = new Properties();
			propiedades.load(in);
			String implementacion = propiedades.getProperty(contrato.getName());
			if (implementacion == null) {
				throw new IllegalArgumentException("No hay implementación configurada para " + contrato.getName());
			}
			return (T) Class.forName(implementacion).getDeclaredConstructor().newInstance();
		} catch (IOException | ReflectiveOperationException e) {
			throw new RuntimeException("No se pudo crear el repositorio " + contrato.getName());
		}
	}

}
