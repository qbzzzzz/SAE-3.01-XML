# Editeur UML - SAE 3.01

Application Java qui crée un diagramme de classes UML à partir d'un fichier XML
(DTD : `lib/rendu.dtd`). On peut ensuite modifier le diagramme, l'enregistrer en XML
et l'exporter en PDF.

## Lancer

```
java -jar ProjetUML.jar
```

Si le .jar pose problème, recompilez :

- Linux : `./project_setup.sh`
- Windows : `project_setup.bat`

(Java 8 ou plus récent. Seule bibliothèque utilisée : JDOM2, dans `lib/`.)

## Exemples

- `application/xml/V3.xml` : le diagramme de la bibliothèque (même contenu que `lib/rendu.xml`)
- `application/xml/architecture.xml` : les classes principales de l'application

## Documentation

- `doc/Manuel_utilisateur.pdf` (aussi dans l'application : menu Aide > Manuel d'utilisation, F1)
- `doc/Document_programmeur.pdf`
