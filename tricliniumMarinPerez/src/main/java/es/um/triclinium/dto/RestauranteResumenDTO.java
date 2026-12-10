package es.um.triclinium.dto;

import es.um.triclinium.modelo.TipoCocina;

/*
 * Se usa en los listados de busqueda, no es una entidad JPA no se guarda en BD
 * Devuelve un listado resumen de los restaurantes que cumplan todos los criterios indicados. Para cada
 * restaurante se indicará id, nombre, tipo de cocina, dirección y precio medio.
 * Todos los parámetros son opcionales; si no se indica ninguno, se devuelven
 * todos los restaurantes.
 */
public class RestauranteResumenDTO {

	private final String id;
	private final String nombre;
	private final TipoCocina tipoCocina;
	private final String direccion;
	private final Double precioMedio;

	public RestauranteResumenDTO(String id, String nombre, TipoCocina tipoCocina, String direccion,
			Double precioMedio) {
		this.id = id;
		this.nombre = nombre;
		this.tipoCocina = tipoCocina;
		this.direccion = direccion;
		this.precioMedio = precioMedio;
	}

	public String getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public TipoCocina getTipoCocina() {
		return tipoCocina;
	}

	public String getDireccion() {
		return direccion;
	}

	public Double getPrecioMedio() {
		return precioMedio;
	}

	@Override
	public String toString() {
		String precio = (precioMedio == null) ? "sin precio medio" : String.format("%.2f €", precioMedio);
		return nombre + " [" + tipoCocina + "] - " + direccion + " - " + precio + " (id=" + id + ")";
	}
}
