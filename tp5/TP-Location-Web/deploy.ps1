# Construit le WAR, le copie dans Tomcat puis démarre Tomcat.
# Usage : .\deploy.ps1 -Tomcat "C:\Tools\apache-tomcat-10.1.x"
param([Parameter(Mandatory = $true)][string]$Tomcat)
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\jbr-21.0.11"
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
$env:CATALINA_HOME = $Tomcat
Set-Location $PSScriptRoot
mvn -q clean package
Copy-Item ".\target\TP-Location.war" "$Tomcat\webapps\TP-Location.war" -Force
& "$Tomcat\bin\catalina.bat" run
