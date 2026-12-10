package es.um.triclinium.modelo;

import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

//Clase que vive dentro del restaurante y no tiene id
@Embeddable
public class PuntoInteres {

	private String nombre;
	@Column(length = 1000)
	private String texto;
	private double distancia; // en km al restaurante
	private String urlWikipedia;

	public PuntoInteres() {
	}

	public PuntoInteres(String nombre, String texto, double distancia, String urlWikipedia) {
		this.nombre = nombre;
		this.texto = texto;
		this.distancia = distancia;
		this.urlWikipedia = urlWikipedia;
	}

	@Override
	public String toString() {
		return "PuntoInteres [nombre=" + nombre + ", texto=" + texto + ", distancia=" + distancia + ", url_wikipedia="
				+ urlWikipedia + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(distancia, nombre, texto, urlWikipedia);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		PuntoInteres other = (PuntoInteres) obj;
		return Double.doubleToLongBits(distancia) == Double.doubleToLongBits(other.distancia)
				&& Objects.equals(nombre, other.nombre) && Objects.equals(texto, other.texto)
				&& Objects.equals(urlWikipedia, other.urlWikipedia);
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}

	public double getDistancia() {
		return distancia;
	}

	public void setDistancia(double distancia) {
		this.distancia = distancia;
	}

	public String getUrlWikipedia() {
		return urlWikipedia;
	}

	public void setUrlWikipedia(String urlWikipedia) {
		this.urlWikipedia = urlWikipedia;
	}

}
