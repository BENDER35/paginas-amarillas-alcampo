using System.Globalization;
using System.Reflection;
using System.Text;

// Páginas Amarillas de los Alcampo de España — versión Windows (.NET, sin dependencias externas).
// Busca tiendas por texto libre, ciudad, comunidad autónoma o código (ACT-001).
// Datos en datos/alcampo.csv; también se incluye una copia incrustada en el ejecutable.

const string Version = "1.0.0";
const string Titulo = "Páginas Amarillas de los Alcampo de España";

string? csvExterno = null;
for (int i = 0; i < args.Length; i++)
    if (args[i] == "--csv" && i + 1 < args.Length) csvExterno = args[++i];

var (cabecera, filas) = CargarDatos(csvExterno);
var tiendas = FilasATiendas(cabecera, filas);

if (args.Length == 0) { Interactivo(); return 0; }

string? texto = null, ciudad = null, comunidad = null, id = null, exportar = null;
bool listar = false, comunidades = false;
string Valor(int i, string op)
{
    if (i >= args.Length) { Console.Error.WriteLine($"Falta el valor de {op}"); Environment.Exit(2); }
    return args[i];
}

for (int i = 0; i < args.Length; i++)
{
    switch (args[i])
    {
        case "--ayuda": case "-h": case "--help": Ayuda(); return 0;
        case "--version": case "-v": Console.WriteLine($"{Titulo} {Version} (.NET)"); return 0;
        case "--buscar": case "--texto": texto = Valor(++i, "--buscar"); break;
        case "--ciudad": ciudad = Valor(++i, "--ciudad"); break;
        case "--comunidad": case "--provincia": comunidad = Valor(++i, "--comunidad"); break;
        case "--id": id = Valor(++i, "--id"); break;
        case "--exportar": exportar = Valor(++i, "--exportar"); break;
        case "--listar": listar = true; break;
        case "--comunidades": comunidades = true; break;
        case "--csv": i++; break;
        default: texto = args[i]; break; // término suelto = búsqueda libre
    }
}

if (comunidades) { ImprimirComunidades(); return 0; }
if (id is not null)
{
    var t = tiendas.FirstOrDefault(x => Eq(x, "id", id));
    Console.WriteLine(t is null ? $"Sin resultados para el código {id}" : Detalle(t));
    return 0;
}

var res = Filtrar(texto, ciudad, comunidad, listar);
if (exportar is not null) Exportar(res, exportar, cabecera);
Imprimir(res, texto, ciudad, comunidad);
return 0;

// ---------------- funciones locales ----------------
void Interactivo()
{
    Console.WriteLine($"== {Titulo} v{Version} (Windows/.NET) ==");
    Console.WriteLine($"Base de datos: {tiendas.Count} tiendas.");
    while (true)
    {
        Console.WriteLine("\n1) Buscar por texto libre   2) Buscar por ciudad");
        Console.WriteLine("3) Buscar por comunidad      4) Listar todo");
        Console.WriteLine("5) Ver detalle por código    6) Comunidades y cobertura");
        Console.Write("Elige una opción (0 = salir): ");
        var op = Console.ReadLine()?.Trim() ?? "0";
        switch (op)
        {
            case "0": Console.WriteLine("¡Hasta pronto!"); return;
            case "1": Console.Write("Texto a buscar: "); var t = Console.ReadLine() ?? "";
                    Imprimir(Filtrar(t, null, null, false), t, null, null); break;
            case "2": Console.Write("Ciudad: "); var c = Console.ReadLine() ?? "";
                    Imprimir(Filtrar(null, c, null, false), null, c, null); break;
            case "3": Console.Write("Comunidad autónoma: "); var co = Console.ReadLine() ?? "";
                    Imprimir(Filtrar(null, null, co, false), null, null, co); break;
            case "4": Imprimir(Filtrar(null, null, null, true), null, null, null); break;
            case "5": Console.Write("Código (ACT-001): "); var codigo = Console.ReadLine()?.Trim() ?? "";
                    var det = tiendas.FirstOrDefault(x => Eq(x, "id", codigo));
                    Console.WriteLine(det is null ? "Código no encontrado." : Detalle(det)); break;
            case "6": ImprimirComunidades(); break;
            default: Console.WriteLine("Opción desconocida."); break;
        }
    }
}

