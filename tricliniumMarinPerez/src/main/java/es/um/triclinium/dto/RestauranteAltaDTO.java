package es.um.triclinium.dto;

import es.um.triclinium.modelo.TipoCocina;

/* Mandar todos los atributos de un restaurante en vez de uno por uno*/
public class RestauranteAltaDTO {
	private final String nombre;
	private final String propietario;
	private final String descripcion;
	private final String telefono;
	private final String direccionPostal;
	private final Double latitud;
	private final Double longitud;
	private final String horario;
	private final TipoCocina tipoCocina;

	public String getNombre() {
		return nombre;
	}

	public String getPropietario() {
		return propietario;
	}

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

	public TipoCocina getTipoCocina() {
		return tipoCocina;
	}

	public RestauranteAltaDTO(String nombre, String propietario, String descripcion, String telefono,
			String direccionPostal, Double latitud, Double longitud, String horario, TipoCocina tipoCocina) {
		this.nombre = nombre;
		this.propietario = propietario;
		this.descripcion = descripcion;
		this.telefono = telefono;
		this.direccionPostal = direccionPostal;
		this.latitud = latitud;
		this.longitud = longitud;
		this.horario = horario;
		this.tipoCocina = tipoCocina;
	}
}
