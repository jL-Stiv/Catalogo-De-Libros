package com.aluracursos.DesafioCatalogoDeLibros.principal;

import com.aluracursos.DesafioCatalogoDeLibros.DTO.AutorDTO;
import com.aluracursos.DesafioCatalogoDeLibros.DTO.LibroDTO;
import com.aluracursos.DesafioCatalogoDeLibros.DTO.RespuestaLibrosDTO;
import com.aluracursos.DesafioCatalogoDeLibros.model.Autor;
import com.aluracursos.DesafioCatalogoDeLibros.model.Libro;
import com.aluracursos.DesafioCatalogoDeLibros.service.AutorService;
import com.aluracursos.DesafioCatalogoDeLibros.service.ConsumoAPI;
import com.aluracursos.DesafioCatalogoDeLibros.service.ConvierteDatos;
import com.aluracursos.DesafioCatalogoDeLibros.service.LibroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;



import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;



@Component
public class Principal {

    @Autowired
    private LibroService libroService;

    @Autowired
    private AutorService autorService;

    @Autowired
    private ConsumoAPI consumoAPI;

    @Autowired
    private ConvierteDatos convierteDatos;

    public static final String BASE_URL = "https://gutendex.com/books/";

    public void mostrarMenu() {
        Scanner scanner = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("--- LIRETALURA ---");
            System.out.println("1 - Buscar libro por titulo");
            System.out.println("2 - Listar libros registrados");
            System.out.println("3 - Listar autores registrados");
            System.out.println("4 - Listar autores vivos en un año");
            System.out.println("5 - Listar libros por idima");
            System.out.println("0 - Salir");
            System.out.print("Seleccione una opcion: ");
            opcion = scanner.nextInt();
            scanner.nextLine(); //consumir el salto de linea

            switch (opcion) {
                case 1:
                    System.out.print("Ingrese el titulo del libro: ");
                    String titulo = scanner.nextLine();
                    try {
                        String encodedTitulo = URLEncoder.encode(titulo, StandardCharsets.UTF_8);
                        String json = consumoAPI.obtenerDatos(BASE_URL + "?search=" + encodedTitulo);
                        RespuestaLibrosDTO respuestaLibrosDTO = convierteDatos.obtenerDatos(json, RespuestaLibrosDTO.class);
                        List<LibroDTO> librosDTO = respuestaLibrosDTO.getLibros();
                        if (librosDTO.isEmpty()) {
                            System.out.println("Libro No encontrado en la API");
                        } else {
                            boolean libroRegistrado = false;
                            for (LibroDTO libroDTO : librosDTO) {
                                if (libroDTO.getTitulo().equalsIgnoreCase(titulo)) {
                                    Optional<Libro> libroExistente = libroService.obtenerLibroPorTitulo(titulo);
                                    if (libroExistente.isPresent()) {
                                        System.out.println("Detalle: clave(titulo)=(" + titulo + ") ya existe");
                                        System.out.println("No se puede registrar el Libro mas de una vez");
                                        libroRegistrado = true;
                                        break;
                                    } else {
                                        Libro libro = new Libro();
                                        libro.setTitulo(libroDTO.getTitulo());
                                        libro.setIdioma(libroDTO.getIdiomas().get(0));
                                        libro.setNumeroDescargas(libroDTO.getNumeroDescargas());

                                        //Buscar crear el Autor
                                        AutorDTO primerAutorDTO = libroDTO.getAutores().get(0);
                                        Autor autor = autorService.obtenerAutorPorNombre(primerAutorDTO.getNombre())
                                                .orElseGet(() -> {
                                                    Autor nuevoAutor = new Autor();
                                                    nuevoAutor.setNombre(primerAutorDTO.getNombre());
                                                    nuevoAutor.setAnoNacimiento(primerAutorDTO.getAnoNacimiento());
                                                    nuevoAutor.setAnoFallecimiento(primerAutorDTO.getAnoFallecimiento());
                                                    return autorService.crearAutor(nuevoAutor);
                                                });
                                        //Asociar el Autor al Libro
                                        libro.setAutor(autor);

                                        //Guardar el libro en la Base de Datos
                                        libroService.creaLibro(libro);
                                        System.out.println("Libro Registrado: " + libro.getTitulo());
                                        mostrarDetallesLibro(libroDTO);
                                        libroRegistrado = true;
                                        break;
                                    }
                                }
                            }
                            if (!libroRegistrado) {
                                System.out.println("No se encontro un Libro exactamente con el titulo " + titulo + "en la API");
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Error al obtenr datos de la API: " + e.getMessage());
                    }
                    break;
                case 2:
                    libroService.listarLibros().forEach(libro -> {
                        System.out.println();
                        System.out.println("-------- LIBRO --------");
                        System.out.println("Titulo: " + libro.getTitulo());
                        //System.out.println("Autor: " + (libro.getAutor() != null ? libro.getAutor() : "Desconocido"));

                        // --- LÍNEA CORREGIDA ---
                        // En lugar de imprimir el objeto Autor completo, obtenemos solo su nombre.
                        String nombreAutor = "Desconocido"; // Valor por defecto
                        if (libro.getAutor() != null) {
                            nombreAutor = libro.getAutor().getNombre();
                            // Accedemos directamente al atributo que queremos
                        }
                        System.out.println("Autor: " + nombreAutor );
                        // --- FIN DE LA CORRECCIÓN ---

                        System.out.println("Idioma: " + libro.getIdioma());
                        System.out.println("Numero de descargas: " + libro.getNumeroDescargas());
                        System.out.println();
                    });
                    break;

                case 3:
                    autorService.listarAutores().forEach(autor -> {
                        System.out.println();
                        System.out.println("-------- AUTOR --------");
                        System.out.println("Autor: " + autor.getNombre());
                        System.out.println("Fecha de nacimiento: " + autor.getAnoNacimiento());
                        System.out.println("Fecha de fallecimiento: " + (autor.getAnoFallecimiento() != null ? autor.getAnoFallecimiento() : "Desconocido"));
                        String libros = autor.getLibros().stream()
                                .map(Libro::getTitulo)
                                .collect(Collectors.joining(", "));
                        System.out.println("Libros: [ " + libros + " ]");
                        System.out.println();
                    });
                    break;

                case 4:
                    System.out.print("Ingrese el año vivo de autor(es) que desea buscar: ");
                    int ano = scanner.nextInt();
                    scanner.nextLine(); //Consumir el salto de linea
                    List<Autor> autoresVivos = autorService.listarAutoresVivosEnAno(ano);
                    if (autoresVivos.isEmpty()) {
                        System.out.println("No se encontraron autores vivos en el año " + ano);
                    } else {
                        autoresVivos.forEach(autor -> {
                            System.out.println();
                            System.out.println("-------- AUTOR --------");
                            System.out.println("Autor: " + autor.getNombre());
                            System.out.println("Fecha de nacimiento: " + autor.getAnoNacimiento());
                            System.out.println("Fecha de fallecimiento: " + (autor.getAnoFallecimiento() != null ? autor.getAnoFallecimiento() : "Desconocido"));
                            //System.out.println("Libros: " + autor.getLibros().size());
                            String libros = autor.getLibros().stream()
                                    .map(Libro::getTitulo)
                                    .collect(Collectors.joining(", "));
                            System.out.println("Libros: " + "["+libros+"]");
                            System.out.println();

                        });
                    }
                    break;

                case 5:
                    System.out.println("Ingrese el idioma: ");
                    System.out.println("es - español");
                    System.out.println("en - inglés");
                    System.out.println("fr - francés");
                    System.out.println("pt - portugués");
                    String idioma = scanner.nextLine();
                    if ("es".equalsIgnoreCase(idioma) || "en".equalsIgnoreCase(idioma) || "fr".equalsIgnoreCase(idioma) || "pt".equalsIgnoreCase(idioma)) {
                        libroService.listarLibrosPorIdioma(idioma).forEach(libro -> {
                            System.out.println();
                            System.out.println("-------- LIBRO --------");
                            System.out.println("Titulo: " + libro.getTitulo());
                            //System.out.println("Autor: " + (libro.getAutor() != null ? libro.getAutor() : "Desconocido"));

                            // --- LÍNEA CORREGIDA ---
                            // En lugar de imprimir el objeto Autor completo, obtenemos solo su nombre.
                            String nombreAutor = "Desconocido"; // Valor por defecto
                            if (libro.getAutor() != null) {
                                nombreAutor = libro.getAutor().getNombre();
                                // Accedemos directamente al atributo que queremos
                            }
                            System.out.println("Autor: " + nombreAutor);
                            // --- FIN DE LA CORRECCIÓN ---

                            System.out.println("Idioma: " + libro.getIdioma());
                            System.out.println("Numero de descargas: " + libro.getNumeroDescargas());
                            System.out.println();

                        });
                    } else {
                        System.out.println("Idioma No valido. Intente de nuevo.");
                    }
                    break;
                case 0:
                    System.out.println("Saliendo del Programa.......");
                    break;
                default:
                    System.out.println("Opcion no valida. Intente de nuevo");
            }
        } while (opcion != 0);
        scanner.close();
    }

    //Objeto LibroDTO que contiene los detalles del libro.
    private void mostrarDetallesLibro(LibroDTO libroDTO) {
        System.out.println("-------- LIBRO --------");
        System.out.println("Titulo: " + libroDTO.getTitulo());
        System.out.println("Autor: " + (libroDTO.getAutores().isEmpty() ? "Desconocido" : libroDTO.getAutores().get(0).getNombre()));
        System.out.println("Idioma: " + libroDTO.getIdiomas().get(0));
        System.out.println("Numero de descargas: " + libroDTO.getNumeroDescargas());
    }
}




