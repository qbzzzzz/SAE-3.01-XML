#!/bin/bash

set -e

cd "$(dirname "$0")"

# Bibliotheque JDOM2
JDOM="lib/jdom-2.0.6.1.jar"

if [ ! -f "$JDOM" ]
then
	echo "Erreur : $JDOM introuvable."
	exit 1
fi

echo "[OK] Librairie JDOM"

# Liste des fichiers Java dans le compile.list
echo "./application/Controleur.java"      > lib/compile.list
echo ""                                  >> lib/compile.list
find ./application/ihm -name "*.java"    >> lib/compile.list
echo ""                                  >> lib/compile.list
find ./application/metier -name "*.java" >> lib/compile.list

# Compilation
rm -rf class
mkdir class

echo "[OK] Fichier classe reset"

javac -encoding UTF-8 -cp "$JDOM" -d class @lib/compile.list

# Manuel d'utilisation (affiche par le menu Aide)
cp -r application/ihm/aide class/application/ihm/

echo "[OK] Compilation terminee"

# Integration de JDOM2
cd class
jar xf "../$JDOM"

rm -f META-INF/MANIFEST.MF
rm -f META-INF/*.SF META-INF/*.RSA META-INF/*.DSA META-INF/*.EC

cd ..

# Creation du JAR
jar cfe ProjetUML.jar application.Controleur -C class .

echo "[OK] Creation du .jar"

java -jar ProjetUML.jar
