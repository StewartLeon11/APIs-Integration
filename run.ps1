# Arranca la API en http://localhost:8080
# -Djavax.net.ssl.trustStoreType=Windows-ROOT hace que Java use los certificados de Windows
# (necesario si hay un proxy/antivirus que inspecciona HTTPS; si no, no hace daño).
$env:JAVA_TOOL_OPTIONS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
Set-Location $PSScriptRoot
mvn spring-boot:run
