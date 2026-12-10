package es.um.triclinium.bean;

import java.io.Serializable;

import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

/*
 * Bean de sesión que simula el inicio de sesión en la aplicación.
 * Guarda el nombre del usuario y su rol mientras dura la sesión.
 */
@SuppressWarnings("serial")
@Named
@SessionScoped
public class SesionBean implements Serializable {

	private static final String INICIO_PROPIETARIO = "/propietario/restaurantes.xhtml?faces-redirect=true";
	private static final String INICIO_CLIENTE = "/cliente/buscar.xhtml?faces-redirect=true";
	private static final String INDEX = "/index.xhtml?faces-redirect=true";

	private String usuario;
	private RolUsuario rolUsuario;

	@Inject
	private FacesContext facesContext;

	// Necesario constructor vacío para CDI
	public SesionBean() {
	}

	// ------------------------------------------------------------------
	// Getters y setters
	// ------------------------------------------------------------------

	public String getUsuario() {
		return usuario;
	}

	public RolUsuario getRolUsuario() {
		return rolUsuario;
	}

	public void setUsuario(String nombre) {
		usuario = nombre;
	}

	public void setRolUsuario(RolUsuario rol) {
		rolUsuario = rol;
	}

	// ------------------------------------------------------------------
	// Acciones
	// ------------------------------------------------------------------

	public String login() {
		if (usuario == null || usuario.trim().isEmpty()) {
			BeanHelper.mensajeError(facesContext, "Debes indicar un nombre de usuario.");
			return null;
		}
		if (rolUsuario == null) {
			BeanHelper.mensajeError(facesContext, "Debes elegir un rol.");
			return null;
		}

		usuario = usuario.trim();

		switch (rolUsuario) {
		case PROPIETARIO:
			return INICIO_PROPIETARIO;
		case CLIENTE:
			return INICIO_CLIENTE;
		default:
			return null;
		}

	}

	public String logout() {
		facesContext.getExternalContext().invalidateSession();
		return INDEX;
	}

	// ------------------------------------------------------------------
	// Consultas para las vistas
	// ------------------------------------------------------------------

	public boolean isLogeado() {
		return usuario != null && rolUsuario != null;
	}

	public boolean isPropietario() {
		return rolUsuario == RolUsuario.PROPIETARIO;
	}

	public boolean isCliente() {
		return rolUsuario == RolUsuario.CLIENTE;
	}

	public RolUsuario[] getRoles() {
		return RolUsuario.values();
	}

	// Si ya hay sesión devuelve la página de inicio de su rol
	public String redirigirSiLogeado() {
		if (!isLogeado()) {
			return null;
		}
		return isPropietario() ? INICIO_PROPIETARIO : INICIO_CLIENTE;
	}

}
