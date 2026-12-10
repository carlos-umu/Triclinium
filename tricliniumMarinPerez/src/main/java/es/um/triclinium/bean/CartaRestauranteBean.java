package es.um.triclinium.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import es.um.triclinium.dto.PlatoResumenDTO;
import es.um.triclinium.dto.RestauranteDetalleDTO;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.repositorio.EntidadNoEncontradaException;
import es.um.triclinium.repositorio.RepositorioException;
import es.um.triclinium.servicio.FactoriaServicios;
import es.um.triclinium.servicio.IServicioRestaurantes;

@SuppressWarnings("serial")
@Named
@ViewScoped
/*
 * Recibe el id del restuarante por la url y carga sus nombre y sus platos,
 * similar a como hizimos con altaplatobean
 * 
 */
public class CartaRestauranteBean implements Serializable {

	// Id que llega por la URL
	private String idRestaurante;

	// Comprobación de que restaurante existe
	private boolean encontrado;

	// Campos para los titulos y subtitulos de la página
	private String nombreRestaurante;
	private String direccionRestaurante;
	private TipoCocina tipoCocina;

	// Campos para el filtrado de los platos -nombre o descripcion - categoria -
	// precio maximo
	private String texto;
	private String categoria;
	private Double precioMax;

	// Lista de platos que cumplen con los filtros
	private List<PlatoResumenDTO> platos;

	// Lista de categorías para el desplegable
	private List<String> categorias;

	private IServicioRestaurantes servicio;

	@Inject
	private FacesContext facesContext;

	public CartaRestauranteBean() {
		servicio = FactoriaServicios.getServicio(IServicioRestaurantes.class);
		platos = new ArrayList<>();
		categorias = new ArrayList<>();
	}

	// Se ejecuta al entrar en la página
	public void cargar() {
		try {
			RestauranteDetalleDTO restaurante = servicio.recuperarRestaurante(idRestaurante);
			nombreRestaurante = restaurante.getNombre();
			direccionRestaurante = restaurante.getDireccion();
			tipoCocina = restaurante.getTipoCocina();
			encontrado = true;

			// Sacamos la carta completa para tener las categorias
			Set<String> distintas = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
			for (PlatoResumenDTO p : servicio.consultarPlatosIncluidosEnLaCarta(idRestaurante, null, null, null)) {
				distintas.add(p.getCategoria());
			}
			// Esas categorias las almacenamos en el array
			categorias = new ArrayList<>(distintas);

			buscar();
		} catch (EntidadNoEncontradaException | IllegalArgumentException e) {
			encontrado = false;
			BeanHelper.mensajeError(facesContext, "No se ha encontrado ese restaurante.");
		} catch (RepositorioException e) {
			encontrado = false;
			BeanHelper.mensajeError(facesContext, "No se ha podido recuperar la carta. Inténtalo más tarde.");
		}
	}

	// Aplica los filtros sobre la carta del restaurante
	public void buscar() {
		try {
			platos = new ArrayList<>(servicio.consultarPlatosIncluidosEnLaCarta(idRestaurante, precioMax,
					vacioANull(categoria), vacioANull(texto)));
		} catch (EntidadNoEncontradaException | IllegalArgumentException e) {
			platos = new ArrayList<>();
			BeanHelper.mensajeError(facesContext, "No se ha podido filtrar la carta.");
		} catch (RepositorioException e) {
			platos = new ArrayList<>();
			BeanHelper.mensajeError(facesContext, "No se ha podido recuperar la carta. Inténtalo más tarde.");
		}
	}

	// Borra los filtros y vuelve a mostrar la carta completa
	public void limpiar() {
		texto = null;
		categoria = null;
		precioMax = null;
		buscar();
	}

	// El servicio rechaza textos vacíos, así que los convertimos en null
	private String vacioANull(String valor) {
		if (valor == null || valor.trim().isEmpty()) {
			return null;
		}
		return valor.trim();
	}

	public String getIdRestaurante() {
		return idRestaurante;
	}

	public void setIdRestaurante(String idRestaurante) {
		this.idRestaurante = idRestaurante;
	}

	public boolean isEncontrado() {
		return encontrado;
	}

	public String getNombreRestaurante() {
		return nombreRestaurante;
	}

	public String getDireccionRestaurante() {
		return direccionRestaurante;
	}

	public TipoCocina getTipoCocina() {
		return tipoCocina;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public Double getPrecioMax() {
		return precioMax;
	}

	public void setPrecioMax(Double precioMax) {
		this.precioMax = precioMax;
	}

	public List<PlatoResumenDTO> getPlatos() {
		return platos;
	}

	public List<String> getCategorias() {
		return categorias;
	}
}
