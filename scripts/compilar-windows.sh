#!/usr/bin/env bash
# Compila la versión para Windows (.NET) publicando un .exe autónomo (win-x64,
# un solo fichero, no necesita .NET instalado en el PC de Windows).
# Puede ejecutarse desde Linux o Windows:  bash scripts/compilar-windows.sh
set -euo pipefail
cd "$(dirname "$0")/.."

command -v dotnet >/dev/null || { echo "ERROR: falta dotnet (.NET SDK 8 o superior)."; exit 1; }

rm -rf build/windows
dotnet publish windows/PaginasAmarillasAlcampo/PaginasAmarillasAlcampo.csproj \
    -c Release -r win-x64 --self-contained true \
    -p:PublishSingleFile=true -p:IncludeNativeLibrariesForSelfExtract=true \
    -o build/windows

echo "OK -> build/windows/PaginasAmarillasAlcampo.exe"
echo "Ese .exe se ejecuta en Windows sin instalar nada más (la base de datos va dentro)."
