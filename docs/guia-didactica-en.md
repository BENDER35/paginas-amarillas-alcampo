# Didactic guide — Yellow Pages of Alcampo stores in Spain

*Step-by-step guide in English · [Español](guia-didactica-es.md) · [Euskara](guia-didactica-eu.md) · [Asturianu](guia-didactica-ast.md)*

## 0. What is this program?

It is a **directory of Alcampo stores in Spain** that runs in the terminal, with no graphics
and no exotic dependencies. It answers questions like:

- "Where is the Alcampo in Granada and what is its phone number?"
- "Which Alcampo stores are in Andalusia?"
- "Show me the full record of store ACT-002" (address, postcode, website, opening hours and
  the **reference person/role** to ask for).

There are two **equivalent** versions sharing the same database (`datos/alcampo.csv`):

| Folder | Version | For whom |
|---|---|---|
| `linux/` | Java (`.jar`) | Linux and any system with Java 17+ |
| `windows/` | .NET / C# (`.exe`) | Windows 10/11 |

Both the Java `.jar` and the .NET `.exe` embed the data **inside the file**, so they work even
without the `datos/` folder. And if you want to fix or extend the data, you edit the CSV and
both programs prefer it over the embedded copy.

## 1. Requirements

- **Linux/Java:** a JDK/JRE 17 or newer. Check with `java -version`.
- **Windows/.NET:** the published `.exe` is *self-contained* (no .NET install needed). To
  *build* the code you do need the .NET 8 SDK (or newer): `dotnet --version`.
- Disk space: a few MB (the self-contained Windows `.exe` is bigger, ~70 MB, because it
  includes the .NET runtime; the `.jar` is 27 KB).

## 2. First run (the easy way)

### Linux

```bash
bash scripts/compilar-linux.sh            # creates build/paginas-amarillas-alcampo.jar
java -jar build/paginas-amarillas-alcampo.jar
```

An interactive menu opens:

```
1) Buscar por texto libre   2) Buscar por ciudad
3) Buscar por comunidad      4) Listar todo
5) Ver detalle por código    6) Comunidades y cobertura
Elige una opción (0 = salir):
```

Try option **6** to see coverage (317 stores, 16 autonomous communities) and option **2**
with `Granada` to see a published phone number.

### Windows

Download `PaginasAmarillasAlcampo.exe` from the release (or build it with
`bash scripts/compilar-windows.sh`). Double-click it — or run it from PowerShell — and you
will see the same interactive menu:

```powershell
.\PaginasAmarillasAlcampo.exe --ciudad Granada
.\PaginasAmarillasAlcampo.exe --id ACT-002
```

## 3. Ways to search

| Command | What it does |
|---|---|
| `java -jar app.jar --buscar jerez` | Searches every field, **ignoring case and accents** |
| `java -jar app.jar Sevilla` | A bare term is the same as `--buscar` |
| `java -jar app.jar --ciudad Granada` | Only that city |
| `java -jar app.jar --comunidad Andalucia` | Only that autonomous community (`Andalucia` works for `Andalucía`) |
| `java -jar app.jar --provincia Madrid` | `--provincia` is an alias of `--comunidad` |
| `java -jar app.jar --id ACT-002` | Full record: address, phone, email, website, hours, coordinates, **reference person/role**, source, notes |
| `java -jar app.jar --listar` | Every store |
| `java -jar app.jar --comunidades` | Summary: stores per autonomous community |
| `java -jar app.jar --csv my.csv ...` | Use a different data file instead of the embedded one |
| `java -jar app.jar --version` / `--help` | Version / help |

Filters combine: `--ciudad Sevilla --exportar sevilla.csv` saves the matches to a CSV
(handy for your own spreadsheet or address book).

### Exercise 1
Search `jerez` without accent, then `Jerez`. Why is the result the same?
(Hint: the program "normalises" by stripping diacritics before comparing.)

### Exercise 2
Export your community's stores to CSV and open it in LibreOffice Calc / Excel.
Which columns would you add if you also wanted each store's opening hours?

## 4. The database: `datos/alcampo.csv`

A plain CSV file (any text editor or spreadsheet opens it). Header:

