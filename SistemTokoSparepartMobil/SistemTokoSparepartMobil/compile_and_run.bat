@echo off
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "lib/*" -d bin src/com/sparepart/config/*.java src/com/sparepart/model/*.java src/com/sparepart/controller/*.java src/com/sparepart/view/*.java src/com/sparepart/main/*.java
if %errorlevel% neq 0 (
    echo Kompilasi gagal! Pastikan JDK terpasang dan mysql-connector-j berada di folder lib.
    pause
    exit /b %errorlevel%
)
java -cp "bin;lib/*" com.sparepart.main.MainApp
pause
