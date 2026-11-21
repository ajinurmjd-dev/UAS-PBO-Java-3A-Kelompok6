@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
"C:\Program Files\Java\jdk-25.0.2\bin\javac.exe" -encoding UTF-8 -d bin src\com\ecopoint\dbs\*.java src\com\ecopoint\dbs\model\*.java src\com\ecopoint\dbs\util\*.java src\com\ecopoint\dbs\dao\*.java src\com\ecopoint\dbs\ui\*.java
if errorlevel 1 (
    echo [ERROR] Kompilasi gagal.
    pause
    exit /b 1
)
"C:\Program Files\Java\jdk-25.0.2\bin\java.exe" -cp bin com.ecopoint.dbs.EcoPointApp
