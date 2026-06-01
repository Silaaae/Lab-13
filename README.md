# Lab 13 — Application de localisation avec OpenStreetMap

Ce projet Android combine la géolocalisation GPS avec l'affichage des positions sur une carte **OpenStreetMap** (via la bibliothèque OSMDroid). Les coordonnées captées sont envoyées à un serveur PHP/MySQL, puis récupérées et affichées sous forme de marqueurs sur la carte.

---

## Présentation

L'application repose sur deux écrans :

- **`MainActivity`** : capte la position GPS toutes les 60 secondes ou tous les 150 mètres, affiche les coordonnées en temps réel et les synchronise avec un serveur local via Volley.
- **`MapsActivity`** : charge la carte OSM, interroge le serveur pour récupérer les positions enregistrées et pose un marqueur pour chacune d'elles. Un bouton flottant permet de recentrer la carte.

---

## Différence avec Google Maps

Contrairement au Lab12 qui utilise le SDK Google Maps (clé API obligatoire), ce projet utilise **OSMDroid** qui s'appuie sur les tuiles OpenStreetMap — open source, sans clé API requise.

---

## Technologies utilisées

- Java (Android SDK), Volley, OSMDroid 6.1.18
- PHP 8, PDO, MySQL
- Android Studio, XAMPP / phpMyAdmin

---

## Configuration

**Base de données :**

```sql
CREATE DATABASE map_project;

USE map_project;

CREATE TABLE position (
    id INT AUTO_INCREMENT PRIMARY KEY,
    latitude VARCHAR(20),
    longitude VARCHAR(20),
    date DATETIME,
    imei VARCHAR(50)
);
```

**Serveur :**
- Démarrer Apache et MySQL via XAMPP
- Copier vos scripts PHP dans `htdocs/map_project/`
- `savePosition.php` : reçoit et insère les coordonnées
- `getPositions.php` : retourne toutes les positions en JSON

**Application mobile :**
- Ouvrir dans Android Studio
- Vérifier l'URL dans `MainActivity.java` (`URL_SERVEUR`) et `MapsActivity.java` (`URL_POSITIONS`)
- Accorder les permissions GPS au premier lancement

---

## Aperçu

> Les captures ci-dessous montrent l'affichage des coordonnées GPS et les marqueurs sur la carte OSM.
> <img width="352" height="708" alt="image" src="https://github.com/user-attachments/assets/fb367c32-15d4-441c-9cba-e9417ba53428" />

<img width="338" height="702" alt="image" src="https://github.com/user-attachments/assets/3172174a-f89e-4fdc-aa6b-8c784b46220d" />
