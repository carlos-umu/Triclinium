package es.um.triclinium.dto;

/* Para modificar un restaurante en vez de mandar uno a uno todos los atributos, los mandamos en un dto */
public class RestauranteModificacionDTO {
	private final String descripcion;
	private final String telefono;
	private final String direccionPostal;
	private final Double latitud;
	private final Double longitud;
	private final String horario;

	public String getDescripcion() {
		return descripcion;
	}

	public String getTelefono() {
		return telefono;
	}

	public String getDireccionPostal() {
		return direccionPostal;
	}

	public Double getLatitud() {
		return latitud;
	}

	public Double getLongitud() {
		return longitud;
	}

	public String getHorario() {
		return horario;
	}

	public RestauranteModificacionDTO(String descripcion, String telefono, String direccionPostal, Double latitud,
			Double longitud, String horario) {
		this.descripcion = descripcion;
		this.telefono = telefono;
		this.direccionPostal = direccionPostal;
		this.latitud = latitud;
		this.longitud = longitud;
		this.horario = horario;
	}
}
