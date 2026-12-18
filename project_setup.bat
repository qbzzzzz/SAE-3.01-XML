@echo off
rem Compilation et lancement sous Windows (meme chose que project_setup.sh)
cd /d "%~dp0"

set JDOM=lib\jdom-2.0.6.1.jar

if not exist "%JDOM%" (
	echo Erreur : %JDOM% introuvable.
	exit /b 1
)

rem Liste des fichiers Java
dir /s /b application\*.java > lib\compile.list

rem Compilation
if exist class rmdir /s /q class
mkdir class

javac -encoding UTF-8 -cp "%JDOM%" -d class @lib\compile.list
if errorlevel 1 exit /b 1

rem Manuel d'utilisation (affiche par le menu Aide)
xcopy /e /i /q application\ihm\aide class\application\ihm\aide

echo Compilation terminee.

rem Integration de JDOM2
cd class
jar xf "..\%JDOM%"
del /q META-INF\MANIFEST.MF 2>nul
del /q META-INF\*.SF META-INF\*.RSA META-INF\*.DSA META-INF\*.EC 2>nul
cd ..

rem Creation du JAR
jar cfe ProjetUML.jar application.Controleur -C class .

echo Creation de ProjetUML.jar terminee.

java -jar ProjetUML.jar
