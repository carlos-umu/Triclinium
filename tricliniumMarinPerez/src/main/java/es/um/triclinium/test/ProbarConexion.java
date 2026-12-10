package es.um.triclinium.test;

import es.um.triclinium.modelo.Plato;
import es.um.triclinium.modelo.Restaurante;
import es.um.triclinium.modelo.TipoCocina;
import es.um.triclinium.repositorio.FactoriaRepositorios;
import es.um.triclinium.repositorio.IRepositorioRestauranteAdHoc;

//clase para comprobar si se conecta mediante jpa con la base de datos y se crean las tablas
public class ProbarConexion {
	public static void main(String[] args) throws Exception {
		IRepositorioRestauranteAdHoc repo = FactoriaRepositorios.getRepositorio(IRepositorioRestauranteAdHoc.class);
		Restaurante r = new Restaurante("Casa Lucas", "Lucas", "Cocina italiana", "968000000", "Calle Mayor 1, Murcia",
				37.98, -1.13, "L-D 12:00-23:00", TipoCocina.ESPANOLA);
		Plato p = new Plato("Spaguetis", "Spaguetis con atun", 12.5, "PASTA");
		r.addPlato(p);

		String id = repo.add(r);
		System.out.println("Guardado con id: " + id);

		Restaurante leido = repo.getById(id);
		System.out.println("Leido: " + leido + " con " + leido.getCarta().size() + " plato(s)");
	}
}
