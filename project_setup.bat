@echo off
setlocal

cd /d "%~dp0"

set "JDOM=lib\jdom-2.0.6.1.jar"

if not exist "%JDOM%" (
    echo Erreur : %JDOM% introuvable.
    exit /b 1
)

where javac >nul 2>nul
if errorlevel 1 (
    echo Erreur : javac introuvable. Installez un JDK et ajoutez-le au PATH.
    exit /b 1
)

where jar >nul 2>nul
if errorlevel 1 (
    echo Erreur : jar introuvable. Installez un JDK et ajoutez-le au PATH.
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo Erreur : java introuvable. Installez un JDK et ajoutez-le au PATH.
    exit /b 1
)

if exist "lib\compile.list" del /q "lib\compile.list"
for /r "application" %%F in (*.java) do echo "%%F">>"lib\compile.list"

if exist "class" rmdir /s /q "class"
mkdir "class"

javac -cp "%JDOM%" -d "class" @"lib\compile.list"
if errorlevel 1 exit /b 1

echo Compilation terminee.

pushd "class"
jar xf "..\%JDOM%"
if errorlevel 1 (
    popd
    exit /b 1
)

if exist "META-INF\MANIFEST.MF" del /q "META-INF\MANIFEST.MF"
for %%F in (META-INF\*.SF META-INF\*.RSA META-INF\*.DSA META-INF\*.EC) do if exist "%%F" del /q "%%F"
popd

jar cfe "ProjetUML.jar" application.Controleur -C "class" .
if errorlevel 1 exit /b 1

echo Creation de ProjetUML.jar terminee.
java -jar "ProjetUML.jar"
