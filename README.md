# TricliniUM · Restaurant management web app

![Java](https://img.shields.io/badge/Java-11-orange?logo=openjdk)
![JSF](https://img.shields.io/badge/JSF%202.3-PrimeFaces%2015-1f6feb)
![JPA](https://img.shields.io/badge/JPA-Hibernate%205.6-59666C?logo=hibernate)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Jetty](https://img.shields.io/badge/Jetty-10-FC390E)

TricliniUM is a Java web application for managing and browsing restaurants. It was built by a team of two for the *Distributed Applications* course at the University of Murcia (2026/2027). **Owners** manage their restaurants and menus. **Customers** search for restaurants and filter their menus. The app uses a layered architecture: JSF views, CDI beans, a service layer and JPA repositories on MySQL. It also integrates the **GeoNames** web service to attach nearby points of interest to each restaurant.

> 🇪🇸 TricliniUM es una aplicación web Java para gestionar y consultar restaurantes, desarrollada en pareja para la asignatura Aplicaciones Distribuidas (Universidad de Murcia): JSF + PrimeFaces, JPA/Hibernate sobre MySQL y servicio externo GeoNames.

![Search restaurants](docs/screenshots/01-buscar-restaurantes.jpg)

## Features

**Owners**
- See their restaurants, with the average price calculated from the menu.
- Create restaurants with validated data: cuisine type, phone, address and coordinates.
- Add dishes to the menu of their own restaurants only.

**Customers**
- Search restaurants by name, address, cuisine type and maximum average price.
- Browse a restaurant's menu and filter it by text (name or description), category and maximum price.

**Access control**
- Role-based areas (`/propietario/` and `/cliente/`) protected by a servlet filter. A role cannot reach the other role's pages, even by typing the URL.
- Login is simulated (name and role, no password), as the assignment required.

## Screenshots

| Restaurant menu | My restaurants (owner) |
|---|---|
| ![Menu](docs/screenshots/02-carta-restaurante.jpg) | ![My restaurants](docs/evidencias/03-mis-restaurantes.png) |
| **New dish** | **Filtered search** |
| ![New dish](docs/evidencias/06-nuevo-plato.png) | ![Filtered search](docs/evidencias/09-buscar-filtrado.png) |

More screenshots are in the [user manual](docs/MANUAL_USUARIO.md).

## Architecture

```text
View (.xhtml, JSF + PrimeFaces)
   → Bean (@Named, @ViewScoped)          bean/
      → Service (IServicioRestaurantes)  servicio/   ← GeoNames client (geonames/)
         → Repository (JPA)              repositorio/
            → MySQL
```

- **Dependency inversion**: beans get the service, and the service gets the repository, through `FactoriaServicios` and `FactoriaRepositorios`. They read the concrete class from a `.properties` file, so no bean creates the service with `new`.
- **DTOs** between the web layer and the service, so JPA entities never reach the views.
- **Two-level validation**: the service always validates and throws exceptions. The views repeat the simple checks to show errors immediately.
- **External service**: `ClienteGeonames` parses the GeoNames XML API (DOM) to get the Wikipedia points of interest closest to a restaurant. It sits behind the `IProveedorPuntosInteres` interface.
- **Views**: data is loaded with `f:viewAction` instead of `@PostConstruct`, so loading errors show up on screen.

## Getting started

**Requirements:** JDK 11+, Maven and MySQL 8.

1. Create the schema by running [`docs/sqlScripCreateSchema.sql`](docs/sqlScripCreateSchema.sql) in MySQL.
2. Set your MySQL user and password in `tricliniumMarinPerez/src/main/resources/META-INF/persistence.xml` (default for local development: `root` / `admin`).
3. Optional: run `es.um.triclinium.test.PruebasGlobales` to load sample data. It needs an internet connection for GeoNames.
4. Start the app:

```bash
cd tricliniumMarinPerez
mvn jetty:run
```

Then open <http://localhost:8080>.

## Team

- **Carlos Pérez Pérez** · [@carlos-umu](https://github.com/carlos-umu)
- **Andrés Marín Pérez** · [@AM4RIN](https://github.com/AM4RIN)

The visual theme is based on [Dopetrope by HTML5 UP](https://html5up.net) (CC BY 3.0).
