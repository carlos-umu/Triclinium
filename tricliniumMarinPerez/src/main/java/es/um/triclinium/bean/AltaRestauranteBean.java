package es.um.triclinium.bean;

import java.io.Serializable;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import es.um.triclinium.dto.RestauranteAltaDTO;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.repositorio.RepositorioException;
import es.um.triclinium.servicio.FactoriaServicios;
import es.um.triclinium.servicio.IServicioRestaurantes;

@SuppressWarnings("serial")
@Named
@ViewScoped
public class AltaRestauranteBean implements Serializable {
	private String nombre;
	private String descripcion;
	private String telefono;
	private String direccion;
	private Double longitud;
	private Double latitud;
	private TipoCocina tipoCocina;
	private String horario;

	private IServicioRestaurantes servicio;

	@Inject
	private FacesContext facesContext;

	@Inject
	private SesionBean sesionBean;

	public AltaRestauranteBean() {
		servicio = FactoriaServicios.getServicio(IServicioRestaurantes.class);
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

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public Double getLongitud() {
		return longitud;
	}

	public void setLongitud(Double longitud) {
		this.longitud = longitud;
	}

	public Double getLatitud() {
		return latitud;
	}

	public void setLatitud(Double latitud) {
		this.latitud = latitud;
	}

	public TipoCocina getTipoCocina() {
		return tipoCocina;
	}

	public void setTipoCocina(TipoCocina tipoCocina) {
		this.tipoCocina = tipoCocina;
	}

	public String getHorario() {
		return horario;
	}

	public void setHorario(String horario) {
		this.horario = horario;
	}

	public TipoCocina[] getTiposCocina() {
		return TipoCocina.values();
	}

	public String crear() {

		try {
			RestauranteAltaDTO nuevo = new RestauranteAltaDTO(nombre, sesionBean.getUsuario(), descripcion, telefono,
					direccion, latitud, longitud, horario, tipoCocina);

			servicio.darDeAltaUnRestaurante(nuevo);

			// Mensaje de exito que se muestra en Mis restaurantes tras la redirección
			BeanHelper.mensajeInfo(facesContext, "Restaurante «" + nombre + "» creado correctamente.");
			facesContext.getExternalContext().getFlash().setKeepMessages(true);

			return "/propietario/restaurantes.xhtml?faces-redirect=true";

		} catch (IllegalArgumentException e) {
			BeanHelper.mensajeError(facesContext, e.getMessage());
			return null;
		} catch (RepositorioException e) {
			BeanHelper.mensajeError(facesContext, "No se ha podido crear el restaurante. Inténtalo más tarde.");
			return null;
		}
	}

}
