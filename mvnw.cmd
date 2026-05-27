@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.2.0
@REM ----------------------------------------------------------------------------

@echo off

@setlocal

set ERROR_CODE=0

@REM Decide how to startup depending on the version of windows
if "%OS%"=="Windows_NT" goto winNT

@REM This is for Win9x; use plain DOS
"%~dp0\.mvn\wrapper\maven-wrapper.cmd" %*
goto end

:winNT
@setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%

@REM Find Java executable
if defined JAVA_HOME (
  set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
  set "JAVA_EXE=java.exe"
)
if not exist "%JAVA_EXE%" (
  if not defined JAVA_HOME echo Error: JAVA_HOME not set and java.exe not in PATH. && goto error
)

set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_PROPS=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties"

@REM Download wrapper jar if missing
if not exist "%WRAPPER_JAR%" (
  echo Downloading Maven wrapper...
  for /f "tokens=2 delims==" %%a in ('findstr "wrapperUrl" "%WRAPPER_PROPS%"') do set "WRAPPER_URL=%%a"
  if "%WRAPPER_URL%"=="" set "WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"
  powershell -Command "Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%'"
  if errorlevel 1 (
    echo Failed to download Maven wrapper jar
    goto error
  )
)

"%JAVA_EXE%" -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" org.apache.maven.wrapper.MavenWrapperMain %*
if errorlevel 1 goto error
goto end

:error
set ERROR_CODE=1

:end
@endlocal
exit /b %ERROR_CODE%
