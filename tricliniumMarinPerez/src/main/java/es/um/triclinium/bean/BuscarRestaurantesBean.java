package es.um.triclinium.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import es.um.triclinium.dto.RestauranteResumenDTO;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.repositorio.RepositorioException;
import es.um.triclinium.servicio.FactoriaServicios;
import es.um.triclinium.servicio.IServicioRestaurantes;

@SuppressWarnings("serial")
@Named
@ViewScoped
public class BuscarRestaurantesBean implements Serializable {

	// Criterios de busqueda ,nombre - direccion - tipo de cocina - precio medio
	private String nombre;
	private String direccion;
	private TipoCocina tipoCocina;
	private Double precioMedioMax;

	// Restaurantes encontrados
	private List<RestauranteResumenDTO> resultados;

	private IServicioRestaurantes servicio;

	@Inject
	private FacesContext facesContext;

	public BuscarRestaurantesBean() {
		servicio = FactoriaServicios.getServicio(IServicioRestaurantes.class);
	}

	// Se ejecuta al entrar en la página: sin criterios devuelve todos
	public void cargar() {
		buscar();
	}

	public void buscar() {
		// Aplicar filtros
		try {
			resultados = new ArrayList<>(servicio.buscarRestaurantesUsandoCriterios(vacioANull(nombre), tipoCocina,
					precioMedioMax, vacioANull(direccion)));
		} catch (RepositorioException e) {
			resultados = new ArrayList<>();
			BeanHelper.mensajeError(facesContext, "No se ha podido realizar la búsqueda. Inténtalo más tarde.");
		} catch (IllegalArgumentException e) {
			resultados = new ArrayList<>();
			BeanHelper.mensajeError(facesContext, e.getMessage());
		}
	}

	// Borra los criterios y muestra todos los resultados
	public void limpiar() {
		nombre = null;
		direccion = null;
		tipoCocina = null;
		precioMedioMax = null;
		buscar();
	}

	// El servicio rechaza textos vacíos, así que los convertimos en null
	private String vacioANull(String texto) {
		if (texto == null || texto.trim().isEmpty()) {
			return null;
		}
		return texto.trim();
	}

	public TipoCocina[] getTiposCocina() {
		return TipoCocina.values();
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public TipoCocina getTipoCocina() {
		return tipoCocina;
	}

	public void setTipoCocina(TipoCocina tipoCocina) {
		this.tipoCocina = tipoCocina;
	}

	public Double getPrecioMedioMax() {
		return precioMedioMax;
	}

	public void setPrecioMedioMax(Double precioMedioMax) {
		this.precioMedioMax = precioMedioMax;
	}

	public List<RestauranteResumenDTO> getResultados() {
		return resultados;
	}
}
