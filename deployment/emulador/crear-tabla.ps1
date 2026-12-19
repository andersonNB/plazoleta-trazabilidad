# Crea la tabla DynamoDB de la HU-17 en aws-emulator.
# Antes ejecuta iniciar.ps1 de plazoleta-mensajeria: levanta el emulador (y lo borra todo al reiniciarlo).
param([string]$Carpeta = "$env:USERPROFILE\.aws\emulator", [int]$Puerto = 9297)

function Assert-Ok($paso) { if ($LASTEXITCODE -ne 0) { Write-Host "Fallo: $paso"; exit 1 } }

# Apunta la AWS CLI al emulador solo dentro de este script. Nunca usa tus credenciales reales.
$env:AWS_ENDPOINT_URL = "https://127.0.0.1:$Puerto"
$env:AWS_SHARED_CREDENTIALS_FILE = "$Carpeta\9297\emulator_credentials"
$env:AWS_CONFIG_FILE = "$Carpeta\9297\config"
$env:AWS_CA_BUNDLE = "$Carpeta\9297\ca.pem"
$env:AWS_REGION = 'us-east-1'
$env:AWS_PAGER = ''
Remove-Item Env:AWS_ACCESS_KEY_ID, Env:AWS_SECRET_ACCESS_KEY, Env:AWS_SESSION_TOKEN, Env:AWS_PROFILE -ErrorAction SilentlyContinue

$tabla = 'trazabilidad'
aws dynamodb describe-table --table-name $tabla 2>$null | Out-Null
if ($LASTEXITCODE -eq 0) { Write-Host "La tabla $tabla ya existe."; exit 0 }

# Clave: idPedido (particion) + id (orden: fecha#uuid). Indice por_restaurante para la HU-18.
$indice = 'IndexName=por_restaurante,KeySchema=[{AttributeName=idRestaurante,KeyType=HASH},{AttributeName=id,KeyType=RANGE}],Projection={ProjectionType=ALL}'
aws dynamodb create-table --table-name $tabla --billing-mode PAY_PER_REQUEST `
    --attribute-definitions AttributeName=idPedido,AttributeType=N AttributeName=id,AttributeType=S AttributeName=idRestaurante,AttributeType=N `
    --key-schema AttributeName=idPedido,KeyType=HASH AttributeName=id,KeyType=RANGE `
    --global-secondary-indexes $indice | Out-Null
Assert-Ok 'crear la tabla'

foreach ($i in 1..20) {
    if ((aws dynamodb describe-table --table-name $tabla --query Table.TableStatus --output text) -eq 'ACTIVE') {
        Write-Host "Tabla $tabla lista."; exit 0
    }
    Start-Sleep -Seconds 1
}
Write-Host 'La tabla no quedo activa'; exit 1