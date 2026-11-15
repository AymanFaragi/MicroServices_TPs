# Démarre l'API sur http://localhost:8080 (Swagger : /swagger-ui.html).
# JAVA_HOME : un JDK 17 ou 21 ; à adapter au poste (ici le JDK 21 d'IntelliJ).
# Le trustStore Windows évite l'erreur Maven "PKIX path building failed".
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = "$env:USERPROFILE\.jdks\jbr-21.0.11" }
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
Set-Location $PSScriptRoot
mvn -q spring-boot:run
