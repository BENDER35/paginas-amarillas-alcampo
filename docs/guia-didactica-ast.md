# Guía didáctica — Páxines marielles de los Alcampo d'España

*Guía paso a pasu n'asturianu (bable) · [Español](guia-didactica-es.md) · [English](guia-didactica-en.md) · [Euskara](guia-didactica-eu.md)*

## 0. ¿Qué ye esti programa?

Ye un **directoriu de tiendes Alcampo d'España** que funciona na terminal (consola), ensin
gráficos y ensin instalar coses rares. Sirve pa responder entrugues como:

- «¿Ún ta l'Alcampo de Granada y cuál ye'l so teléfono?»
- «¿Qué Alcampo hai n'Andalucía?»
- «Quiero la ficha completa de la tienda ACT-002» (direición, códigu postal, web, horariu y
  la **persona o cargu de referencia** a la que dirixise).

Hai dos versiones **equivalentes** que comparten la mesma base de datos (`datos/alcampo.csv`):

| Carpeta | Versión | Pa quién |
|---|---|---|
| `linux/` | Java (`.jar`) | Linux y cualquier sistema con Java 17 o más |
| `windows/` | .NET / C# (`.exe`) | Windows 10/11 |

La `.jar` de Java y el `.exe` de .NET lleven los datos **incrustados dientro**, asina que
funcionan anque nun esista la carpeta `datos/`. Y si quies correxir o ampliar datos, edites
el CSV y los programes prefierenlo a la copia incrustada.

## 1. Requisitos

- **Linux/Java:** un JDK/JRE 17 o superior. Compruébalo con `java -version`.
- **Windows/.NET:** el `.exe` publicáu ye *autónomu* (nun precisa instalar .NET). Pa
  *compilar* el códigu sí necesitas el SDK de .NET 8 (o superior): `dotnet --version`.
