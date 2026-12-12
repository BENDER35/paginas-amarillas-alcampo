#!/usr/bin/env bash
# Compila la versión para Linux (Java) y genera build/paginas-amarillas-alcampo.jar
# con la base de datos (datos/alcampo.csv) incrustada en el .jar.
set -euo pipefail
cd "$(dirname "$0")/.."

command -v javac >/dev/null || { echo "ERROR: falta javac (instala un JDK 17 o superior)."; exit 1; }
command -v jar   >/dev/null || { echo "ERROR: falta la herramienta jar del JDK."; exit 1; }

rm -rf build/java
mkdir -p build/java build
javac -encoding UTF-8 -d build/java linux/PaginasAmarillasAlcampo.java
jar --create --file build/paginas-amarillas-alcampo.jar \
    --main-class PaginasAmarillasAlcampo \
    -C build/java . -C datos alcampo.csv

echo "OK -> build/paginas-amarillas-alcampo.jar"
echo "Prueba: java -jar build/paginas-amarillas-alcampo.jar --ciudad Granada"