(string[] cabecera, List<string[]> filas) CargarDatos(string? externo)
{
    var candidatas = new List<string>();
    if (externo is not null) candidatas.Add(externo);
    candidatas.Add(Path.Combine("datos", "alcampo.csv"));
    candidatas.Add("alcampo.csv");
    var dirExe = AppContext.BaseDirectory; // válido también en single-file (Assembly.Location estaría vacío)
    candidatas.Add(Path.Combine(dirExe, "datos", "alcampo.csv"));
    candidatas.Add(Path.Combine(dirExe, "alcampo.csv"));
    candidatas.Add(Path.GetFullPath(Path.Combine(dirExe, "..", "datos", "alcampo.csv")));
    candidatas.Add(Path.GetFullPath(Path.Combine(AppContext.BaseDirectory, "..", "..", "..", "datos", "alcampo.csv")));

    foreach (var p in candidatas.Distinct())
        if (File.Exists(p)) return LeerCsv(File.ReadAllLines(p, Encoding.UTF8));

    // Copia incrustada en el ejecutable (recurso alcampo.csv)
    var asm = Assembly.GetExecutingAssembly();
    var nombreRecurso = asm.GetManifestResourceNames()
        .FirstOrDefault(n => n.EndsWith("alcampo.csv", StringComparison.OrdinalIgnoreCase)) ?? "alcampo.csv";
    using var stream = asm.GetManifestResourceStream(nombreRecurso);
    if (stream is not null)
    {
        using var reader = new StreamReader(stream, Encoding.UTF8);
        var lineas = new List<string>();
        string? l; while ((l = reader.ReadLine()) is not null) lineas.Add(l);
        return LeerCsv(lineas.ToArray());
    }
    Console.Error.WriteLine("ERROR: no se encontró datos/alcampo.csv. Ejecuta el programa desde la carpeta del proyecto o usa --csv <ruta>.");
    Environment.Exit(1);
    return (Array.Empty<string>(), new List<string[]>());
}

List<Dictionary<string, string>> FilasATiendas(string[] cab, List<string[]> filas)
{
    var lista = new List<Dictionary<string, string>>();
    foreach (var f in filas)
    {
        var d = new Dictionary<string, string>();
        for (int c = 0; c < cab.Length; c++) d[cab[c]] = c < f.Length ? f[c] : "";
        lista.Add(d);
    }
    return lista;
}

List<Dictionary<string, string>> Filtrar(string? texto, string? ciudad, string? comunidad, bool todas)
{
    var nt = texto is null ? null : Normalizar(texto);
    var nc = ciudad is null ? null : Normalizar(ciudad);
    var nco = comunidad is null ? null : Normalizar(comunidad);
    return tiendas.Where(t =>
        (todas || texto is not null || ciudad is not null || comunidad is not null)
        && (nt is null || Normalizar(string.Join(" ", t.Values)).Contains(nt))
        && (nc is null || Normalizar(Get(t, "ciudad")).Contains(nc))
        && (nco is null || Normalizar(Get(t, "comunidad")).Contains(nco))
    ).ToList();
}

void Imprimir(List<Dictionary<string, string>> res, string? texto, string? ciudad, string? comunidad)
{
    Console.WriteLine($"== {Titulo} ==");
    Console.WriteLine($"Resultados: {res.Count} tienda(s)"
        + (texto is null ? "" : $" | texto='{texto}'")
        + (ciudad is null ? "" : $" | ciudad='{ciudad}'")
        + (comunidad is null ? "" : $" | comunidad='{comunidad}'"));
    foreach (var t in res) Console.WriteLine(Resumen(t));
    if (res.Count == 0) Console.WriteLine("Prueba con --comunidades para ver la cobertura.");
    Console.WriteLine("Para el detalle completo usa --id <código> (p. ej. --id ACT-001).");
}

void ImprimirComunidades()
{
    Console.WriteLine($"== Cobertura por comunidad autónoma ({tiendas.Count} tiendas) ==");
    foreach (var g in tiendas.GroupBy(t => Get(t, "comunidad")).OrderBy(g => g.Key, StringComparer.OrdinalIgnoreCase))
        Console.WriteLine($"  {g.Key,-30} {g.Count()}");
}