- Espaciu: unos pocos MB (el `.exe` autónomu de Windows ocupa algo más, ~70 MB, porque
  inclúi'l runtime de .NET; la `.jar` son 27 KB).

## 2. Primer execución (lo más fácil)

### Linux

```bash
bash scripts/compilar-linux.sh            # xenera build/paginas-amarillas-alcampo.jar
java -jar build/paginas-amarillas-alcampo.jar
```

Ábrese'l menú interactivu:

```
1) Buscar por texto libre   2) Buscar por ciudad
3) Buscar por comunidad      4) Listar todo
5) Ver detalle por código    6) Comunidades y cobertura
Elige una opción (0 = salir):
```

Prueba la opción **6** pa ver la cobertoria (317 tiendes, 16 comunidaes autónomes) y la
**2** con `Granada` pa ver cómo sale'l teléfono cuando la fonte lu publica.

### Windows

Descarga `PaginasAmarillasAlcampo.exe` de la *release* (o compílalu con
`bash scripts/compilar-windows.sh`). Fa doble clic —o ábrelo dende PowerShell— y vas ver
el mesmu menú interactivu:

```powershell
.\PaginasAmarillasAlcampo.exe --ciudad Granada
.\PaginasAmarillasAlcampo.exe --id ACT-002
```

## 3. Formes de buscar

| Comando | Qué fai |
|---|---|
| `java -jar app.jar --buscar jerez` | Busca'l testu en todos los campos, **ensin importar acentos nin mayúscules** |
| `java -jar app.jar Sevilla` | Un términu sueltu equivale a `--buscar` |
| `java -jar app.jar --ciudad Granada` | Solo tiendes d'esa ciudá |
| `java -jar app.jar --comunidad Andalucia` | Solo esa comunidá (`Andalucia` val por `Andalucía`) |
| `java -jar app.jar --provincia Madrid` | `--provincia` ye un alias de `--comunidad` |
| `java -jar app.jar --id ACT-002` | Ficha completa: direición, teléfono, corréu, web, horariu, coordenaes, **persona/cargu de referencia**, fonte y notes |
| `java -jar app.jar --listar` | Toles tiendes |
| `java -jar app.jar --comunidades` | Resume: cuántes tiendes hai por comunidá |
| `java -jar app.jar --csv mi.csv ...` | Usa otro ficheru de datos en cuenta del incrustáu |
| `java -jar app.jar --version` / `--ayuda` | Versión / ayuda |

Los filtros combínense: `--ciudad Sevilla --exportar sevilla.csv` guarda nun CSV les
tiendes atopaes (útil pa facer tu propia fueya de cálculu o axenda).

### Exerciciu 1
Busca `jerez` ensin acentu y depués `Jerez`. ¿Por qué da'l mesmu resultáu?
(Pista:'l programa «normaliza» quitando diacríticos antes de comparar.)

### Exerciciu 2
Esporta a CSV les tiendes de la to comunidá y ábrelo con LibreOffice Calc / Excel.
¿Qué columnes añadíes si quixeres tener tamién el horariu d'apertura de cada tienda?

## 4. La base de datos: `datos/alcampo.csv`

Ye un CSV normal (ábrelo cualquier editor de testu o fueya de cálculu). Cabecera:

```
id,tienda,tipo,calle,numero,codigo_postal,ciudad,comunidad,telefono,email,web,
persona_referencia,horario,latitud,longitud,fuente,notas
```

- `id`: códigu curtiu y estable de la tienda (`ACT-001`, `ACT-002`, …). Ye la clave pa `--id`.
- `persona_referencia`: **a quién dirixise**. Por privacidá y exactitú nun s'inventen nomes
  de persones: por defectu diz «Dirección de tienda — solicitar en Atención al Cliente».
  Si una tienda publica un responsable de referencia na so web oficial, puedes ponelo equí
  (nome públicu o cargu + vía de contautu pública) y va apaecer en `--id` nes dos versiones.
- `telefono`/`email`: déxalos en blancu si nun son públicos y verificables; el programa
  va amosar «(nun publicáu na fonte; ve la web oficial)» en cuenta d'inventar datos.
- `fuente`: referencia en OpenStreetMap (`OpenStreetMap/nodo/…`) de la que salió'l rexistru.
- Si un campu contién comes, escríbelo entecomilláu: `"Calle Mayor, 3"`.

### Exerciciu 3 (actualizar una tienda)
1. Abre `datos/alcampo.csv` con un editor.
2. Busca la to ciudá y comprueba teléfono y horariu na web oficial d'Alcampo.
3. Correxi la fila, guarda, y vuelve buscar. ¿Cuántes comes «extra» tuviste qu'entecomillar?

## 5. Privacidá y exactitú (lleelo, ye importante)

- Esto ye un **directoriu comunitariu/oficiosu**: nun lu publica Alcampo nin Auchan.
- Los datos vienen de OpenStreetMap (licencia ODbL) revisaos el 2026-12-12; pueden quedar
  desfasados (cierres, cambeos de teléfono u horariu). **Confirmá siempre na web oficial**
  d'Alcampo antes de desplazate o llamar.
- Nun se publiquen datos personales non públicos: nada de teléfonos privaos nin nomes inventaos.
- «Alcampo» ye una marca del so propietariu; citala equí ye solo descriptivu.

## 6. Compilar dende'l códigu (pa curioses y curiosos)

### Java (Linux)

```bash
javac -encoding UTF-8 -d build/java linux/PaginasAmarillasAlcampo.java
jar --create --file build/paginas-amarillas-alcampo.jar \
    --main-class PaginasAmarillasAlcampo -C build/java . -C datos alcampo.csv
```

Fíxate: el últimu `-C datos alcampo.csv` mete'l CSV **dientro** de la `.jar`.
`PaginasAmarillasAlcampo.java` ye un únicu ficheru, ensin dependencies: ideal pa lleelo
enteru y entender el parser CSV a mano.

### .NET (Windows)

```bash
dotnet publish windows/PaginasAmarillasAlcampo/PaginasAmarillasAlcampo.csproj \
  -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true \
  -o build/windows
```

El proyeutu incrusta'l mesmu CSV como recursu (`EmbeddedResource`) y activa
`RollForward=LatestMajor` pa funcionar tamién con runtimes de .NET más nuevos que'l 8.

## 7. Pruebes automátiques

```bash
bash scripts/probar.sh        # Linux: compila y prueba Java + .NET, y la jar autónoma
```

En Windows: `powershell -ExecutionPolicy Bypass -File scripts\probar.ps1`.
Les pruebes comprueben versión, busca por ciudá con teléfono real de la fonte, busca ensin
acentos, ficha por códigu, cobertoria (317) y el menú interactivu. Si dalguna falla, el
script sale con códigu ≠ 0 y te diz cuál.

### ¿Qué facer si una prueba falla?
1. Repite compilando dende cero (los scripts borren `build/` antes de compilar).
2. Revisa que tienes JDK 17+ (`java -version`) y SDK .NET 8+ (`dotnet --version`).
3. Si edites el CSV, comprueba que nun rompiste les comilles: cada fila debe tener les
   mesmes comes que la cabecera (17 columnes).

## 8. Problemes frecuentes

| Síntoma | Causa probable / arreglu |
|---|---|
| `UnsupportedClassVersionError` | Java mui vieyu: instala JDK 17+ |
| «You must install or update .NET…» | Runtime .NET 8 ausente al executar la build normal; usa la build autónoma (`compilar-windows.sh`) |
| «nun s'atopó datos/alcampo.csv» | Executa dende la carpeta del proyeutu o pasa `--csv <ruta>`; la `.jar`/`.exe` de release ya lleva los datos dientro |
| Una busca nun atopa nada | Puede que esa tienda entá nun tea en OpenStreetMap/dataset: prueba `--comunidades` y añade la fila al CSV (exerciciu 3) |
| Acentos raros na consola de Windows | Abre PowerShell con `chcp 65001` (UTF-8) antes d'executar |

## 9. Códigu en GitHub y GitLab

El repositoriu vive en **GitHub** con espeyu automáticu bidireccional en **GitLab**
(detalle en [MIRROR.md](MIRROR.md)). Cada versión estable publícase como *release* con un
`.zip` que contén el `.exe` de Windows, la `.jar` de Java, los datos y esta documentación.

## 10. Llicencia

Códigu: MIT ([LICENSE](../LICENSE)). Datos `datos/alcampo.csv`: OpenStreetMap, ODbL
(atribución a los sos collaboradores; la referencia de cada tienda ta na columna `fuente`).
