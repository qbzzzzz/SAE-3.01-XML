# Editeur UML - SAE 3.01

Application Java qui crée un diagramme de classes UML à partir d'un fichier XML
(DTD : `lib/V4.dtd`). On peut ensuite modifier le diagramme, l'enregistrer en XML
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

- `application/xml/V4.xml` : le diagramme de la bibliothèque, avec rôles, sens, classe-association et un attribut masqué
- `application/xml/architecture.xml` : les classes principales de l'application

## Documentation

- `doc/Manuel_utilisateur.pdf` (aussi dans l'application : menu Aide > Manuel d'utilisation, F1)
- `doc/Document_programmeur.pdf`
