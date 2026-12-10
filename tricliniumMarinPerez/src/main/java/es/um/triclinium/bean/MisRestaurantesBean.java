package es.um.triclinium.bean;

import java.io.Serializable;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import java.util.ArrayList;
import java.util.List;

import es.um.triclinium.dto.RestauranteResumenDTO;
import es.um.triclinium.repositorio.RepositorioException;
import es.um.triclinium.servicio.FactoriaServicios;
import es.um.triclinium.servicio.IServicioRestaurantes;

@SuppressWarnings("serial")
@Named
@ViewScoped
public class MisRestaurantesBean implements Serializable{
	private IServicioRestaurantes servicio;
	private List<RestauranteResumenDTO> restaurantes;
	
	@Inject
	private FacesContext facesContext;
	@Inject
	private SesionBean sesionBean;
	
	public MisRestaurantesBean() {
		servicio = FactoriaServicios.getServicio(IServicioRestaurantes.class);
	}
	
	public void cargarRestaurantes() {
		try {
			restaurantes = new ArrayList<>(servicio.verRestaurantesCreados(sesionBean.getUsuario()));
		} catch (RepositorioException e) {
			restaurantes = new ArrayList<>();
			BeanHelper.mensajeError(facesContext, "No se han podido recuperar tus restaurantes. Inténtalo más tarde.");
		} catch (IllegalArgumentException e) {
			restaurantes = new ArrayList<>();
			BeanHelper.mensajeError(facesContext, "Debes iniciar sesión como propietario para ver tus restaurantes.");
		}
	}
	
	// Necesario para poder recuperar los restaurantes
	public List<RestauranteResumenDTO> getRestaurantes() {
		return restaurantes;
	}
}
