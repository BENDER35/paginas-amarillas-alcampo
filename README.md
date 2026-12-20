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

---

## Aviso legal

- **Carácter no oficial:** Este proyecto es una iniciativa ciudadana e informativa, sin vinculación con la administración, organismo o empresa cuyos datos se recopilan. No es un canal oficial de atención ni de tramitación.
- **Veracidad y actualización:** Los datos proceden de fuentes públicas y oficiales cuando así se indica, pero pueden contener errores o quedar desactualizados sin previo aviso. Verifica siempre la información en la fuente oficial antes de cualquier uso oficial o relevante.
- **Datos personales:** Solo se incluyen datos de contacto públicos (cargos, teléfonos de centralita/servicios y webs institucionales). Si eres una persona afectada y quieres solicitar la corrección, actualización o eliminación de tus datos, abre un *issue* en este repositorio o contacta con la persona titular del proyecto. El tratamiento se realiza conforme al Reglamento (UE) 2016/679 (RGPD) y la Ley Orgánica 3/2018 (LOPDGDD).
- **Propiedad intelectual y reutilización:** El código se distribuye bajo la licencia indicada en `LICENSE`, si existe. Los datos y contenidos de terceros pertenecen a sus respectivos titulares y deben reutilizarse respetando las condiciones publicadas por cada fuente (por ejemplo, términos de *open data* o licencia ODbL cuando proceda).
- **Responsabilidad:** La persona autora no responde del uso que se haga de la información ni de los daños derivados de decisiones tomadas basándose en ella, ni de los contenidos de los sitios enlazados. El uso de este proyecto implica aceptar este aviso.
- **Emergencias y envío de currículums:** No utilices los teléfonos, correos electrónicos ni direcciones de este directorio para casos de emergencia ni para enviar tu currículum al departamento de recursos humanos de ningún organismo o empresa. En caso de emergencia llama al 112 o contacta directamente con el servicio oficial correspondiente, y para enviar tu currículum utiliza únicamente los canales oficiales de empleo de cada organismo o empresa. Este proyecto es solo un directorio informativo y no es un canal oficial de atención, tramitación ni selección de personal.

<!-- email-linkedin-v1.1.0 -->
## Búsqueda por correo y LinkedIn (v1.1.0, 2026-12-13)

Todas las bases de datos de esta serie aceptan búsqueda por correo electrónico y por cuenta de LinkedIn. Herramienta común sin dependencias:

```bash
python3 buscar_contactos.py --email texto
python3 buscar_contactos.py --linkedin empresa
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```

La columna `email_verificacion` indica el estado de cada correo (`ok_mx`, `sintaxis_ok_sin_mx`, `sintaxis_invalida`, `sin_correo_publicado`) y la columna `linkedin` contiene la página corporativa verificada cuando existe. Detalle por repositorio: `VERIFICACION_EMAIL_LINKEDIN_2026-12-13.md`.

---

## Versión para Linux de bajos recursos / equipos antiguos (release aparte)

Se publica una release separada **`v2026.12.20-lowres`** pensada para equipos con pocos recursos o hardware antiguo.

### Qué incluye (cuando aplica)
- `*-lowres-linux-x86_64.zip` / `.tar.gz`: paquete portable para Linux (incluye scripts `.py`/`.sh`, `.jar` Java si existe, y datos). Funciona en PCs antiguos con Linux 32/64-bit y pocos recursos.
- `*_lowres_amd64.deb`: paquete Debian/Ubuntu (amd64) que instala el contenido en `/opt/<app>/` y un lanzador en `/usr/local/bin/`.
- Para repos con Java: se incluye JAR ejecutable (`java -jar ...`) compatible con JRE 8+ (apto para equipos antiguos).
- Para repos con Python: script ejecutable con Python 3 (sin dependencias pesadas).
- Para repos con .NET: se incluye código fuente y se recomienda la build framework-dependent para bajo consumo; binarios self-contained solo en arquitecturas soportadas.

### Recomendaciones para equipos antiguos / bajos recursos
- Linux: usar el `.deb` o el `.tar.gz` portable. Preferir el JAR/script (mínimo consumo de RAM).
- Windows antiguo: usar el `.jar` con JRE 8+ o el `.exe` si se incluye.
- Evitar ejecutar varias búsquedas en paralelo; usar `--help` para opciones de límite.
- No requiere GPU ni servicios en segundo plano.
