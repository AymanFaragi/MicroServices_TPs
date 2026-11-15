# Génère les classes depuis le WSDL (serveur démarré) puis lance ClientMain.
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\jbr-21.0.11"
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
Set-Location $PSScriptRoot
mvn -q clean compile exec:exec