void Exportar(List<Dictionary<string, string>> res, string ruta, string[] cab)
{
    using var w = new StreamWriter(ruta, false, Encoding.UTF8);
    w.WriteLine(string.Join(",", cab));
    foreach (var t in res)
        w.WriteLine(string.Join(",", cab.Select(h => Escapar(Get(t, h)))));
    Console.WriteLine($"Exportadas {res.Count} filas a {ruta}");
}

string Resumen(Dictionary<string, string> t)
{
    var dir = string.Join(" ", new[] { Get(t,"calle"), Get(t,"numero") }.Where(s => !string.IsNullOrWhiteSpace(s)))
        + (string.IsNullOrWhiteSpace(Get(t,"codigo_postal")) && string.IsNullOrWhiteSpace(Get(t,"ciudad")) ? ""
           : $", {Get(t,"codigo_postal")} {Get(t,"ciudad")}".TrimEnd());
    var tel = Get(t, "telefono");
    return $"[{Get(t,"id")}] {Get(t,"tienda")} — {Get(t,"ciudad")} ({Get(t,"comunidad")})\n" +
           $"    Dirección: {dir}\n" +
           $"    Teléfono: {(string.IsNullOrWhiteSpace(tel) ? "(no publicado en la fuente; ver web oficial)" : tel)}";
}

string Detalle(Dictionary<string, string> t) =>
    Resumen(t)
    + $"\n    Tipo: {Get(t,"tipo")}"
    + $"\n    Persona/cargo de referencia: {Get(t,"persona_referencia")}"
    + $"\n    Correo: {(string.IsNullOrWhiteSpace(Get(t,"email")) ? "(no publicado)" : Get(t,"email"))}"
    + $"\n    Horario (fuente): {(string.IsNullOrWhiteSpace(Get(t,"horario")) ? "(no publicado)" : Get(t,"horario"))}"
    + $"\n    Web: {Get(t,"web")}"
    + $"\n    Coordenadas: {Get(t,"latitud")}, {Get(t,"longitud")}"
    + $"\n    Fuente: {Get(t,"fuente")}"
    + $"\n    Notas: {Get(t,"notas")}";

void Ayuda()
{
    Console.WriteLine($"{Titulo} — versión .NET (Windows) {Version}");
    Console.WriteLine("""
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
        Un término suelto equivale a --buscar:  PaginasAmarillasAlcampo.exe Sevilla
        """);
}

static string Get(Dictionary<string, string> t, string k) => t.TryGetValue(k, out var v) ? v : "";
static bool Eq(Dictionary<string, string> t, string k, string v) =>
    string.Equals(Get(t, k), v, StringComparison.OrdinalIgnoreCase);

static string Escapar(string s) =>
    (s.Contains(',') || s.Contains('"') || s.Contains('\n')) ? "\"" + s.Replace("\"", "\"\"") + "\"" : s;

static (string[] cabecera, List<string[]> filas) LeerCsv(string[] lineas)
{
    var outFilas = new List<string[]>();
    foreach (var linea in lineas)
    {
        if (string.IsNullOrWhiteSpace(linea)) continue;
        var campos = new List<string>();
        var actual = new StringBuilder();
        bool enComillas = false;
        for (int i = 0; i < linea.Length; i++)
        {
            char ch = linea[i];
            if (enComillas)
            {
                if (ch == '"')
                {
                    if (i + 1 < linea.Length && linea[i + 1] == '"') { actual.Append('"'); i++; }
                    else enComillas = false;
                }
                else actual.Append(ch);
            }
            else if (ch == '"') enComillas = true;
            else if (ch == ',') { campos.Add(actual.ToString()); actual.Clear(); }
            else actual.Append(ch);
        }
        campos.Add(actual.ToString());
        outFilas.Add(campos.ToArray());
    }
    return (outFilas[0], outFilas.Skip(1).ToList());
}

static string Normalizar(string s)
{
    var nfd = s.Normalize(NormalizationForm.FormD);
    var sinAcentos = new string(nfd.Where(c => CharUnicodeInfo.GetUnicodeCategory(c) != UnicodeCategory.NonSpacingMark).ToArray());
    return sinAcentos.ToLowerInvariant().Trim();
}
