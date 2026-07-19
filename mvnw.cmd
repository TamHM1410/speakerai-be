@echo off
setlocal
set "PROJECT_ROOT=%~dp0"
set "MAVEN_CMD=%PROJECT_ROOT%.tools\apache-maven-3.9.16\bin\mvn.cmd"
set "MAVEN_REPO=%PROJECT_ROOT%.tools\m2"

if not exist "%MAVEN_CMD%" (
  echo Maven portable was not found at "%MAVEN_CMD%".
  echo Install Apache Maven 3.9.16 into .tools before running this script.
  exit /b 1
)

call "%MAVEN_CMD%" "-Dmaven.repo.local=%MAVEN_REPO%" %*
exit /b %ERRORLEVEL%
