package es.um.triclinium.bean;

import java.io.Serializable;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import es.um.triclinium.dto.PlatoResumenDTO;
import es.um.triclinium.dto.RestauranteResumenDTO;
import es.um.triclinium.repositorio.EntidadNoEncontradaException;
import es.um.triclinium.repositorio.RepositorioException;
import es.um.triclinium.servicio.FactoriaServicios;
import es.um.triclinium.servicio.IServicioRestaurantes;

/*
 * Recibe por la URL el id del restaurante, comprueba que es del usuario conectado y si lo es permite añadir un plato a su carta
 * */
@SuppressWarnings("serial")
@Named
@ViewScoped
public class AltaPlatoBean implements Serializable {
	private String idRestaurante; // llega por la url
	private String nombreRestaurante; // Solo para mostrarlo en el titulo
	private boolean permitido; // solo true si el restaurante es del ussario conectado

	// Datos del formulario
	private String nombre;
	private String descripcion;
	private Double precio;
	private String categoria;

	private IServicioRestaurantes servicio;

	@Inject
	FacesContext facesContext;

	@Inject
	SesionBean sesionBean;

	public AltaPlatoBean() {
		servicio = FactoriaServicios.getServicio(IServicioRestaurantes.class);
	}

	/*
	 * Metodo que se ejecuta al entrar a la pagina
	 */

	public void cargarRestaurante() {
		permitido = false;
		try {
			// Primero comprobamos que el restaurante sea del usuario conectado y sino break
			for (RestauranteResumenDTO r : servicio.verRestaurantesCreados(sesionBean.getUsuario())) {
				if (r.getId().equals(idRestaurante)) {
					nombreRestaurante = r.getNombre();
					permitido = true;
					break;
				}
			}
			if (!permitido) {
				BeanHelper.mensajeError(facesContext, "No se ha encontrado ese restaurante entre los tuyos.");
			}
			// En caso de que sea del usuario conectado continuamos
		} catch (RepositorioException e) {
			BeanHelper.mensajeError(facesContext, "No se ha podido recuperar el restaurante. Inténtalo más tarde.");
		} catch (IllegalArgumentException e) {
			// Rechazar si sesión nula o no iniciada
			BeanHelper.mensajeError(facesContext, "Debes iniciar sesión como propietario para añadir platos.");
		}
	}

	/*
	 * Acción del botón de añadir plato, devuelve donde navegar o null para quedarse
	 * en la pagina
	 */
	public String crear() {
		if (!permitido) {
			return null;
		}
		try {
			// El id a null porque se lo asigna la base de datos
			servicio.darDeAltaUnPlato(idRestaurante, new PlatoResumenDTO(null, nombre, descripcion, precio, categoria));

			BeanHelper.mensajeInfo(facesContext, "Plato «" + nombre + "» añadido a " + nombreRestaurante + ".");
			facesContext.getExternalContext().getFlash().setKeepMessages(true);

			return "/propietario/restaurantes.xhtml?faces-redirect=true";

		} catch (IllegalArgumentException e) {
			BeanHelper.mensajeError(facesContext, e.getMessage());
		} catch (EntidadNoEncontradaException e) {
			BeanHelper.mensajeError(facesContext, "El restaurante ya no existe.");
		} catch (RepositorioException e) {
			BeanHelper.mensajeError(facesContext, "No se ha podido añadir el plato. Inténtalo más tarde.");
		}
		return null;

	}

	// ---------------- Getters y setters ----------------

	public String getIdRestaurante() {
		return idRestaurante;
	}

	public void setIdRestaurante(String idRestaurante) {
		this.idRestaurante = idRestaurante;
	}

	public String getNombreRestaurante() {
		return nombreRestaurante;
	}

	public boolean isPermitido() {
		return permitido;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Double getPrecio() {
		return precio;
	}

	public void setPrecio(Double precio) {
		this.precio = precio;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

}
