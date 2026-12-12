@echo off
rem Lanzador Windows para Páginas Amarillas de los Alcampo de España (delega en el .ps1 de esta carpeta)
setlocal
powershell -ExecutionPolicy Bypass -File "%~dp0paginas-amarillas-alcampo.ps1" %*
exit /b %ERRORLEVEL%
