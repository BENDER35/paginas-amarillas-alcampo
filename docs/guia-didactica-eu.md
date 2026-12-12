# Gida didaktikoa — Espainiako Alcampo dendak (Orri Horiak)

*Urratsez urratseko gida euskaraz · [Español](guia-didactica-es.md) · [English](guia-didactica-en.md) · [Asturianu](guia-didactica-ast.md)*

## 0. Zer da programa hau?

Espainiako **Alcampo denden direktorio** bat da, terminalean (kontsolan) dabilena, grafikorik
gabe eta mendekotasun arrarorik instalatu beharrik gabe. Honelako galderen erantzuna ematen du:

- «Non dago Granadako Alcampo, eta zein da bere telefonoa?»
- «Zein Alcampo denda daude Andaluzian?»
- «Erakutsidazu ACT-002 dendaren fitxa osoa» (helbidea, posta-kodea, webgunea, ordutegia eta
  jo beharreko **erreferentziazko pertsona/kargua**).

Bi bertsio **baliokide** daude, datu-base bera partekatzen dutenak (`datos/alcampo.csv`):

| Karpeta | Bertsioa | Norentzat |
|---|---|---|
| `linux/` | Java (`.jar`) | Linux eta Java 17 edo berriagoa duen edozein sistema |
| `windows/` | .NET / C# (`.exe`) | Windows 10/11 |

Java-ko `.jar`-ak eta .NET-eko `.exe`-ak datuak **fitxategiaren barruan** daramatzate, beraz
funtzionatzen dute `datos/` karpeta egon gabe ere. Eta datuak zuzendu edo zabaldu nahi badituzu,
CSV fitxategia editatzen duzu eta programa biek txertatutako kopiaren gainetik erabiltzen dute.

## 1. Baldintzak

- **Linux/Java:** JDK/JRE 17 edo berriagoa. Egiaztatu `java -version` komandoarekin.
- **Windows/.NET:** argitaratzen den `.exe`-a *autonomoa* da (.NET instalatu beharrik ez).
  Kodea *konpilatzeko*, ordea, .NET 8 SDK-a (edo berriagoa) behar duzu: `dotnet --version`.
- Lekua: MB gutxi batzuk (Windows-eko `.exe` autonomoak ~70 MB hartzen ditu, .NET runtimea
  barne duelako; `.jar`-ak 27 KB).

## 2. Lehenengo exekuzioa (modurik errazena)

### Linux

```bash
bash scripts/compilar-linux.sh            # build/paginas-amarillas-alcampo.jar sortzen du
java -jar build/paginas-amarillas-alcampo.jar
```

Menu interaktibo bat irekiko da:

```
1) Buscar por texto libre   2) Buscar por ciudad
3) Buscar por comunidad      4) Listar todo
5) Ver detalle por código    6) Comunidades y cobertura
Elige una opción (0 = salir):
```

Saiatu **6** aukera estaldura ikusteko (317 denda, 16 autonomia erkidego) eta **2** aukera
`Granada` idatzita, iturriak telefonoa argitaratzen duenean nola agertzen den ikusteko.

### Windows

Deskargatu `PaginasAmarillasAlcampo.exe` release-etik (edo konpilatu
`bash scripts/compilar-windows.sh` erabiliz). Egin klik bikoitza —edo exekutatu
PowerShell-etik—, menu interaktibo bera ikusiko duzu:

```powershell
.\PaginasAmarillasAlcampo.exe --ciudad Granada
.\PaginasAmarillasAlcampo.exe --id ACT-002
```

## 3. Bilatzeko moduak

