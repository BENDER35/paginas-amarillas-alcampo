import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Páginas Amarillas de los Alcampo de España — versión Linux (Java, sin dependencias).
 *
 * Busca tiendas Alcampo por texto libre, ciudad, comunidad autónoma o código.
 * Los datos viven en datos/alcampo.csv (editable a mano). Si no se encuentra
 * ese fichero junto al programa, se usa el CSV incrustado en el .jar.
 *
 * Uso:
 *   java -jar paginas-amarillas-alcampo.jar
 *   java -jar paginas-amarillas-alcampo.jar --buscar Sevilla
 *   java -jar paginas-amarillas-alcampo.jar --ciudad Granada --exportar salida.csv
 *   java PaginasAmarillasAlcampo.java --comunidades
 */
public class PaginasAmarillasAlcampo {
    static final String VERSION = "1.0.0";
    static final String TITULO = "Páginas Amarillas de los Alcampo de España";
    static List<String[]> datos = new ArrayList<>();      // filas crudas (cabecera en [0])
    static String[] cabecera;

    record Tienda(Map<String, String> c) {
        String get(String k) { return c.getOrDefault(k, ""); }
        String resumen() {
            StringBuilder b = new StringBuilder();
            b.append("[").append(get("id")).append("] ").append(get("tienda"))
             .append(" — ").append(get("ciudad")).append(" (").append(get("comunidad")).append(")\n");
            b.append("    Dirección: ");
            if (!get("calle").isBlank()) b.append(get("calle"));
            if (!get("numero").isBlank()) b.append(" ").append(get("numero"));
            if (!get("codigo_postal").isBlank()) b.append(", ").append(get("codigo_postal"));
            if (!get("ciudad").isBlank()) b.append(" ").append(get("ciudad"));
            b.append("\n    Teléfono: ").append(get("telefono").isBlank() ? "(no publicado en la fuente; ver web oficial)" : get("telefono"));
            return b.toString();
        }
        String detalle() {
            return resumen()
                + "\n    Tipo: " + get("tipo")
                + "\n    Persona/cargo de referencia: " + get("persona_referencia")
                + "\n    Correo: " + (get("email").isBlank() ? "(no publicado)" : get("email"))
                + "\n    Horario (fuente): " + (get("horario").isBlank() ? "(no publicado)" : get("horario"))
                + "\n    Web: " + get("web")
                + "\n    Coordenadas: " + get("latitud") + ", " + get("longitud")
                + "\n    Fuente: " + get("fuente")
                + "\n    Notas: " + get("notas");
        }
        String textoBuscable() {
            return normalizar(String.join(" ", c.values()));
        }
    }

