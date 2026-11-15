# Lance le serveur (ServeurMain par défaut, ou la classe passée en paramètre).
param([string]$Main = "ma.ensakh.location.ServeurMain")
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\jbr-21.0.11"
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
Set-Location $PSScriptRoot
mvn -q compile exec:exec "-Dexec.mainClass=$Main"
