package es.um.triclinium.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import es.um.triclinium.modelo.PuntoInteres;
import es.um.triclinium.modelo.Restaurante;
import es.um.triclinium.modelo.TipoCocina;

/*
 * Necesario para la operación recuperar restaurante del servicio
 * que pide que devolvamos todos los datos del restaurante, pero no la carta.
 * */
public class RestauranteDetalleDTO {

	private final String id;
	private final String nombre;
	private final String propietario;
	private final String telefono;
	private final String direccion;
	private final double longitud;
	private final double latitud;
	private final String descripcion;
	private final TipoCocina tipoCocina;
	private final String horario;
	private final List<PuntoInteres> puntosInteres;

	public RestauranteDetalleDTO(Restaurante r) {
		this.id = r.getId();
		this.nombre = r.getNombre();
		this.propietario = r.getPropietario();
		this.telefono = r.getTelefono();
		this.direccion = r.getDireccion();
		this.longitud = r.getLongitud();
		this.latitud = r.getLatitud();
		this.descripcion = r.getDescripcion();
		this.tipoCocina = r.getTipoCocina();
		this.horario = r.getHorario();
		this.puntosInteres = new ArrayList<>(r.getPuntosInteres());
	}

	public String getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getPropietario() {
		return propietario;
	}

	public String getTelefono() {
		return telefono;
	}

	public String getDireccion() {
		return direccion;
	}

	public double getLongitud() {
		return longitud;
	}

	public double getLatitud() {
		return latitud;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public TipoCocina getTipoCocina() {
		return tipoCocina;
	}

	public String getHorario() {
		return horario;
	}

	public List<PuntoInteres> getPuntosInteres() {
		return Collections.unmodifiableList(puntosInteres);
	}

	@Override
	public String toString() {
		StringBuilder texto = new StringBuilder();
		texto.append(nombre).append(" (").append(tipoCocina).append(")\n");
		texto.append("  Propietario: ").append(propietario).append("\n");
		texto.append("  Descripción: ").append(descripcion).append("\n");
		texto.append("  Dirección: ").append(direccion).append("\n");
		texto.append("  Teléfono: ").append(telefono).append("\n");
		texto.append("  Horario: ").append(horario).append("\n");
		texto.append("  Coordenadas: ").append(latitud).append(", ").append(longitud).append("\n");
		texto.append("  Id: ").append(id).append("\n");

		texto.append("  Puntos de interés: ");
		if (puntosInteres.isEmpty()) {
			texto.append("ninguno");
		} else {
			for (PuntoInteres p : puntosInteres) {
				texto.append("\n    - ").append(p.getNombre()).append(" (").append(p.getDistancia()).append(" km)");
			}
		}
		return texto.toString();
	}

}
