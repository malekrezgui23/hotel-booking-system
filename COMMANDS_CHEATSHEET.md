# 🚀 Commandes Essentielles - Cheat Sheet

Guide rapide des commandes les plus utilisées pour ce projet.

---

## 📦 Installation & Setup

### Vérifier les Prérequis
```bash
# Java
java -version                    # Doit afficher Java 17+

# Node.js
node -v                          # Doit afficher v18+
npm -v                           # Vérifier npm

# Maven
mvn -v                           # Vérifier Maven

# MySQL
mysql --version                  # Vérifier MySQL
```

### MySQL - Configuration Initiale
```bash
# Se connecter à MySQL
mysql -u root -p

# Dans MySQL:
CREATE DATABASE hotel_booking CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'hotel_admin'@'localhost' IDENTIFIED BY 'Hotel@2024';
GRANT ALL PRIVILEGES ON hotel_booking.* TO 'hotel_admin'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

---

## 🔧 Backend (Spring Boot)

### Navigation
```bash
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/backend/HotelBookingApplication
```

### Build & Run
```bash
# Build avec Maven Wrapper
./mvnw clean install

# Build sans tests
./mvnw clean install -DskipTests

# Run l'application
./mvnw spring-boot:run

# Build avec Maven (si installé)
mvn clean install
mvn spring-boot:run
```

### Tests
```bash
# Lancer tous les tests
./mvnw test

# Lancer un test spécifique
./mvnw test -Dtest=UserServiceTest

# Voir le coverage
./mvnw test jacoco:report
```

### Nettoyage
```bash
# Nettoyer le projet
./mvnw clean

# Supprimer target/
rm -rf target/
```

---

## ⚛️ Frontend (React)

### Navigation
```bash
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application
```

### Installation
```bash
# Installer les dépendances
npm install

# Installer une dépendance spécifique
npm install axios

# Installer en dev
npm install --save-dev jest
```

### Développement
```bash
# Démarrer le serveur de dev (Vite)
npm run dev

# Build pour production
npm run build

# Preview du build
npm run preview

# Linter
npm run lint
```

### Tests
```bash
# Lancer les tests
npm test

# Tests en mode watch
npm test -- --watch

# Coverage
npm test -- --coverage
```

### Nettoyage
```bash
# Nettoyer node_modules
rm -rf node_modules package-lock.json
npm install

# Nettoyer le cache npm
npm cache clean --force
```

---

## 🗄️ MySQL - Commandes Utiles

### Connexion
```bash
# Se connecter
mysql -u hotel_admin -p hotel_booking

# Se connecter en root
mysql -u root -p
```

### Commandes SQL Courantes
```sql
-- Voir toutes les bases
SHOW DATABASES;

-- Utiliser une base
USE hotel_booking;

-- Voir toutes les tables
SHOW TABLES;

-- Voir la structure d'une table
DESCRIBE users;
DESCRIBE rooms;
DESCRIBE bookings;

-- Voir les données
SELECT * FROM users;
SELECT * FROM rooms;
SELECT * FROM bookings;
SELECT * FROM roles;

-- Compter les enregistrements
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM bookings;

-- Voir les dernières réservations
SELECT * FROM bookings ORDER BY id DESC LIMIT 10;

-- Supprimer toutes les données (ATTENTION!)
TRUNCATE TABLE bookings;
TRUNCATE TABLE users;

-- Réinitialiser complètement (ATTENTION!)
DROP DATABASE hotel_booking;
CREATE DATABASE hotel_booking;
```

### Backup & Restore
```bash
# Backup
mysqldump -u hotel_admin -p hotel_booking > backup.sql

# Restore
mysql -u hotel_admin -p hotel_booking < backup.sql
```

---

## 🔀 Git - Commandes Essentielles

### Configuration Initiale
```bash
# Configurer l'identité
git config --global user.name "Votre Nom"
git config --global user.email "votre.email@example.com"

# Vérifier la config
git config --list
```

### Initialisation
```bash
# Initialiser un nouveau repo
git init

# Cloner un repo
git clone <url>

# Ajouter un remote
git remote add origin <url>
```

### Workflow Quotidien
```bash
# Voir le statut
git status

# Ajouter des fichiers
git add .                        # Tous les fichiers
git add fichier.java             # Un fichier spécifique

# Commiter
git commit -m "feat: Add new feature"

# Pousser
git push origin develop

# Récupérer les changements
git pull origin develop
```

### Branches
```bash
# Créer une branche
git checkout -b feature/my-feature

# Changer de branche
git checkout develop

# Lister les branches
git branch -a

# Supprimer une branche
git branch -d feature/old-feature
```

### Annuler des Modifications
```bash
# Annuler les modifications d'un fichier
git checkout -- fichier.java

# Retirer du staging
git reset HEAD fichier.java

# Annuler le dernier commit (garde les modifs)
git reset --soft HEAD~1

# Annuler le dernier commit (supprime les modifs)
git reset --hard HEAD~1
```

### Stash
```bash
# Mettre de côté
git stash

# Lister les stash
git stash list

# Récupérer le dernier stash
git stash pop
```

---

## 🐳 Docker (À venir)

### Build & Run
```bash
# Build une image
docker build -t hotel-backend .

# Run un container
docker run -p 8080:8080 hotel-backend

# Voir les containers
docker ps

