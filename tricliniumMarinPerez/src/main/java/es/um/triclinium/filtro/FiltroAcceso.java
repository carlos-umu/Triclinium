package es.um.triclinium.filtro;

import java.io.IOException;

import javax.enterprise.inject.spi.CDI;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import es.um.triclinium.bean.SesionBean;

/*
 * Filtro que se ejecuta antes de cada página de /propietario y /cliente
 * */
public class FiltroAcceso implements Filter {
	// Rutas
	private static final String LOGIN = "/index.xhtml";
	private static final String INICIO_PROPIETARIO = "/propietario/restaurantes.xhtml";
	private static final String INICIO_CLIENTE = "/cliente/buscar.xhtml";

	@Override
	public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) resp;

		// Pedimos al bean la sesión
		SesionBean sesion = CDI.current().select(SesionBean.class).get();

		// Solicitamos la ruta actual
		String ruta = request.getServletPath();

		// Con destino null el usuario puede navegar
		String destino = null;

		if (ruta.startsWith("/propietario/") && !(sesion.isLogeado() && sesion.isPropietario())) {
			// Si cliente -> INICIO_CLIENTE
			// Si no registrado -> LOGIN
			destino = (sesion.isLogeado() && sesion.isCliente()) ? INICIO_CLIENTE : LOGIN;

		} else if (ruta.startsWith("/cliente/") && !(sesion.isLogeado() && sesion.isCliente())) {
			// Si propietario -> INICIO_PROPIETARIO
			// Si no registrado -> LOGIN
			destino = (sesion.isLogeado() && sesion.isPropietario()) ? INICIO_PROPIETARIO : LOGIN;
		}

		if (destino != null) {
			// Si tiene un destino fijo, lo redirige y corta
			response.sendRedirect(request.getContextPath() + destino);
			return;
		}

		// Si destino null permite pasar y realizar la petición
		chain.doFilter(req, resp);
	}

}
