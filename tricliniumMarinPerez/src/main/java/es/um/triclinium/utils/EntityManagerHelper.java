package es.um.triclinium.utils;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

//controlar en entorno multihilo los entityManager
public class EntityManagerHelper {
	private static EntityManagerFactory entityManagerFactory;
	private static final ThreadLocal<EntityManager> entityManagerHolder;

	// crea la factoria solo cuando se carga la primera vez
	static {
		// encuestas es el nombre de la unidad de persistencia, tiene que coincidir creo
		// con lo de persistence.xml
		entityManagerFactory = Persistence.createEntityManagerFactory("triclinium");
		// ThreadLocal: tiene que ser ThreadSafe (un entity manager por hilo)
		entityManagerHolder = new ThreadLocal<EntityManager>();
	}

	public static EntityManager getEntityManager() {// cada vez que se intenta obtener mira el hilo actual, si hay
													// entity manager , lo devuelve, sino crea uno nuevo.
		EntityManager entityManager = entityManagerHolder.get();
		if (entityManager == null || !entityManager.isOpen()) {
			entityManager = entityManagerFactory.createEntityManager();
			entityManagerHolder.set(entityManager);
		}
		return entityManager;
	}

	public static void closeEntityManager() {// siempre que terminamos de usarlo hay que cerrarlo
		EntityManager entityManager = entityManagerHolder.get();
		if (entityManager != null) {
			entityManagerHolder.remove();
			entityManager.close();
		}
	}
}
