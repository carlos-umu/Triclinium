package es.um.triclinium.repositorio;

public class RepositorioException extends Exception {

	private static final long serialVersionUID = 1L;

	public RepositorioException(String msg, Throwable causa) {
		super(msg, causa);
	}

	public RepositorioException(String msg) {
		super(msg);
	}

}