# Pruebas manuales automatizadas contra el servidor LOCAL ya iniciado.
# No modifica datos existentes; crea una cuenta ficticia nueva cada vez.
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
$sufijo = [guid]::NewGuid().ToString('N').Substring(0,12)
$email = "neko-$sufijo@example.org"
$nombre = "neko_$sufijo"
$pass = 'PruebaNeko123!'

function Llamar($metodo, $ruta, $datos = $null, $cabeceras = @{}) {
    $parametros = @{Uri = "$base$ruta"; Method = $metodo; Headers = $cabeceras; UseBasicParsing = $true}
    if ($null -ne $datos) {
        $parametros.ContentType = 'application/json; charset=utf-8'
        $parametros.Body = [Text.Encoding]::UTF8.GetBytes(($datos | ConvertTo-Json -Compress))
    }
    try {
        $r = Invoke-WebRequest @parametros
        return @{Codigo = [int]$r.StatusCode; Cuerpo = $r.Content}
    } catch {
        if ($null -eq $_.Exception.Response) { throw }
        return @{Codigo = [int]$_.Exception.Response.StatusCode; Cuerpo = $_.ErrorDetails.Message}
    }
}
function Comprobar($nombrePrueba, $respuesta, $esperado) {
    if ($respuesta.Codigo -ne $esperado) {
        throw "$nombrePrueba`: esperado $esperado, recibido $($respuesta.Codigo)"
    }
    Write-Host "OK $nombrePrueba`: HTTP $esperado"
}
$datos = @{email=$email; nombreUsuario=$nombre; contrasena=$pass; fechaNacimiento='2000-01-01'}
Comprobar 'Salud' (Llamar GET '/health') 200
$r = Llamar POST '/auth/registro' $datos
Comprobar 'Registro valido' $r 201
$creado = $r.Cuerpo | ConvertFrom-Json
if (-not $creado.id -or $creado.nombreUsuario -ne $nombre) { throw 'Respuesta de registro inesperada' }
Comprobar 'Duplicado' (Llamar POST '/auth/registro' $datos) 409
$menor = @{email="menor-$sufijo@example.org"; nombreUsuario="menor_$sufijo"; contrasena=$pass; fechaNacimiento=(Get-Date).AddYears(-10).ToString('yyyy-MM-dd')}
Comprobar 'Menor de 14' (Llamar POST '/auth/registro' $menor) 400
Comprobar 'Campos vacios' (Llamar POST '/auth/registro' @{}) 400
$login = Llamar POST '/auth/login' @{email=$email; contrasena=$pass}
Comprobar 'Login valido' $login 200
$token = ($login.Cuerpo | ConvertFrom-Json).token
if (-not $token -or $token.Split('.').Count -ne 3) { throw 'No se recibio un JWT de tres partes' }
Comprobar 'Login incorrecto' (Llamar POST '/auth/login' @{email=$email; contrasena='incorrecta'}) 401
Comprobar 'Ruta privada sin token' (Llamar GET '/mascota') 401
Comprobar 'Ruta privada token invalido' (Llamar GET '/mascota' $null @{Authorization='Bearer invalido'}) 401
Write-Host "Cuenta de prueba creada: $email (ID $($creado.id))"
Write-Host 'No se imprime el token. Comprueba en MySQL usuario y mascota.'
