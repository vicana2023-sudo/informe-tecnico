# Test rápido con cURL - Sistema de Informes Técnicos

Write-Host "Test API con cURL" -ForegroundColor Cyan
Write-Host ""

# Variables
$BASE_URL = "http://localhost:8080/api"
$TEST_DIR = $PSScriptRoot

# 1. Verificar API
Write-Host "[1] Verificando API..." -ForegroundColor Yellow
curl $BASE_URL/reuniones
Write-Host ""

# 2. Crear reunión
Write-Host "[2] Creando reunión..." -ForegroundColor Yellow
Write-Host "Comando:" -ForegroundColor Gray
Write-Host "curl -X POST $BASE_URL/reuniones \" -ForegroundColor DarkGray
Write-Host "  -F `"titulo=Prueba Simple`" \" -ForegroundColor DarkGray
Write-Host "  -F `"fechaReunion=2026-02-02T10:00:00`" \" -ForegroundColor DarkGray
Write-Host "  -F `"participantes=Juan Perez`" \" -ForegroundColor DarkGray
Write-Host "  -F `"imagenes=@test-image.png`" \" -ForegroundColor DarkGray
Write-Host "  -F `"transcripcion=@sample-transcripcion.txt`"" -ForegroundColor DarkGray
Write-Host ""
Write-Host "Para probar formato WEBVTT:" -ForegroundColor Cyan
Write-Host "  -F `"transcripcion=@sample-transcripcion-webvtt.txt`"" -ForegroundColor DarkGray
Write-Host ""
Write-Host "Nota: Copia y ejecuta el comando manualmente con las rutas correctas" -ForegroundColor Yellow
Write-Host "      El sistema detecta y limpia automáticamente formato WEBVTT" -ForegroundColor Yellow
Write-Host ""

# 3. Instrucciones manuales
Write-Host "[3] Para obtener una reunión:" -ForegroundColor Yellow
Write-Host "curl $BASE_URL/reuniones/{ID}" -ForegroundColor DarkGray
Write-Host ""

Write-Host "[4] Para obtener el informe:" -ForegroundColor Yellow
Write-Host "curl $BASE_URL/reuniones/{ID}/informe" -ForegroundColor DarkGray
Write-Host ""

Write-Host "Tip: Usa el script test-api.ps1 para una prueba automatizada completa" -ForegroundColor Green