    public static void main(String[] args) throws Exception {
        String csvExterno = null;
        List<String> argsList = new ArrayList<>(List.of(args));
        for (int i = 0; i < argsList.size(); i++) {
            if (argsList.get(i).equals("--csv") && i + 1 < argsList.size()) csvExterno = argsList.get(++i);
        }
        cargarDatos(csvExterno);
        if (args.length == 0) { interactivo(); return; }

        String texto = null, ciudad = null, comunidad = null, id = null, exportar = null;
        boolean listar = false, comunidades = false;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--ayuda", "-h", "--help" -> { imprimirAyuda(); return; }
                case "--version", "-v" -> { System.out.println(TITULO + " " + VERSION + " (Java)"); return; }
                case "--buscar", "--texto" -> texto = valor(args, ++i, "--buscar");
                case "--ciudad" -> ciudad = valor(args, ++i, "--ciudad");
                case "--comunidad", "--provincia" -> comunidad = valor(args, ++i, "--comunidad");
                case "--id" -> id = valor(args, ++i, "--id");
                case "--exportar" -> exportar = valor(args, ++i, "--exportar");
                case "--listar" -> listar = true;
                case "--comunidades" -> comunidades = true;
                case "--csv" -> i++; // ya procesado arriba
                default -> texto = args[i]; // término suelto = búsqueda libre
            }
        }
        if (comunidades) { imprimirComunidades(); return; }
        if (id != null) {
            final String idBuscado = id;
            tiendas().stream().filter(t -> t.get("id").equalsIgnoreCase(idBuscado))
                .findFirst().ifPresentOrElse(t -> System.out.println(t.detalle()),
                    () -> System.out.println("Sin resultados para el código " + idBuscado));
            return;
        }
        List<Tienda> res = filtrar(texto, ciudad, comunidad, listar);
        if (exportar != null) exportar(res, exportar);
        imprimir(res, texto, ciudad, comunidad);
    }

    static String valor(String[] a, int i, String opcion) {
        if (i >= a.length) { System.err.println("Falta el valor de " + opcion); System.exit(2); }
        return a[i];
    }

    static List<Tienda> tiendas() {
        List<Tienda> out = new ArrayList<>();
        for (int r = 1; r < datos.size(); r++) {
            Map<String, String> m = new LinkedHashMap<>();
            for (int c = 0; c < cabecera.length; c++)
                m.put(cabecera[c], c < datos.get(r).length ? datos.get(r)[c] : "");
            out.add(new Tienda(m));
        }
        return out;
    }

    static List<Tienda> filtrar(String texto, String ciudad, String comunidad, boolean todas) {
        String nt = texto == null ? null : normalizar(texto);
        String nc = ciudad == null ? null : normalizar(ciudad);
        String nco = comunidad == null ? null : normalizar(comunidad);
        return tiendas().stream().filter(t ->
            (todas || texto != null || ciudad != null || comunidad != null)
            && (nt == null || t.textoBuscable().contains(nt))
            && (nc == null || normalizar(t.get("ciudad")).contains(nc))
            && (nco == null || normalizar(t.get("comunidad")).contains(nco))
        ).collect(Collectors.toList());
    }

    static void imprimir(List<Tienda> res, String texto, String ciudad, String comunidad) {
        System.out.println("== " + TITULO + " ==");
        System.out.println("Resultados: " + res.size() + " tienda(s)"
            + (texto != null ? " | texto='" + texto + "'" : "")
            + (ciudad != null ? " | ciudad='" + ciudad + "'" : "")
            + (comunidad != null ? " | comunidad='" + comunidad + "'" : ""));
        for (Tienda t : res) System.out.println(t.resumen());
        if (res.isEmpty()) System.out.println("Prueba con --comprobar o --comunidades para ver la cobertura.");
        System.out.println("Para el detalle completo usa --id <código> (p. ej. --id ACT-001).");
    }

    static void imprimirComunidades() {
        Map<String, Long> conteo = tiendas().stream()
            .collect(Collectors.groupingBy(t -> t.get("comunidad"), TreeMap::new, Collectors.counting()));
        System.out.println("== Cobertura por comunidad autónoma (" + tiendas().size() + " tiendas) ==");
        conteo.forEach((k, v) -> System.out.printf("  %-30s %d%n", k, v));
    }

    static void exportar(List<Tienda> res, String ruta) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(Path.of(ruta), StandardCharsets.UTF_8)) {
            w.write(String.join(",", cabecera)); w.newLine();
            for (Tienda t : res) {
                List<String> campos = new ArrayList<>();
                for (String h : cabecera) campos.add(csvEscapar(t.get(h)));
                w.write(String.join(",", campos)); w.newLine();
            }
        }
        System.out.println("Exportadas " + res.size() + " filas a " + ruta);
    }

    static String csvEscapar(String s) {
        if (s == null) return "";
        return (s.contains(",") || s.contains("\"") || s.contains("\n"))
            ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }

    // ---------- carga de datos ----------
    static void cargarDatos(String csvExterno) throws Exception {
        List<Path> candidatas = new ArrayList<>();
        if (csvExterno != null) candidatas.add(Path.of(csvExterno));
        candidatas.add(Path.of("datos/alcampo.csv"));
        candidatas.add(Path.of("alcampo.csv"));
        try {
            Path dirJar = Path.of(PaginasAmarillasAlcampo.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
            Path base = Files.isDirectory(dirJar) ? dirJar : dirJar.getParent();
            if (base != null) {
                candidatas.add(base.resolve("datos/alcampo.csv"));
                candidatas.add(base.resolve("alcampo.csv"));
                candidatas.add(base.resolve("../datos/alcampo.csv").normalize());
            }
        } catch (Exception ignored) { }
        for (Path p : candidatas) {
            if (Files.exists(p)) {
                datos = leerCsv(Files.readAllLines(p, StandardCharsets.UTF_8));
                cabecera = datos.get(0);
                return;
            }
        }
        // Último recurso: CSV incrustado en el .jar (recurso /alcampo.csv o /datos/alcampo.csv)
        for (String recurso : new String[]{"/alcampo.csv", "/datos/alcampo.csv"}) {
            try (InputStream in = PaginasAmarillasAlcampo.class.getResourceAsStream(recurso)) {
                if (in != null) {
                    String texto = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    datos = leerCsv(texto.lines().toList());
                    cabecera = datos.get(0);
                    return;
                }
            }
        }
        System.err.println("ERROR: no se encontró datos/alcampo.csv. Ejecuta el programa desde la carpeta del proyecto o usa --csv <ruta>.");
        System.exit(1);
    }

    /** Parser CSV simple con comillas y comas escapadas internas (""). */
    static List<String[]> leerCsv(List<String> lineas) {
        List<String[]> out = new ArrayList<>();
        for (String linea : lineas) {
            if (linea.isBlank()) continue;
            List<String> campos = new ArrayList<>();
            StringBuilder actual = new StringBuilder();
            boolean enComillas = false;
            for (int i = 0; i < linea.length(); i++) {
                char ch = linea.charAt(i);
                if (enComillas) {
                    if (ch == '"') {
                        if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') { actual.append('"'); i++; }
                        else enComillas = false;
                    } else actual.append(ch);
                } else if (ch == '"') enComillas = true;
                else if (ch == ',') { campos.add(actual.toString()); actual.setLength(0); }
                else actual.append(ch);
            }
            campos.add(actual.toString());
            out.add(campos.toArray(new String[0]));
        }
        return out;
    }

    static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).trim();
    }

    // ---------- modo interactivo ----------
    static void interactivo() throws Exception {
        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("== " + TITULO + " v" + VERSION + " (Linux/Java) ==");
        System.out.println("Base de datos: " + (datos.size() - 1) + " tiendas.");
        while (true) {
            System.out.println("\n1) Buscar por texto libre   2) Buscar por ciudad");
            System.out.println("3) Buscar por comunidad      4) Listar todo");
            System.out.println("5) Ver detalle por código    6) Comunidades y cobertura");
            System.out.print("Elige una opción (0 = salir): ");
            String op = sc.hasNextLine() ? sc.nextLine().trim() : "0";
            switch (op) {
                case "0" -> { System.out.println("¡Hasta pronto!"); return; }
                case "1" -> { System.out.print("Texto a buscar: "); String t = sc.nextLine();
                              imprimir(filtrar(t, null, null, false), t, null, null); }
                case "2" -> { System.out.print("Ciudad: "); String c = sc.nextLine();
                              imprimir(filtrar(null, c, null, false), null, c, null); }
                case "3" -> { System.out.print("Comunidad autónoma: "); String c = sc.nextLine();
                              imprimir(filtrar(null, null, c, false), null, null, c); }
                case "4" -> imprimir(filtrar(null, null, null, true), null, null, null);
                case "5" -> { System.out.print("Código (ACT-001): "); String id = sc.nextLine().trim();
                              tiendas().stream().filter(t -> t.get("id").equalsIgnoreCase(id))
                                  .findFirst().ifPresentOrElse(t -> System.out.println(t.detalle()),
                                      () -> System.out.println("Código no encontrado.")); }
                case "6" -> imprimirComunidades();
                default -> System.out.println("Opción desconocida.");
            }
        }
    }

    static void imprimirAyuda() {
        System.out.println(TITULO + " — versión Java (Linux) " + VERSION);
        System.out.println("""
            Uso sin argumentos: abre el menú interactivo.
              --buscar <texto>      Busca en todos los campos (tienda, calle, ciudad...)
              --ciudad <texto>      Filtra por ciudad (sin importar acentos)
              --comunidad <texto>   Filtra por comunidad autónoma (--provincia también vale)
              --id <ACT-001>        Ficha completa de una tienda
              --listar              Lista todas las tiendas
              --comunidades         Resumen de cobertura por comunidad
              --exportar <ruta.csv> Guarda el resultado como CSV
              --csv <ruta.csv>      Usa otro fichero de datos
              --version             Muestra la versión
              --ayuda               Esta ayuda
            Los filtros se pueden combinar: --ciudad Granada --exportar salida.csv
            Un término suelto equivale a --buscar:  java -jar app.jar Sevilla""");
    }
}