| Komandoa | Zer egiten duen |
|---|---|
| `java -jar app.jar --buscar jerez` | Eremu guztietan bilatzen du, **azentuak eta maiuskulak kontuan hartu gabe** |
| `java -jar app.jar Sevilla` | Termino soil bat `--buscar`-en baliokidea da |
| `java -jar app.jar --ciudad Granada` | Hiri horretako dendak soilik |
| `java -jar app.jar --comunidad Andalucia` | Autonomia erkidego hori soilik (`Andalucia` = `Andalucía`) |
| `java -jar app.jar --provincia Madrid` | `--provincia` `--comunidad`-en alias bat da |
| `java -jar app.jar --id ACT-002` | Fitxa osoa: helbidea, telefonoa, helbide elektronikoa, webgunea, ordutegia, koordenatuak, **erreferentziazko pertsona/kargua**, iturria, oharrak |
| `java -jar app.jar --listar` | Denda guztiak |
| `java -jar app.jar --comunidades` | Laburpena: zenbat denda autonomia erkidego bakoitzean |
| `java -jar app.jar --csv nire.csv ...` | Txertatutakoaren ordez beste datu-fitxategi bat erabiltzen du |
| `java -jar app.jar --version` / `--ayuda` | Bertsioa / laguntza |

Iragazkiak konbinatu daitezke: `--ciudad Sevilla --exportar sevilla.csv` aurkitutakoak CSV
batean gordetzen du (zure kalkulu-orri edo helbide-agenda propioa egiteko baliagarria).

### 1. ariketa
Bilatu `jerez` azenturik gabe, eta gero `Jerez`. Zergatik emaitza bera?
(Arrastoa: programak alderatu aurretik diakritikoak kenduta «normalizatzen» du.)

### 2. ariketa
Esportatu zure autonomia erkidegoko dendak CSVra eta ireki LibreOffice Calc / Excel-en.
Zein zutabe gehituko zenituzke denda bakoitzaren ordutegia ere izan nahi baduzu?

## 4. Datu-basea: `datos/alcampo.csv`

CSV fitxategi arrunt bat da (edozein testu-editore edo kalkulu-orrirekin irekitzen da).
Goiburua:

```
id,tienda,tipo,calle,numero,codigo_postal,ciudad,comunidad,telefono,email,web,
persona_referencia,horario,latitud,longitud,fuente,notas
```

- `id`: dendaren kode labur eta egonkorra (`ACT-001`, `ACT-002`, …). `--id` gakoa da.
- `persona_referencia`: **norengana jo**. Pribatutasuna eta zehaztasuna direla eta, ez da
  pertsona-izenen asmakizunik egiten: lehenespenez «Dirección de tienda — solicitar en
  Atención al Cliente» (dendaren zuzendaritza — jo Bezeroarentzako Arretara) jartzen du.
  Denda batek bere webgune ofizialean erreferentziazko arduradun bat argitaratzen badu,
  jarri hemen (izen publikoa edo kargua + harremanetarako bide publikoa) eta `--id`
  saioan agertuko da bi bertsioetan.
- `telefono`/`email`: utzi hutsik publikoak eta egiaztagarriak ez direnean; programak
  «(iturrian ez da argitaratzen; ikusi webgune ofiziala)» erakutsiko du datuak asmatu ordez.
- `fuente`: OpenStreetMap-eko erreferentzia (`OpenStreetMap/node/…`) nondik atera zen erregistroa.
- Eremu batek komak baditu, komatxoen artean idatzi: `"Calle Mayor, 3"`.

### 3. ariketa (denda bat eguneratzea)
1. Ireki `datos/alcampo.csv` editore batekin.
2. Bilatu zure hiria eta egiaztatu telefonoa eta ordutegia Alcampo-ren webgune ofizialean.
3. Zuzen ezazu errenkada, gorde, eta bilatu berriro. Zenbat koma «extra» jarri behar izan dituzu komatxoetan?

## 5. Pribatutasuna eta zehaztasuna (irakurri, garrantzitsua da)

- Hau **komunitateko direktorio ofizialgabekoa** da: Alcampo/Auchan-ek ez du argitaratzen.
- Datuak OpenStreetMap-etik datoz (ODbL lizentzia), 2026-12-12an berrikusita; zaharkituta gera
  daitezke (itxierak, telefono edo ordutegi aldaketak). **Beti egiaztatu Alcampo-ren webgune
  ofizialean** joan edo deitu aurretik.
