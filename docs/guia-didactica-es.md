# Guía didáctica — Páginas Amarillas de los Alcampo de España

*Guía paso a paso en español · [English](guia-didactica-en.md) · [Euskara](guia-didactica-eu.md) · [Asturianu](guia-didactica-ast.md)*

## 0. ¿Qué es este programa?

Es un **directorio de tiendas Alcampo de España** que funciona en la terminal (consola), sin
gráficos y sin instalar dependencias raras. Sirve para responder preguntas como:

- «¿Dónde está el Alcampo de Granada y cuál es su teléfono?»
- «¿Qué Alcampo hay en Andalucía?»
- «Quiero la ficha completa de la tienda ACT-002» (dirección, código postal, web, horario y
  **persona o cargo de referencia** al que dirigirse).

Hay dos versiones **equivalentes** que comparten la misma base de datos (`datos/alcampo.csv`):

| Carpeta | Versión | Para quién |
|---|---|---|
| `linux/` | Java (`.jar`) | Linux y cualquier sistema con Java 17 o más |
| `windows/` | .NET / C# (`.exe`) | Windows 10/11 |

La `.jar` de Java y el `.exe` de .NET llevan los datos **incrustados dentro**, así que funcionan
aunque no exista la carpeta `datos/`. Y si quieres corregir o ampliar datos, editas el CSV y
los programas lo prefieren a la copia incrustada.

## 1. Requisitos

- **Linux/Java:** un JDK/JRE 17 o superior. Compruébalo con `java -version`.
- **Windows/.NET:** el `.exe` publicado es *autónomo* (no necesita instalar .NET). Para
  *compilar* el código sí necesitas el SDK de .NET 8 (o superior): `dotnet --version`.
- Espacio: unos pocos MB (el `.exe` autónomo de Windows ocupa algo más, ~70 MB, porque incluye
  el runtime de .NET; la `.jar` son 27 KB).

## 2. Primera ejecución (lo más fácil)

### Linux

```bash
bash scripts/compilar-linux.sh            # genera build/paginas-amarillas-alcampo.jar
java -jar build/paginas-amarillas-alcampo.jar
```

Se abre el menú interactivo:

```
1) Buscar por texto libre   2) Buscar por ciudad
3) Buscar por comunidad      4) Listar todo
5) Ver detalle por código    6) Comunidades y cobertura
Elige una opción (0 = salir):
```

Prueba la opción **6** para ver la cobertura (317 tiendas, 16 comunidades) y la **2** con
`Granada` para ver cómo sale el teléfono cuando la fuente lo publica.

### Windows

Descarga `PaginasAmarillasAlcampo.exe` de la *release* (o compílalo con
`bash scripts/compilar-windows.sh` / `dotnet publish ... -r win-x64 --self-contained`).
Haz doble clic —o ábrelo desde PowerShell— y verás el mismo menú interactivo. En PowerShell
puedes pasar opciones igual que en Linux:

```powershell
.\PaginasAmarillasAlcampo.exe --ciudad Granada
.\PaginasAmarillasAlcampo.exe --id ACT-002
```

## 3. Formas de buscar

| Comando | Qué hace |
|---|---|
| `java -jar app.jar --buscar jerez` | Busca el texto en todos los campos, **sin importar acentos ni mayúsculas** |
| `java -jar app.jar Sevilla` | Un término suelto equivale a `--buscar` |
| `java -jar app.jar --ciudad Granada` | Solo tiendas de esa ciudad |
| `java -jar app.jar --comunidad Andalucia` | Solo esa comunidad (`Andalucia` vale por `Andalucía`) |
| `java -jar app.jar --provincia Madrid` | `--provincia` es un alias de `--comunidad` |
| `java -jar app.jar --id ACT-002` | Ficha completa: dirección, teléfono, correo, web, horario, coordenadas, **persona/cargo de referencia**, fuente y notas |
| `java -jar app.jar --listar` | Todas las tiendas |
| `java -jar app.jar --comunidades` | Resumen: cuántas tiendas hay por comunidad |
| `java -jar app.jar --csv mi.csv ...` | Usa otro fichero de datos en vez del incrustado |
| `java -jar app.jar --version` / `--ayuda` | Versión / ayuda |

Los filtros se combinan: `--ciudad Sevilla --exportar sevilla.csv` guarda en un CSV las
tiendas encontradas (útil para hacer tu propia hoja de cálculo o agenda).

### Ejercicio 1
Busca `jerez` sin acento y luego `Jerez`. ¿Por qué da el mismo resultado?
(Pista: el programa «normaliza» quitando diacríticos antes de comparar.)

### Ejercicio 2
Exporta a CSV las tiendas de tu comunidad y ábrelo con LibreOffice Calc / Excel.
¿Qué columnas añadirías si quisieras tener también el horario de apertura de cada tienda?

## 4. La base de datos: `datos/alcampo.csv`

Es un CSV normal (se abre con cualquier editor de texto o hoja de cálculo). Cabecera:

```
id,tienda,tipo,calle,numero,codigo_postal,ciudad,comunidad,telefono,email,web,
persona_referencia,horario,latitud,longitud,fuente,notas
```

