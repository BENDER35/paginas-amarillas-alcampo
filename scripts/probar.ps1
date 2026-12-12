# Prueba automática para Windows (PowerShell):
#   powershell -ExecutionPolicy Bypass -File scripts\probar.ps1
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
$fallos = 0
function Comprueba($desc, $salida, $esperado) {
    if ($salida -like "*$esperado*") { "  OK   $desc" }
    else { "  FALLO $desc (esperaba: $esperado)"; $script:fallos++ }
}

"== Compilando versión .NET (Windows) =="
dotnet publish windows\PaginasAmarillasAlcampo\PaginasAmarillasAlcampo.csproj `
    -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true -o build\windows | Out-Null
$exe = 'build\windows\PaginasAmarillasAlcampo.exe'

Comprueba 'versión'            (& $exe --version)                 '1.0.0'
Comprueba 'buscar por ciudad'  (& $exe --ciudad Granada)         '+34 958 15 93 39'
Comprueba 'sin acentos'        (& $exe --buscar jerez)           'Jerez de la Frontera'
Comprueba 'detalle por código' (& $exe --id ACT-002)             'Persona/cargo de referencia'
Comprueba 'cobertura'          (& $exe --comunidades)            '317 tiendas'
Comprueba 'interactivo'        (('6','0' | & $exe) -join "`n")    'Cobertura por comunidad'

if ($fallos -eq 0) { "`nRESULTADO: TODAS LAS PRUEBAS SUPERADAS ✔"; exit 0 }
else { "`nRESULTADO: $fallos PRUEBA(S) FALLIDA(S) ✘"; exit 1 }
