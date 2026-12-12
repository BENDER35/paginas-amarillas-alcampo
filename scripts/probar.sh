#!/usr/bin/env bash
# Prueba automática: compila ambas versiones y comprueba búsquedas reales.
# Uso:  bash scripts/probar.sh          (sale con código != 0 si algo falla)
set -u
cd "$(dirname "$0")/.."
FALLOS=0

comprueba() { # $1 = descripción, $2 = salida, $3 = texto esperado
    if [[ "$2" == *"$3"* ]]; then echo "  OK   $1";
    else echo "  FALLO $1 (esperaba encontrar: $3)"; FALLOS=$((FALLOS+1)); fi
}

echo "== Compilando versión Java (Linux) =="
bash scripts/compilar-linux.sh >/dev/null 2>&1 || { echo "ERROR compilando Java"; exit 1; }
JAR=build/paginas-amarillas-alcampo.jar

echo "== Compilando versión .NET =="
dotnet build windows/PaginasAmarillasAlcampo/PaginasAmarillasAlcampo.csproj -c Release -o build/dotnet-test >/dev/null 2>&1 \
    || { echo "ERROR compilando .NET"; exit 1; }
NET=build/dotnet-test/PaginasAmarillasAlcampo

for motor in "java -jar $JAR" "$NET"; do
    echo "-- Probando: $motor"
    comprueba "versión"            "$($motor --version 2>&1)"        "1.0.0"
    comprueba "buscar por ciudad"  "$($motor --ciudad Granada 2>&1)" "+34 958 15 93 39"
    comprueba "sin acentos"        "$($motor --buscar jerez 2>&1)"   "Jerez de la Frontera"
    comprueba "detalle por código" "$($motor --id ACT-002 2>&1)"     "Persona/cargo de referencia"
    comprueba "cobertura"          "$($motor --comunidades 2>&1)"    "317 tiendas"
    comprueba "interactivo"        "$(printf '6\n0\n' | $motor 2>&1)" "Cobertura por comunidad"
done

echo "== Probando el .jar con la base de datos incrustada (desde otra carpeta) =="
comprueba "jar autónomo" "$((cd /tmp && java -jar "$OLDPWD/$JAR" --buscar Sevilla) 2>&1)" "Sevilla"

echo "== Probando exportación CSV =="
SALIDA=$(mktemp /tmp/opencode/exp.XXXXXX.csv 2>/dev/null || mktemp)
java -jar "$JAR" --comunidad Andalucia --exportar "$SALIDA" >/dev/null 2>&1
FILAS=$(($(wc -l < "$SALIDA") - 1))
if [[ "$FILAS" -eq 10 ]]; then echo "  OK   exportar (10 tiendas de Andalucía)"; else echo "  FALLO exportar ($FILAS filas)"; FALLOS=$((FALLOS+1)); fi
rm -f "$SALIDA"

if [[ "$FALLOS" -eq 0 ]]; then echo; echo "RESULTADO: TODAS LAS PRUEBAS SUPERADAS ✔"; exit 0;
else echo; echo "RESULTADO: $FALLOS PRUEBA(S) FALLIDA(S) ✘"; exit 1; fi
