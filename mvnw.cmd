@echo off
rem Maven Wrapper Batch Script

set SCRIPT_DIR=%~dp0
set MAVEN_VERSION=3.9.6
set MAVEN_WRAPPER_JAR=%SCRIPT_DIR%.mvn\wrapper\maven-wrapper.jar
set MAVEN_WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/%MAVEN_VERSION%/maven-wrapper-%MAVEN_VERSION%.jar

if not exist "%MAVEN_WRAPPER_JAR%" (
    echo Downloading Maven wrapper...
    mkdir "%SCRIPT_DIR%.mvn\wrapper" 2>nul
    curl -fsSL "%MAVEN_WRAPPER_URL%" -o "%MAVEN_WRAPPER_JAR%"
    if errorlevel 1 (
        echo Failed to download Maven wrapper
        exit /b 1
    )
)

java -jar "%MAVEN_WRAPPER_JAR%" %*