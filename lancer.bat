@echo off
setlocal
cd /d "%~dp0"
echo ===== TransGabon Express =====

where javac >nul 2>nul
if errorlevel 1 (
  echo ERREUR : le JDK Java 17 ou plus n'est pas installe ou pas dans le PATH.
  echo Solution : ouvrez ce dossier dans VS Code, Eclipse ou IntelliJ et lancez BilletterieApplication.
  goto fin
)

where mvn >nul 2>nul
if not errorlevel 1 (
  set "MVN=mvn"
  goto run
)

set "MVN=%~dp0.maven\apache-maven-3.9.9\bin\mvn.cmd"
if exist "%MVN%" goto run

echo Maven est absent : telechargement automatique, une seule fois, Internet requis...
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest 'https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip' -OutFile 'maven.zip'; Expand-Archive 'maven.zip' -DestinationPath '.maven' -Force; Remove-Item 'maven.zip'"
if not exist "%MVN%" (
  echo ERREUR : impossible de telecharger Maven.
  echo Solution : ouvrez ce dossier dans VS Code, Eclipse ou IntelliJ et lancez BilletterieApplication.
  goto fin
)

:run
echo Demarrage... Quand "Started BilletterieApplication" apparait, ouvrez http://localhost:8080
call "%MVN%" spring-boot:run

:fin
pause
