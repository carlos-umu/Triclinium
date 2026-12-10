package es.um.triclinium.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;

import org.hibernate.annotations.GenericGenerator;

import es.um.triclinium.repositorio.EntidadNoEncontradaException;
import es.um.triclinium.repositorio.IIdentificable;

//Con identificable hacemos que la clase ya tenga getId() y setId()
@Entity
@NamedQueries({
		@NamedQuery(name = "Restaurante.platosExcluidos", query = "SELECT new es.um.triclinium.dto.PlatoResumenDTO("
				+ "p.id, p.nombre, p.descripcion, p.precio, p.categoria) " + "FROM Restaurante r JOIN r.carta p "
				+ "WHERE r.id = :id AND p.enCarta = false " + "ORDER BY p.nombre") })
public class Restaurante implements IIdentificable {

	@Id
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid2")
	private String id;

	private String nombre;
	private String propietario;
	private String telefono;
	private String direccion;
	private double longitud;
	private double latitud;

	@Column(length = 1000)
	private String descripcion;

	@Enumerated(EnumType.STRING)
	private TipoCocina tipoCocina;
	private String horario;

	@ElementCollection(fetch = FetchType.EAGER) // carga al recuperar el restaurante y no da error
	@CollectionTable(name = "restaurante_puntos_interes", joinColumns = @JoinColumn(name = "restaurante_id"))
	@OrderColumn(name = "orden") // ordena los puntos de mayora a menor distancia
	private List<PuntoInteres> puntosInteres = new ArrayList<>();

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "restaurante_id")
	private List<Plato> carta = new ArrayList<>();

	public Restaurante() {
	}

	public Restaurante(String nombre, String propietario, String descripcion, String telefono, String direccion,
			double latitud, double longitud, String horario, TipoCocina tipoCocina) {
		this.nombre = nombre;
		this.propietario = propietario;
		this.descripcion = descripcion;
		this.telefono = telefono;
		this.direccion = direccion;
		this.latitud = latitud;
		this.longitud = longitud;
		this.horario = horario;
		this.tipoCocina = tipoCocina;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getPropietario() {
		return propietario;
	}

	public void setPropietario(String propietario) {
		this.propietario = propietario;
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

	public double getLongitud() {
		return longitud;
	}

	public void setLongitud(double longitud) {
		this.longitud = longitud;
	}

	public double getLatitud() {
		return latitud;
	}

	public void setLatitud(double latitud) {
		this.latitud = latitud;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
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

	public List<PuntoInteres> getPuntosInteres() {
		return Collections.unmodifiableList(puntosInteres);
	}

	public void setPuntosInteres(List<PuntoInteres> puntosInteres) {
		this.puntosInteres = puntosInteres;
	}

	public List<Plato> getCarta() {
		return Collections.unmodifiableList(carta);
	}

	// Métodos auxiliares de apoyo
	public void addPlato(Plato platoNuevo) {
		this.carta.add(platoNuevo);
	}

	public void modificarPlato(String idPlato, String nombre, String descripcion, Double precio, String categoria)
			throws EntidadNoEncontradaException {
		Plato plato = carta.stream().filter(p -> p.getId().equals(idPlato)).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException("No existe el plato con id: " + idPlato));

		// El servicio ya validó los datos
		if (nombre != null)
			plato.setNombre(nombre);
		if (descripcion != null)
			plato.setDescripcion(descripcion);
		if (precio != null)
			plato.setPrecio(precio);
		if (categoria != null)
			plato.setCategoria(categoria);
	}

	public void modificarPlatoEnCarta(String idPlato, boolean enCarta) throws EntidadNoEncontradaException {
		Plato plato = carta.stream().filter(p -> p.getId().equals(idPlato)).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException("No existe el plato con id: " + idPlato));

		plato.setEnCarta(enCarta);
	}
}