```
id,tienda,tipo,calle,numero,codigo_postal,ciudad,comunidad,telefono,email,web,
persona_referencia,horario,latitud,longitud,fuente,notas
```

- `id`: short, stable store code (`ACT-001`, `ACT-002`, …) used by `--id`.
- `persona_referencia`: **who to ask for**. For privacy and accuracy no personal names are
  invented: by default it says "Dirección de tienda — solicitar en Atención al Cliente"
  (store management — ask at Customer Service). If a store publishes a reference manager on
  its official website, put it here (public name or role + public contact) and it will show
  up under `--id` in both versions.
- `telefono`/`email`: leave blank when not public and verifiable; the program will print
  "(not published in the source; see official website)" instead of inventing data.
- `fuente`: OpenStreetMap reference (`OpenStreetMap/node/…`) the record came from.
- If a field contains commas, wrap it in quotes: `"Calle Mayor, 3"`.

### Exercise 3 (update a store)
1. Open `datos/alcampo.csv` in an editor.
2. Find your city and verify phone/hours on Alcampo's official website.
3. Fix the row, save, and search again. How many extra commas did you have to quote?

## 5. Privacy and accuracy (please read)

- This is a **community/unofficial directory**: Alcampo/Auchan does not publish it.
- Data comes from OpenStreetMap (ODbL licence), reviewed on 2026-12-12; it can go stale
  (closures, phone or hours changes). **Always confirm on Alcampo's official website**
  before travelling or calling.
- No non-public personal data is published: no private phone numbers, no invented names.
- "Alcampo" is its owner's trademark; mentioning it here is purely descriptive.

## 6. Building from source

### Java (Linux)

```bash
javac -encoding UTF-8 -d build/java linux/PaginasAmarillasAlcampo.java
jar --create --file build/paginas-amarillas-alcampo.jar \
    --main-class PaginasAmarillasAlcampo -C build/java . -C datos alcampo.csv
```

Note the last `-C datos alcampo.csv`: it packs the CSV **inside** the `.jar`.
`PaginasAmarillasAlcampo.java` is a single dependency-free file — perfect for reading the
hand-written CSV parser end to end.

### .NET (Windows)

```bash
dotnet publish windows/PaginasAmarillasAlcampo/PaginasAmarillasAlcampo.csproj \
  -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true \
  -o build/windows
```

The project embeds the same CSV as a resource (`EmbeddedResource`) and sets
`RollForward=LatestMajor` so it also runs on newer .NET runtimes than 8.

## 7. Automatic tests

```bash
bash scripts/probar.sh        # Linux: builds and tests Java + .NET and the standalone jar
```

On Windows: `powershell -ExecutionPolicy Bypass -File scripts\probar.ps1`.
The tests check version, city search with a real phone from the source, accent-insensitive
search, record-by-code, coverage (317) and the interactive menu. Any failure exits non-zero
and names the failing check.

### If a test fails
1. Rebuild from scratch (the scripts wipe `build/` first).
2. Check your JDK 17+ (`java -version`) and .NET 8+ SDK (`dotnet --version`).
3. If you edited the CSV, make sure its quoting still matches the header (17 columns).

## 8. Common problems

| Symptom | Likely cause / fix |
|---|---|
| `UnsupportedClassVersionError` | Java too old: install JDK 17+ |
| "You must install or update .NET…" | .NET 8 runtime missing when running a framework-dependent build; use the self-contained build (`compilar-windows.sh`) |
| "data file not found" | Run from the project folder or pass `--csv <path>`; release `.jar`/`.exe` already embed the data |
| A search finds nothing | That store may not be in OpenStreetMap/the dataset yet: check `--comunidades` and add a CSV row (exercise 3) |
| Garbled accents in a Windows console | Open PowerShell with `chcp 65001` (UTF-8) first |

## 9. Code on GitHub and GitLab

The repository lives on **GitHub** with an automatic two-way mirror on **GitLab**
(details in [MIRROR.md](MIRROR.md)). Every stable version is published as a *release* with a
`.zip` containing the Windows `.exe`, the Java `.jar`, the data and this documentation.

## 10. Licence

Code: MIT ([LICENSE](../LICENSE)). `datos/alcampo.csv` data: OpenStreetMap, ODbL
(attribution to its contributors; each store's reference is in the `fuente` column).
