#!/bin/bash

set -e

cd "$(dirname "$0")"

# Bibliotheque jdom2 (a mettre dans le dossier lib/ du projet)
JDOM="lib/jdom-2.0.6.1.jar"

if [ ! -f "$JDOM" ]
then
	echo "Erreur : $JDOM introuvable. Copie jdom-2.0.6.1.jar dans le dossier lib/"
	exit 1
fi

echo "./application/Controleur.java"      > compile.list
echo ""                                  >> compile.list
find ./application/ihm -name "*.java"    >> compile.list
echo ""                                  >> compile.list
find ./application/metier -name "*.java" >> compile.list

# Compilation (avec jdom2)
rm -rf class
mkdir -p class
javac -cp ".:$JDOM" -d class @compile.list

echo "Compilation terminee."

# On met les classes de jdom2 DANS le jar, pour que "java -jar" marche tout seul
cd class
jar xf "../$JDOM"
rm -rf META-INF
cd ..

# Creation du JAR
jar cfe ProjetUML.jar application.Controleur -C class .

echo "ProjetUML.jar cree avec succes."