- Ez da datu pertsonal pribaturik argitaratzen: ez telefono pribaturik, ez izen asmatuak.
- «Alcampo» bere jabearen marka da; hemen aipatzea deskriptiboa besterik ez da.

## 6. Iturrietatik konpilatzea (jakin-minduentzat)

### Java (Linux)

```bash
javac -encoding UTF-8 -d build/java linux/PaginasAmarillasAlcampo.java
jar --create --file build/paginas-amarillas-alcampo.jar \
    --main-class PaginasAmarillasAlcampo -C build/java . -C datos alcampo.csv
```

Aloh kontu: azken `-C datos alcampo.csv`-k CSV-a `.jar` **barruan** sartzen du.
`PaginasAmarillasAlcampo.java` fitxategi bakarra da, mendekotasunik gabea: ezin hobea da
eskuz idatzitako CSV analizatzailea osorik irakurri eta ulertzeko.

### .NET (Windows)

```bash
dotnet publish windows/PaginasAmarillasAlcampo/PaginasAmarillasAlcampo.csproj \
  -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true \
  -o build/windows
```

Proiektuak CSV bera baliabide gisa txertatzen du (`EmbeddedResource`) eta
`RollForward=LatestMajor` aktibatzen du, .NET 8 baino runtime berriagoekin ere funtzionatzeko.

## 7. Proba automatikoak

```bash
bash scripts/probar.sh        # Linux: Java + .NET konpilatzen eta probatzen ditu, eta jar autonomoa
```

Windows-en: `powershell -ExecutionPolicy Bypass -File scripts\probar.ps1`.
Probek bertsioa, iturrian benetako telefonoa duen hiri-bilaketa, azenturik gabeko bilaketa,
fitxa kodez, estaldura (317) eta menu interaktiboa egiaztatzen dituzte. Ustekoren batek
huts egiten badu, script-ak kode ez-zeroarekin amaituko du eta zein den esango dizu.

### Probak huts egiten badu, zer egin?
1. Berkonpilatu hutsetik (script-ekkonpilatu aurretik `build/` ezabatzen dute).
2. Egiaztatu JDK 17+ duzula (`java -version`) eta .NET 8+ SDK-a (`dotnet --version`).
3. CSV-a editatu baduzu, egiaztatu komatxoak ez dituzula hautsi: errenkada bakoitzak
   goiburuaren koma kopuru bera izan behar du (17 zutabe).

## 8. Ohiko arazoak

| Sintoma | Balizko arrazoia / konponbidea |
|---|---|
| `UnsupportedClassVersionError` | Java zaharregia: instalatu JDK 17+ |
| «You must install or update .NET…» | .NET 8 runtimea falta da build normala exekutatzean; erabili build autonomoa (`compilar-windows.sh`) |
| «ez da datos/alcampo.csv aurkitu» | Exekutatu proiektuaren karpetatik edo eman `--csv <bide>`; release-ko `.jar`/`.exe`-ak datuak barruan daramatzate |
| Bilaketa batek ez du ezer aurkitzen | Denda hori agian oraindik ez dago OpenStreetMap/datu-basean: begiratu `--comunidades` eta gehitu errenkada CSVra (3. ariketa) |
| Windows kontsolan azentuak gaizki | Ireki PowerShell `chcp 65001` (UTF-8) exekutatu aurretik |

## 9. Kodea GitHub-en eta GitLab-en

Biltegia **GitHub**-en bizi da, **GitLab**-en bi norabideko ispilu automatikoarekin
(xehetasunak [MIRROR.md](MIRROR.md)-en). Bertsio egonkor bakoitza *release* gisa argitaratzen
da, Windows-eko `.exe`-a, Java-ko `.jar`-a, datuak eta dokumentazio hau dituen `.zip` batekin.

## 10. Lizentzia

Kodea: MIT ([LICENSE](../LICENSE)). `datos/alcampo.csv` datuak: OpenStreetMap, ODbL
(beren laguntzaileen atribuzioa; denda bakoitzaren erreferentzia `fuente` zutabean dago).
