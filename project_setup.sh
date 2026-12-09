#!/bin/bash

set -e

cd "$(dirname "$0")"

echo "./application/Controleur.java"      > compile.list
echo ""                                  >> compile.list
find ./application/ihm -name "*.java"    >> compile.list
echo ""                                  >> compile.list
find ./application/metier -name "*.java" >> compile.list

# Compilation
mkdir -p class
javac -d class @compile.list

echo "Compilation terminee."

# Creation du JAR
jar cfe ProjetUML.jar application.Controleur -C class .

echo "ProjetUML.jar cree avec succes."
