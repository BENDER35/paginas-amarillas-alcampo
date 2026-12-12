# Páginas Amarillas de los Alcampo de España

> Busca tiendas Alcampo de España por ciudad, comunidad autónoma, calle o código: dirección, teléfono, web, horario y persona/cargo de referencia.

![version](https://img.shields.io/badge/versión-1.0.0-blue) ![licencia](https://img.shields.io/badge/licencia-MIT-green)

Programa de consola gratuito y sin dependencias, con dos versiones equivalentes:

| Versión | Plataforma | Tecnología | Cómo se ejecuta |
|---|---|---|---|
| `build/paginas-amarillas-alcampo.jar` | Linux (y cualquier sistema con Java) | Java 17+ (un solo fichero `.java`, sin librerías externas) | `java -jar paginas-amarillas-alcampo.jar` |
| `PaginasAmarillasAlcampo.exe` | Windows | .NET 8 (C#) | Doble clic o desde PowerShell/CMD |

En ambos casos la **base de datos va incrustada** en el ejecutable/`.jar`, y además se puede
usar un `datos/alcampo.csv` externo y editable (`--csv <ruta>`).

## Uso rápido

```bash
# Sin argumentos: menú interactivo
java -jar paginas-amarillas-alcampo.jar

# Búsquedas directas (funcionan igual en la versión .NET de Windows)
java -jar paginas-amarillas-alcampo.jar --ciudad Granada
java -jar paginas-amarillas-alcampo.jar --buscar jerez          # no importa escribir sin acentos
java -jar paginas-amarillas-alcampo.jar --comunidad Andalucia   # idem: Andalucia = Andalucía
java -jar paginas-amarillas-alcampo.jar --id ACT-002            # ficha completa de una tienda
java -jar paginas-amarillas-alcampo.jar --comunidades           # cobertura por comunidad
java -jar paginas-amarillas-alcampo.jar --ciudad Sevilla --exportar sevilla.csv
```

Ejemplo de salida:

```
[ACT-002] Alcampo Granada (Avenida Juan Pablo II) — Granada (Andalucía)
    Dirección: Avenida Juan Pablo II 88, 18013 Granada
    Teléfono: +34 958 15 93 39
    Tipo: Hipermercado Alcampo
    Persona/cargo de referencia: Dirección de tienda - solicitar en Atención al Cliente
    ...
```

## Datos

- **317 tiendas** en 16 comunidades autónomas, en `datos/alcampo.csv`.
- Fuente: OpenStreetMap (licencia ODbL), revisada el **2026-12-12**; cada fila guarda su referencia (`fuente`).
- 38 tiendas traen teléfono público de la fuente; las demás indican «ver web oficial».
  **No se inventa ningún teléfono ni nombre de persona**: el campo de referencia usa el cargo
  («Dirección de tienda — solicitar en Atención al Cliente»). Si conoces un contacto público
  verificado, edita el CSV (ver la guía) y quedará disponible en ambos programas.
- Aviso: es un directorio comunitario/oficioso. Confirma teléfono y horario en
  [compraonline.alcampo.es](https://www.compraonline.alcampo.es/content/tiendas) antes de desplazarte.
  «Alcampo» es marca de su propietario; este proyecto no está afiliado a Alcampo/Auchan.

## Compilar y probar

```bash
bash scripts/compilar-linux.sh     # -> build/paginas-amarillas-alcampo.jar
bash scripts/compilar-windows.sh   # -> build/windows/PaginasAmarillasAlcampo.exe (autónomo, win-x64)
bash scripts/probar.sh             # batería automática de pruebas (ambas versiones)
```

## Guías didácticas

| Idioma | Guía |
|---|---|
| Español | [guia-didactica-es.md](docs/guia-didactica-es.md) |
| English | [guia-didactica-en.md](docs/guia-didactica-en.md) |
| Euskara | [guia-didactica-eu.md](docs/guia-didactica-eu.md) |
| Asturianu (bable) | [guia-didactica-ast.md](docs/guia-didactica-ast.md) |

## Espejo (mirror) GitHub ⇄ GitLab

Repositorio principal en **GitHub** y espejo en **GitLab**, sincronizados en ambos sentidos:

- GitHub → GitLab: pull-mirror configurado en GitLab + workflow de GitHub `mirror-to-gitlab`.
- GitLab → GitHub: job `mirror-to-github` en el pipeline de GitLab (`.gitlab-ci.yml`).

Detalle y verificación: [docs/MIRROR.md](docs/MIRROR.md).

## Licencia

Código bajo MIT ([LICENSE](LICENSE)). Los datos de `datos/alcampo.csv` proceden de
OpenStreetMap y se difunden bajo ODbL (attribution/share-alike): incluye la referencia
`fuente` de cada tienda y la atribución © colaboradores de OpenStreetMap.

<!-- PLATAFORMAS:INICIO -->
## Plataformas: Windows · Android (APK) · Termux y espejo GitHub <-> GitLab

| Plataforma | Versión en este repo | Uso |
|---|---|---|
| Linux | Programa principal del repo (`windows/PaginasAmarillasAlcampo/PaginasAmarillasAlcampo.csproj`) | Ejecuta el programa como indica el README principal |
| Windows | `windows/paginas-amarillas-alcampo.cmd` / `windows/paginas-amarillas-alcampo.ps1`, o el proyecto .NET: `windows/PaginasAmarillasAlcampo/PaginasAmarillasAlcampo.csproj` | `powershell -ExecutionPolicy Bypass -File windows\paginas-amarillas-alcampo.ps1 --list` · `windows\paginas-amarillas-alcampo.cmd` |
| Android (APK) | `android/paginas-amarillas-alcampo.apk` (WebView + puente a Termux) | Instala el APK y pulsa «Ejecutar en Termux» (requiere Termux de F-Droid) |
| Termux | `termux/paginas-amarillas-alcampo.sh` | `bash termux/paginas-amarillas-alcampo.sh --install` · `bash termux/paginas-amarillas-alcampo.sh --list` · `bash termux/paginas-amarillas-alcampo.sh --run 1` |

- **Espejo bidireccional automático:** GitHub: https://github.com/BENDER35/paginas-amarillas-alcampo · GitLab: https://gitlab.com/BENDER_5000/paginas-amarillas-alcampo
- GitLab → GitHub: *push mirror* nativo de GitLab (Settings → Repository → Mirroring) + respaldo `mirror-pull-gitlab.yml`.
- GitHub → GitLab: workflow `mirror-to-gitlab.yml` + `scripts/mirror.sh --to gitlab` (sin `--force`; si diverge, avisa).
- Verificar sin escribir: `bash scripts/mirror.sh --to gitlab --verify` y `bash scripts/mirror.sh --to github --verify`.
- Detalle completo y comandos de compilación: [`PLATAFORMAS.md`](PLATAFORMAS.md).
<!-- PLATAFORMAS:FIN -->
