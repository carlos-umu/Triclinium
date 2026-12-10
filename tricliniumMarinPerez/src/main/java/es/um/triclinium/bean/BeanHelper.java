package es.um.triclinium.bean;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

/*
 * Clase con métodos auxiliares para todos los Beans*/
public class BeanHelper {

	public static void mensajeError(FacesContext facesContext, String texto) {
		facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, null));
	}
	
	public static void mensajeInfo(FacesContext facesContext, String texto) {
		facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, texto, null));
	}
	
	private BeanHelper() {}
}
