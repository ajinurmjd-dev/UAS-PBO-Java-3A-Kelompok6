@echo off
setlocal
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
if errorlevel 1 (
    echo [ERROR] Gagal menyiapkan folder bin. Pastikan tidak ada proses Java lain yang berjalan.
    pause
    exit /b 1
)

set "JAVAC_CMD=javac"
set "JAVA_CMD=java"
if exist "C:\Program Files\Java\jdk-25.0.2\bin\javac.exe" if exist "C:\Program Files\Java\jdk-25.0.2\bin\java.exe" (
    set "JAVAC_CMD=C:\Program Files\Java\jdk-25.0.2\bin\javac.exe"
    set "JAVA_CMD=C:\Program Files\Java\jdk-25.0.2\bin\java.exe"
)
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" if exist "%JAVA_HOME%\bin\java.exe" (
        set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    )
)

"%JAVAC_CMD%" -encoding UTF-8 -cp "lib/*" -d bin src\com\ecopoint\dbs\*.java src\com\ecopoint\dbs\model\*.java src\com\ecopoint\dbs\util\*.java src\com\ecopoint\dbs\dao\*.java src\com\ecopoint\dbs\ui\*.java
if errorlevel 1 (
    echo [ERROR] Kompilasi gagal.
    pause
    exit /b 1
)
"%JAVA_CMD%" -cp "bin;lib/*" com.ecopoint.dbs.EcoPointApp
if errorlevel 1 (
    echo [ERROR] Aplikasi berhenti dengan error.
    pause
    exit /b 1
)
