# XML ↔ JSON Converter

## Description
Ce projet permet la conversion bidirectionnelle entre **XML et JSON** selon deux modes distincts :

- **With API** : conversion via une API REST Spring Boot en utilisant la bibliothèque **Jackson**
- **Without API** : conversion locale sans aucune bibliothèque externe (utilisation de la DOM API et d’un parser JSON personnalisé)

## Structure du projet
- `XmlJsonConverterFX/` : application JavaFX (interface graphique)
  - `ConverterWithAPI.java`
  - `ConverterWithoutAPI.java`
  - `JsonSimpleParser.java`
  - `XmlJsonConverterFX.java`
- `xmljson-api/` : API REST Spring Boot
  - `ConvertController.java`
  - `XmljsonApiApplication.java`
- `video/` : vidéo de démonstration du projet


## Technologies
- Java 17
- JavaFX
- Maven
- Spring Boot
- Jackson
- DOM API

## Fonctionnalités
- Conversion XML → JSON
- Conversion JSON → XML
- Gestion des attributs XML
- Comparaison des deux modes (With API / Without API)

## Vidéo de démonstration
📹 La vidéo de démonstration se trouve dans le dossier `video/`.

## Réalisé par
Amina El Moubtahij
