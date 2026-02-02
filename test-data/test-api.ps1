# Script de prueba completo para el API REST
# Sistema de Informes Técnicos - MINCETUR

Write-Host "═══════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  Test API - Sistema de Informes Técnicos" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

$BASE_URL = "http://localhost:8080/api"

# Verificar que la API está disponible
Write-Host "[1/5] Verificando disponibilidad del API..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$BASE_URL/reuniones" -Method Get
    Write-Host "✓ API disponible" -ForegroundColor Green
} catch {
    Write-Host "✗ API no disponible. Asegúrate de que la aplicación esté corriendo." -ForegroundColor Red
    Write-Host "  Ejecuta: .\gradlew.bat bootRun" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# Preparar datos de prueba
Write-Host "[2/5] Preparando datos de prueba..." -ForegroundColor Yellow

# Verificar que existe el archivo de transcripción
$transcripcionPath = "$PSScriptRoot\sample-transcripcion.txt"
if (-not (Test-Path $transcripcionPath)) {
    Write-Host "✗ No se encontró: sample-transcripcion.txt" -ForegroundColor Red
    exit 1
}

# Crear imagen de prueba (1x1 PNG base64)
$imagenPrueba = "$PSScriptRoot\test-image.png"
if (-not (Test-Path $imagenPrueba)) {
    Write-Host "  Creando imagen de prueba..." -ForegroundColor Gray
    # PNG 1x1 pixel transparente en base64
    $pngBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="
    [System.IO.File]::WriteAllBytes($imagenPrueba, [System.Convert]::FromBase64String($pngBase64))
}

Write-Host "✓ Archivos de prueba listos" -ForegroundColor Green
Write-Host ""

# Crear nueva reunión
Write-Host "[3/5] Creando nueva reunión..." -ForegroundColor Yellow

$boundary = [System.Guid]::NewGuid().ToString()
$LF = "`r`n"

$bodyLines = (
    "--$boundary",
    "Content-Disposition: form-data; name=`"titulo`"$LF",
    "Prueba Automatica - Sistema Gestion Documental",
    "--$boundary",
    "Content-Disposition: form-data; name=`"fechaReunion`"$LF",
    "2026-02-02T10:00:00",
    "--$boundary",
    "Content-Disposition: form-data; name=`"participantes`"$LF",
    "Juan Perez",
    "--$boundary",
    "Content-Disposition: form-data; name=`"participantes`"$LF",
    "Maria Lopez",
    "--$boundary",
    "Content-Disposition: form-data; name=`"participantes`"$LF",
    "Carlos Ramirez",
    "--$boundary",
    "Content-Disposition: form-data; name=`"imagenes`"; filename=`"test-image.png`"",
    "Content-Type: image/png$LF",
    [System.IO.File]::ReadAllText($imagenPrueba),
    "--$boundary",
    "Content-Disposition: form-data; name=`"transcripcion`"; filename=`"sample-transcripcion.txt`"",
    "Content-Type: text/plain$LF",
    [System.IO.File]::ReadAllText($transcripcionPath, [System.Text.Encoding]::UTF8),
    "--$boundary--$LF"
) -join $LF

try {
    $response = Invoke-RestMethod -Uri "$BASE_URL/reuniones" `
        -Method Post `
        -ContentType "multipart/form-data; boundary=$boundary" `
        -Body $bodyLines

    $reunionId = $response.id
    Write-Host "✓ Reunión creada exitosamente" -ForegroundColor Green
    Write-Host "  ID: $reunionId" -ForegroundColor Gray
    Write-Host "  Estado: $($response.estado)" -ForegroundColor Gray
    Write-Host "  Imágenes: $($response.cantidadImagenes)" -ForegroundColor Gray
    Write-Host "  Tiene análisis: $($response.tieneAnalisis)" -ForegroundColor Gray
    Write-Host "  Tiene informe: $($response.tieneInforme)" -ForegroundColor Gray
} catch {
    Write-Host "✗ Error creando reunión" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}

Write-Host ""

# Obtener reunión
Write-Host "[4/5] Consultando reunión creada..." -ForegroundColor Yellow

try {
    $reunion = Invoke-RestMethod -Uri "$BASE_URL/reuniones/$reunionId" -Method Get
    Write-Host "✓ Reunión obtenida correctamente" -ForegroundColor Green
    Write-Host "  Título: $($reunion.titulo)" -ForegroundColor Gray
    Write-Host "  Participantes: $($reunion.participantes -join ', ')" -ForegroundColor Gray
} catch {
    Write-Host "✗ Error consultando reunión" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Obtener informe
Write-Host "[5/5] Obteniendo informe generado..." -ForegroundColor Yellow

try {
    $informe = Invoke-RestMethod -Uri "$BASE_URL/reuniones/$reunionId/informe" -Method Get
    Write-Host "✓ Informe generado correctamente" -ForegroundColor Green
    Write-Host ""
    Write-Host "─────────────────────────────────────────────────────────" -ForegroundColor Cyan
    Write-Host "  RESUMEN DEL INFORME" -ForegroundColor Cyan
    Write-Host "─────────────────────────────────────────────────────────" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Hallazgos encontrados: $($informe.hallazgos.Count)" -ForegroundColor White
    foreach ($hallazgo in $informe.hallazgos) {
        Write-Host "  • $($hallazgo.descripcion)" -ForegroundColor Gray
        Write-Host "    Certeza: $($hallazgo.certeza) | Categoría: $($hallazgo.categoria)" -ForegroundColor DarkGray
    }
    Write-Host ""
    Write-Host "Acuerdos identificados: $($informe.acuerdos.Count)" -ForegroundColor White
    foreach ($acuerdo in $informe.acuerdos) {
        Write-Host "  • $($acuerdo.descripcion)" -ForegroundColor Gray
        if ($acuerdo.responsable) {
            Write-Host "    Responsable: $($acuerdo.responsable)" -ForegroundColor DarkGray
        }
        if ($acuerdo.fechaCompromiso) {
            Write-Host "    Fecha: $($acuerdo.fechaCompromiso)" -ForegroundColor DarkGray
        }
    }
    Write-Host ""
    Write-Host "Compromisos: $($informe.compromisos.Count)" -ForegroundColor White
    Write-Host "Recomendaciones: $($informe.recomendaciones.Count)" -ForegroundColor White
    Write-Host ""
    Write-Host "─────────────────────────────────────────────────────────" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Contenido completo del informe:" -ForegroundColor Yellow
    Write-Host ""
    Write-Host $informe.contenido -ForegroundColor White
    Write-Host ""
} catch {
    Write-Host "✗ Error obteniendo informe" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
}

Write-Host ""
Write-Host "═══════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  ✓ TEST COMPLETADO EXITOSAMENTE" -ForegroundColor Green
Write-Host "═══════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""
Write-Host "Próximos pasos:" -ForegroundColor Yellow
Write-Host "  1. Revisar el informe generado arriba" -ForegroundColor Gray
Write-Host "  2. Verificar los datos en Firebase Console" -ForegroundColor Gray
Write-Host "  3. Consultar logs de la aplicación" -ForegroundColor Gray
Write-Host ""
Write-Host "ID de la reunión: $reunionId" -ForegroundColor Cyan
Write-Host ""
