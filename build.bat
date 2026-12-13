@echo off
rem Compiles the project into the "out" folder (needs JDK 8 or newer).
if exist out rmdir /s /q out
mkdir out
javac -d out src\app\*.java src\model\*.java src\ds\*.java src\db\*.java src\service\*.java src\util\*.java test\*.java
if errorlevel 1 (
    echo Compile failed.
    exit /b 1
)
echo Compiled to .\out
