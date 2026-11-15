# Démarre le serveur SOAP (http://localhost:8081/rendezvous).
# Le trustStore Windows évite l'erreur "PKIX path building failed" de Maven
# sur les postes dont l'antivirus ou le proxy intercepte HTTPS.
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
Set-Location $PSScriptRoot
mvn -q compile exec:java@server
