package es.um.triclinium.dto;

import es.um.triclinium.modelo.Plato;

/*
 * Cuenta con el id, nombre, descripcion, precio y categoria
 *
 * Se usa para listado de platos excluidos y consulta de la carta
 * */
public class PlatoResumenDTO {
	private final String id;
	private final String nombre;
	private final String descripcion;
	private final Double precio;
	private final String categoria;

	public PlatoResumenDTO(String id, String nombre, String descripcion, Double precio, String categoria) {
		this.id = id;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.precio = precio;
		this.categoria = categoria;
	}

	public PlatoResumenDTO(Plato plato) {
		this(plato.getId(), plato.getNombre(), plato.getDescripcion(), plato.getPrecio(), plato.getCategoria());
	}

	public String getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public Double getPrecio() {
		return precio;
	}

	public String getCategoria() {
		return categoria;
	}

	@Override
	public String toString() {
		return nombre + " [" + categoria + "] " + String.format("%.2f €", precio) + " - " + descripcion + " (id=" + id
				+ ")";
	}
}