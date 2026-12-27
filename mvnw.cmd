@echo off
setlocal enabledelayedexpansion

set "MAVEN_VERSION=3.9.16"
set "M2_WRAPPER_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%"
set "MVN_CMD="

if exist "%M2_WRAPPER_HOME%" (
    for /d %%D in ("%M2_WRAPPER_HOME%\*") do (
        if exist "%%D\bin\mvn.cmd" (
            set "MVN_CMD=%%D\bin\mvn.cmd"
        )
    )
)

if defined MVN_CMD (
    call "%MVN_CMD%" %*
    exit /b !ERRORLEVEL!
)

set "DIST_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip"
for /f "usebackq delims=" %%P in (`powershell -NoProfile -ExecutionPolicy Bypass -Command "$props = Get-Content -Raw '%~dp0.mvn\wrapper\maven-wrapper.properties'; if ($props -match 'distributionUrl=(.+)') { $Matches[1].Trim() } else { '%DIST_URL%' }"`) do set "DIST_URL=%%P"

set "TARGET_DIR=%M2_WRAPPER_HOME%\default"
set "ZIP_FILE=%TEMP%\apache-maven-%MAVEN_VERSION%-bin.zip"

echo Downloading Apache Maven %MAVEN_VERSION% from %DIST_URL%...
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; New-Item -ItemType Directory -Force -Path '%TARGET_DIR%' | Out-Null; Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%ZIP_FILE%'; Expand-Archive -Path '%ZIP_FILE%' -DestinationPath '%TARGET_DIR%' -Force; Remove-Item '%ZIP_FILE%' -Force"
if errorlevel 1 exit /b 1

for /d %%D in ("%TARGET_DIR%\*") do (
    if exist "%%D\bin\mvn.cmd" (
        call "%%D\bin\mvn.cmd" %*
        exit /b !ERRORLEVEL!
    )
)

echo ERROR: Could not locate mvn.cmd under %TARGET_DIR% >&2
exit /b 1