- `id`: código corto y estable de la tienda (`ACT-001`, `ACT-002`, …). Es la clave para `--id`.
- `persona_referencia`: **a quién dirigirse**. Por privacidad y exactitud no se inventan
  nombres de personas: por defecto dice «Dirección de tienda — solicitar en Atención al
  Cliente». Si una tienda publica un responsable/comercial de referencia en su web oficial,
  puedes ponerlo aquí (nombre público o cargo + vía de contacto pública) y aparecerá en
  `--id` en ambas versiones.
- `telefono`/`email`: déjalos en blanco si no son públicos y verificables; el programa
  mostrará «(no publicado en la fuente; ver web oficial)» en lugar de inventar datos.
- `fuente`: referencia en OpenStreetMap (`OpenStreetMap/nodo/…`) de la que salió el registro.
- Si un campo contiene comas, escríbelo entrecomillado: `"Calle Mayor, 3"`.

### Ejercicio 3 (actualizar una tienda)
1. Abre `datos/alcampo.csv` con un editor.
2. Busca tu ciudad y comprueba teléfono y horario en la web oficial de Alcampo.
3. Corrige la fila, guarda, y vuelve a buscar. ¿Cuántas comas «extra» tuviste que entrecomillar?

## 5. Privacidad y exactitud (léelo, es importante)

- Este es un **directorio comunitario/oficioso**: no lo publica Alcampo ni Auchan.
- Los datos vienen de OpenStreetMap (licencia ODbL) revisados el 2026-12-12; pueden quedar
  desfasados (cierres, cambios de teléfono u horario). **Confirmá siempre en la web oficial**
  de Alcampo antes de desplazarte o llamar.
- No se publican datos personales no públicos: nada de teléfonos privados ni nombres inventados.
- «Alcampo» es una marca de su propietario; citarla aquí es solo descriptivo.

## 6. Compilar desde el código (para curiosas y curiosos)

### Java (Linux)

```bash
javac -encoding UTF-8 -d build/java linux/PaginasAmarillasAlcampo.java
jar --create --file build/paginas-amarillas-alcampo.jar \
    --main-class PaginasAmarillasAlcampo -C build/java . -C datos alcampo.csv
```

Fíjate: el último `-C datos alcampo.csv` mete el CSV **dentro** del `.jar`. `PaginasAmarillasAlcampo.java`
es un único fichero, sin dependencias: ideal para leerlo entero y entender el parser CSV a mano.

### .NET (Windows)

```bash
dotnet publish windows/PaginasAmarillasAlcampo/PaginasAmarillasAlcampo.csproj \
  -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true \
  -o build/windows
```

El proyecto incrusta el mismo CSV como recurso (`EmbeddedResource`) y activa
`RollForward=LatestMajor` para funcionar también con runtimes de .NET más nuevos que el 8.

## 7. Pruebas automáticas

```bash
bash scripts/probar.sh        # Linux: compila y prueba Java + .NET, y el jar autónomo
```

En Windows: `powershell -ExecutionPolicy Bypass -File scripts\probar.ps1`.
Las pruebas comprueban versión, búsqueda por ciudad con teléfono real de la fuente, búsqueda
sin acentos, ficha por código, cobertura (317) y el menú interactivo. Si alguna falla, el
script sale con código ≠ 0 y te dice cuál.

### ¿Qué hacer si una prueba falla?
1. Repite compilando desde cero (los scripts borran `build/` antes de compilar).
2. Revisa que tienes JDK 17+ (`java -version`) y SDK .NET 8+ (`dotnet --version`).
3. Si editaste el CSV, comprueba que no rompiste las comillas: cada fila debe tener las
   mismas comas que la cabecera (17 columnas).

## 8. Problemas frecuentes

| Síntoma | Causa probable / arreglo |
|---|---|
| `UnsupportedClassVersionError` | Java demasiado viejo: instala JDK 17+ |
| «You must install or update .NET…» | Runtime .NET 8 ausente al ejecutar la build normal; usa la build autónoma (`compilar-windows.sh`) |
| «no se encontró datos/alcampo.csv» | Ejecuta desde la carpeta del proyecto o pasa `--csv <ruta>`; el `.jar`/`.exe` de release ya lleva los datos dentro |
| Una búsqueda no encuentra nada | Puede que esa tienda aún no esté en OpenStreetMap/dataset: prueba `--comunidades` y añade la fila al CSV (ejercicio 3) |
| Acentos raros en consola de Windows | Abre PowerShell con `chcp 65001` (UTF-8) antes de ejecutar |

## 9. Código en GitHub y GitLab

El repositorio vive en **GitHub** con espejo automático bidireccional en **GitLab**
(detalle en [MIRROR.md](MIRROR.md)). Cada versión estable se publica como *release* con un
`.zip` que contiene el `.exe` de Windows, el `.jar` de Java, los datos y esta documentación.

## 10. Licencia

Código: MIT ([LICENSE](../LICENSE)). Datos `datos/alcampo.csv`: OpenStreetMap, ODbL
(atribución a sus colaboradores; la referencia de cada tienda está en la columna `fuente`).
