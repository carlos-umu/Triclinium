package es.um.triclinium.repositorio;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

//REPOSITORIOENCUESTAJPA---->REPOSITORIOJPA---->REPOSITORIOSTRING--->REPOSITORIO

import es.um.triclinium.utils.EntityManagerHelper;

/*
 * Todos los metodos siguen el mismo patrón:
 * 1.Obtienen un entityManager
 * 2.Abren una transacción
 * 3.Hacer la operación
 * 4.Commit
 * 5.Si error, lanzar RepositorioException
 * 6.En el finally si sigue activa se deshace y sino se cierra
 * */
public abstract class RepositorioJPA<T extends IIdentificable> implements IRepositorioString<T> {

	// Metodo que se define en cada repositorio concreto
	public abstract Class<T> getClase();

	@Override
	public String add(T entity) throws RepositorioException {
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			// AÑADIR AL REPO ES PERSISTIR LA ENTIDAD PORQUE NO TENEMOS NADA
			// ESTE BLOQUE ES SIEMPRE IGUAL TRY CATCH CON UN BEGIN-COMMIT
			em.getTransaction().begin();
			em.persist(entity);
			em.getTransaction().commit();
		} catch (RuntimeException e) {
			throw new RepositorioException("Error al guardar la entidad", e);// EL REPO SIEMPRE DEVUELVE ESTA EXCEPCION
		} finally {// SI EL COMMIT SE HA EJECUTADO SE CIERRA , SI HA FALLADO LA TRANSACCIÓN SIGUE
					// ACTIVA Y SE HACE UN ROLLBACK PARA TERMINAR LA TRANSACCIÓN HASTA QUE SE HACE
					// EL COMMIT
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			EntityManagerHelper.closeEntityManager();
		}
		return entity.getId(); // SIEMPRE SE DEVUELVE EL ID
	}

	@Override
	public void update(T entity) throws RepositorioException, EntidadNoEncontradaException {
		// LE LLEGA LA ENTIDAD ENTERA
		// EL UPDATE NO TIENE UNA FUNCIÓN COMO TAL, CUANDO HACES UN SET NOMBRE EL PROPIO
		// ENTITY MANAGER VE EL CAMBIO
		// SIN EMBARGO NO SABES SI SE HAN HECHO LOS SET EN EL CONTEXTO DE PERSISTENCIA
		// PARA QUE LOS PUEDA VER EL ENTITY MANAGER
		// POR ES CUANDO NOS LLEGA HACES UNA COMPROBACION DE SI LA ENTIDAD EXISTE
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			em.getTransaction().begin();

			T instancia = em.find(getClase(), entity.getId());// COMPROBAR EXISTE, IMPORTANTE HACER EL FIND PORQUE SINO
																// EL MERGE LO INSERTA
			if (instancia == null) {
				throw new EntidadNoEncontradaException(entity.getId() + " no existe en el repositorio");
			}
			entity = em.merge(entity); // SI SI LA HA ENCONTRADO HACES EL UPDATE -> QUE ES UN MERGE
			em.getTransaction().commit(); // COMO NO SABES SI ESTA EN EL CONTEXTO DE PERSISTENCIA , TE ASEGURAS CON EL
											// MERGE QUE SI O SI LO METE AL CONTEXTO DE PERSISTENCIA
		} catch (RuntimeException e) {
			throw new RepositorioException("Error al actualizar la entidad con id " + entity.getId(), e);
		} finally {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			EntityManagerHelper.closeEntityManager();
		}
	}

	@Override
	public void delete(T entity) throws RepositorioException, EntidadNoEncontradaException {
		// COMO ES BORRAR TE PUEDE PASAR QUE LA INSTANCIA QUE TE PASAN NO ESTA EN EL
		// CONTEXTO DE PERSISTENCIA ,
		// POR ESO HACES LA COMPROBACION
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			em.getTransaction().begin();
			T instancia = em.find(getClase(), entity.getId());// COMPROBACIÓN DE SI EXISTE
			if (instancia == null) {
				throw new EntidadNoEncontradaException(entity.getId() + " no existe en el repositorio");
			}
			em.remove(instancia);// BORRAS LA INSTANCIA Y NO LA ENTIDAD !!!!
			em.getTransaction().commit();// CONFIRMAS QUE SE BORRA
		} catch (RuntimeException e) {
			throw new RepositorioException("Error al borrar la entidad con id " + entity.getId(), e);
		} finally {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			EntityManagerHelper.closeEntityManager();
		}
	}

	@Override
	public T getById(String id) throws EntidadNoEncontradaException, RepositorioException {
		// ES EL FIND TAL CUAL, SI LA ENCUENTRA DEVUELVE EL ID SINO INSTANCIA NO
		// ENCONTRADA Y YA
		try {
			EntityManager em = EntityManagerHelper.getEntityManager();

			T instancia = em.find(getClase(), id);

			if (instancia == null) {
				throw new EntidadNoEncontradaException(id + " no existe en el repositorio");
			}
			return instancia;

		} catch (RuntimeException e) {
			throw new RepositorioException("Error al recuperar la entidad con id " + id, e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

	@Override
	public List<T> getAll() throws RepositorioException {

		try {
			EntityManager em = EntityManagerHelper.getEntityManager();
			// CONSTRUYE UNA QUERY EN SQL SELECT * FROM ENCUESTA
			// AQUI SE HACE CON EL NOMBRE DE LA CLASE, SI EL REPOSITORIO ES GENERICO CON EL
			// SIMPLE NAME LO TIENES
			// HARIAS SELECT T (T ES LA CLASE ENTERA O TODAS LAS COLUMNAS DE LA TABLA ) FROM
			// ENCUESTAS
			final String queryString = " SELECT t from " + getClase().getSimpleName() + " t ";

			// CREAR LA QUERY Y LO TIPAMOS PARA QUE DE MENOS ERRORES
			TypedQuery<T> query = em.createQuery(queryString, getClase());

			// COMO DEVUELVE UN LISTADO , TE VA A DEVOLVER UN LISTADO DE T QUE SERIA UN
			// LISTADO DE ENCUESTAS
			return query.getResultList();

		} catch (RuntimeException e) {
			throw new RepositorioException("Error buscando todas las entidades de " + getClase().getSimpleName(), e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

	@Override
	public List<String> getIds() throws RepositorioException {
		// SERIA SELECT T.ID FROM ECUESTA;
		// SE USA T AL MARGEN DE COMO SE LLAMEN LAS COLUMNAS DE LA TABLA, CASI TODO LO
		// QUE SE PUEDE HACER EN SQL SE PUEDE HACER
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			// CONSTRUIMOS EL STRING
			final String queryString = " SELECT t.id from " + getClase().getSimpleName() + " t ";
			// CONSTRUIMOS LA QUERY
			TypedQuery<String> query = em.createQuery(queryString, String.class);
			// DEVOLVEMOS LA LISTA DE IDS
			return query.getResultList();

		} catch (RuntimeException e) {
			throw new RepositorioException("Error buscando todos los ids de " + getClase().getSimpleName(), e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

}