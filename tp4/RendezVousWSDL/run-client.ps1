# Lance le client Java (le serveur doit être démarré).
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
Set-Location $PSScriptRoot
mvn -q compile exec:java@client