# Arrêter un container
docker stop <container-id>
```

### Docker Compose
```bash
# Démarrer tous les services
docker-compose up

# Démarrer en arrière-plan
docker-compose up -d

# Arrêter tous les services
docker-compose down

# Voir les logs
docker-compose logs -f

# Rebuild
docker-compose up --build
```

---

## 🧪 Tests - Commandes Rapides

### Backend (JUnit)
```bash
# Tous les tests
./mvnw test

# Tests d'une classe
./mvnw test -Dtest=BookingServiceTest

# Tests avec coverage
./mvnw test jacoco:report
```

### Frontend (Jest)
```bash
# Tous les tests
npm test

# Tests en watch mode
npm test -- --watch

# Coverage
npm test -- --coverage

# Un fichier spécifique
npm test -- BookingForm.test.jsx
```

---

## 📊 Monitoring & Logs

### Backend
```bash
# Voir les logs en temps réel
tail -f logs/spring-boot-logger.log

# Chercher dans les logs
grep "ERROR" logs/spring-boot-logger.log

# Health check
curl http://localhost:8080/actuator/health
```

### Frontend
```bash
# Ouvrir la console du navigateur
# Chrome: F12 ou Ctrl+Shift+I
# Firefox: F12 ou Ctrl+Shift+K

# Voir les erreurs réseau
# Onglet Network dans DevTools
```

---

## 🔍 Debugging

### Backend
```bash
# Run en mode debug
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"

# Puis connecter votre IDE au port 5005
```

### Frontend
```bash
# Activer les React DevTools
# Installer l'extension Chrome/Firefox

# Voir les props/state des composants
# Utiliser React DevTools dans le navigateur
```

---

## 🚨 Résolution de Problèmes

### Port déjà utilisé
```bash
# Windows - Trouver le processus
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac - Trouver le processus
lsof -i :8080
kill -9 <PID>
```

### Problèmes npm
```bash
# Nettoyer et réinstaller
rm -rf node_modules package-lock.json
npm cache clean --force
npm install
```

### Problèmes Maven
```bash
# Nettoyer le cache local
rm -rf ~/.m2/repository
./mvnw clean install
```

### Problèmes MySQL
```bash
# Redémarrer MySQL
# Windows
net stop MySQL80
net start MySQL80

# Linux
sudo systemctl restart mysql

# Mac
brew services restart mysql
```

---

## 📝 Commandes de Productivité

### Recherche dans le Code
```bash
# Rechercher un texte
grep -r "BookingService" src/

# Rechercher dans les fichiers Java
find . -name "*.java" -exec grep -l "BookingService" {} \;

# Compter les lignes de code
find src/ -name "*.java" | xargs wc -l
```

### Formatage du Code
```bash
# Backend (avec Maven)
./mvnw spotless:apply

# Frontend (avec Prettier)
npm run format
```

---

## 🎯 Commandes par Scénario

### Démarrage Complet du Projet
```bash
# Terminal 1 - MySQL
mysql.server start  # ou net start MySQL80 sur Windows

# Terminal 2 - Backend
cd backend/HotelBookingApplication
./mvnw spring-boot:run

# Terminal 3 - Frontend
cd frontend/Hotel-booking-application
npm run dev
```

### Nouveau Jour de Développement
```bash
# 1. Mettre à jour le code
git checkout develop
git pull origin develop

# 2. Créer une nouvelle branche
git checkout -b feature/my-new-feature

# 3. Démarrer les services
# (voir "Démarrage Complet" ci-dessus)
```

### Fin de Journée
```bash
# 1. Commiter les changements
git add .
git commit -m "feat: Work in progress on new feature"

# 2. Pousser
git push origin feature/my-new-feature

# 3. Arrêter les services
# Ctrl+C dans chaque terminal
```

---

## 📚 Ressources Rapides

### Documentation
```bash
# Ouvrir la doc Spring Boot
open https://spring.io/projects/spring-boot

# Ouvrir la doc React
open https://react.dev/

# Ouvrir la doc MySQL
open https://dev.mysql.com/doc/
```

### Outils en Ligne
- [Regex Tester](https://regex101.com/)
- [JSON Formatter](https://jsonformatter.org/)
- [SQL Formatter](https://sqlformat.org/)
- [Markdown Editor](https://dillinger.io/)

---

## 💡 Raccourcis Clavier Utiles

### IDE (IntelliJ/VS Code)
```
Ctrl+Space          # Auto-complétion
Ctrl+/              # Commenter/Décommenter
Ctrl+Shift+F        # Rechercher dans le projet
Ctrl+B              # Aller à la définition
Alt+Enter           # Quick fix
Ctrl+Alt+L          # Formater le code
```

### Terminal
```
Ctrl+C              # Arrêter le processus
Ctrl+Z              # Suspendre le processus
Ctrl+L              # Clear terminal
Ctrl+R              # Rechercher dans l'historique
Tab                 # Auto-complétion
```

---

## 🎉 Commandes de Célébration

```bash
# Quand tout fonctionne!
echo "🎉 Ça marche!"

# Quand vous finissez une feature
git commit -m "feat: ✨ New feature completed!"

# Quand vous corrigez un bug
git commit -m "fix: 🐛 Bug squashed!"
```

---

<div align="center">

**💪 Gardez ce fichier à portée de main!**

*Astuce: Ajoutez vos propres commandes au fur et à mesure!*

</div>
