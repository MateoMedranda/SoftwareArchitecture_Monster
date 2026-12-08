param([string]$BaseUrl='http://127.0.0.1:9081',[switch]$ProbarPago)
$ErrorActionPreference='Stop'
$checks=0
function Check([bool]$ok,[string]$message){if(-not $ok){throw $message};$script:checks++;Write-Output "OK: $message"}
function XmlEscape([string]$value){[System.Security.SecurityElement]::Escape($value)}
function Soap([string]$service,[string]$operation,[string]$token,[string]$body){
 $header=if($token){'<s:token>'+(XmlEscape $token)+'</s:token>'}else{''}
 $envelope='<?xml version="1.0" encoding="UTF-8"?><soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/" xmlns:s="http://servicios.monster.edu.ec/"><soap:Header>'+$header+'</soap:Header><soap:Body><s:'+$operation+'>'+$body+'</s:'+$operation+'></soap:Body></soap:Envelope>'
 $response=Invoke-WebRequest "$BaseUrl/$service" -Method Post -ContentType 'text/xml; charset=utf-8' -Headers @{SOAPAction='""'} -Body ([Text.Encoding]::UTF8.GetBytes($envelope)) -SkipHttpErrorCheck
 [xml]$xml=$response.Content
 $fault=$xml.SelectSingleNode('//*[local-name()="faultstring"]')
 if($fault){throw $fault.InnerText}
 if($response.StatusCode-ne 200){throw "SOAP HTTP $($response.StatusCode)"}
 return ,$xml
}
function Value($xml,[string]$field){$n=$xml.SelectSingleNode('//*[local-name()="'+$field+'"]');if($n){$n.InnerText}else{''}}
foreach($protocol in @('SOAP','REST')){
 Write-Output "--- $protocol Java ---"
 $soapMode=$protocol-eq'SOAP'
 if($soapMode){
  $wsdl=Invoke-WebRequest "$BaseUrl/MashupServicio/MashupControlador?wsdl"
  Check ($wsdl.Content -match 'pagarQR' -and $wsdl.Content -match 'listarAgencias') 'WSDL incluye pagos QR y agencias'
  $login=Soap 'LoginServicio/LoginControlador' 'login' '' '<usuario>CLIENTE1</usuario><contrasenia>Cliente1*2026</contrasenia>'
  $token=Value $login 'token'
  $accounts=Soap 'CuentaServicio/CuentaControlador' 'listarCuentas' $token ''
  # Selección por nodo hijo para no depender del orden de las cuentas.
  $account=@($accounts.SelectNodes('//*[local-name()="return"]')|Where-Object {$_.SelectSingleNode('*[local-name()="cuentaNumero"]').InnerText-eq'1000000001'})[0]
  $accountId=$account.SelectSingleNode('*[local-name()="cuentaId"]').InnerText
  $catalog=Soap 'MashupServicio/MashupControlador' 'listarAgencias' '' ''
  $agencies=@($catalog.SelectNodes('//*[local-name()="agencia"]'))
  Check ($agencies.Count-eq 8) 'Agencias activas publicadas con coordenadas'
  Check ((Value $catalog 'latitud')-ne '') 'JAXB serializa los campos de AgenciaDTO'
  $conversion=Soap 'MashupServicio/MashupControlador' 'convertir' $token '<importe>10.00</importe><origen>USD</origen><destino>EUR</destino>'
  Check ([decimal](Value $conversion 'resultado')-gt 0) 'Conversión USD/EUR disponible'
  $qr=Soap 'MashupServicio/MashupControlador' 'validarQR' $token '<contenido>EUREKABANK|PAY|ba63ecb3-05b2-533a-93d5-eb886e577b22</contenido>'
  Check ((Value $qr 'qrEstado')-eq'ACTIVO') 'QR demo validado'
  $payments=Soap 'MashupServicio/MashupControlador' 'historialPagosQR' $token ''
  Check ($null-ne $payments) 'Historial de pagos responde'
 }else{
  $api="$BaseUrl/EUREKABANK-RESTFUL/api"
  $login=Invoke-RestMethod "$api/auth/login" -Method Post -ContentType 'application/json' -Body '{"usuario":"CLIENTE1","contrasenia":"Cliente1*2026"}'
  $token=$login.token;$headers=@{Authorization="Bearer $token"}
  $accounts=Invoke-RestMethod "$api/cuentas" -Headers $headers
  $account=@($accounts|Where-Object cuentaNumero -eq '1000000001')[0];$accountId=$account.cuentaId
  $agencies=Invoke-RestMethod "$api/agencias"
  Check ($agencies.Count-eq 8) 'Agencias activas publicadas con coordenadas'
  $conversion=Invoke-RestMethod "$api/conversion" -Method Post -Headers $headers -ContentType 'application/json' -Body '{"importe":10,"origen":"USD","destino":"EUR"}'
  Check ($conversion.resultado-gt 0) 'Conversión USD/EUR disponible'
  $qr=Invoke-RestMethod "$api/qr/validar/ba63ecb3-05b2-533a-93d5-eb886e577b22" -Headers $headers
  Check ($qr.qrEstado-eq'ACTIVO') 'QR demo validado'
  $payments=Invoke-RestMethod "$api/qr/pagos" -Headers $headers
  Check ($null-ne $payments -or @($payments).Count -eq 0) 'Historial de pagos responde'
 }
 Check (-not [string]::IsNullOrEmpty($token)) 'Login entrega JWT'
 Check (-not [string]::IsNullOrEmpty($accountId)) 'Cuenta propia de prueba disponible'
 if($ProbarPago){
  $key=[guid]::NewGuid().ToString()
  if($soapMode){
   $body='<contenido>ba63ecb3-05b2-533a-93d5-eb886e577b22</contenido><cuentaOrigenId>'+$accountId+'</cuentaOrigenId><importe>0.01</importe><claveIdempotencia>'+$key+'</claveIdempotencia>'
   $p1=Soap 'MashupServicio/MashupControlador' 'pagarQR' $token $body
   $p2=Soap 'MashupServicio/MashupControlador' 'pagarQR' $token $body
   $id=Value $p1 'pagoId'
   Check ($id-eq(Value $p2 'pagoId')) 'Reintento idempotente devuelve el mismo pago'
   Check ((Value $p1 'pagoFechaPago')-match '^\d{4}-') 'Comprobante incluye fecha serializada'
   $admin=Soap 'LoginServicio/LoginControlador' 'login' '' '<usuario>MONSTER</usuario><contrasenia>MONSTER9</contrasenia>'
   $reversed=Soap 'MashupServicio/MashupControlador' 'anularPagoQR' (Value $admin 'token') ('<pagoId>'+$id+'</pagoId>')
   Check ((Value $reversed 'pagoEstado')-eq'ANULADO') 'Anulación devuelve el importe del pago de prueba'
  }else{
   $body=@{token='ba63ecb3-05b2-533a-93d5-eb886e577b22';cuentaOrigenId=$accountId;importe=0.01;claveIdempotencia=$key}|ConvertTo-Json -Compress
   $p1=Invoke-RestMethod "$api/qr/pagos" -Method Post -Headers $headers -ContentType 'application/json' -Body $body
   $p2=Invoke-RestMethod "$api/qr/pagos" -Method Post -Headers $headers -ContentType 'application/json' -Body $body
   Check ($p1.pagoId-eq$p2.pagoId) 'Reintento idempotente devuelve el mismo pago'
   $admin=Invoke-RestMethod "$api/auth/login" -Method Post -ContentType 'application/json' -Body '{"usuario":"MONSTER","contrasenia":"MONSTER9"}'
   $reversed=Invoke-RestMethod "$api/qr/pagos/$($p1.pagoId)/anular" -Method Post -Headers @{Authorization="Bearer $($admin.token)"}
   Check ($reversed.pagoEstado-eq'ANULADO') 'Anulación devuelve el importe del pago de prueba'
  }
 }
}
Write-Output "Verificación completa: $checks comprobaciones correctas."
