# 🚀 Guide de Démarrage Rapide

## 📋 Prérequis

Avant de commencer, assurez-vous d'avoir installé:

### Obligatoire
- ✅ **Java 17** ou supérieur ([Download](https://www.oracle.com/java/technologies/downloads/))
- ✅ **Node.js 18+** et npm ([Download](https://nodejs.org/))
- ✅ **MySQL 8.0** ([Download](https://dev.mysql.com/downloads/))
- ✅ **Maven 3.6+** ([Download](https://maven.apache.org/download.cgi))
- ✅ **Git** ([Download](https://git-scm.com/))

### Optionnel (pour Java EE)
- ⚠️ **GlassFish 5.1** ou **Payara Server** ([Download](https://www.payara.fish/downloads/))
- ⚠️ **WildFly 26+** ([Download](https://www.wildfly.org/downloads/))

---

## 🔧 Configuration Initiale

### 1. Vérifier les Installations

```bash
# Java
java -version
# Devrait afficher: java version "17.x.x" ou supérieur

# Node.js
node -v
# Devrait afficher: v18.x.x ou supérieur

# npm
npm -v

# Maven
mvn -v

# MySQL
mysql --version
```

---

## 🗄️ Configuration Base de Données

### 1. Démarrer MySQL

```bash
# Windows
net start MySQL80

# Linux/Mac
sudo systemctl start mysql
# ou
sudo service mysql start
```

### 2. Créer la Base de Données

```bash
# Se connecter à MySQL
mysql -u root -p
```

```sql
-- Créer la base de données
CREATE DATABASE hotel_booking CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Créer un utilisateur dédié (recommandé)
CREATE USER 'hotel_admin'@'localhost' IDENTIFIED BY 'Hotel@2024';

-- Donner les permissions
GRANT ALL PRIVILEGES ON hotel_booking.* TO 'hotel_admin'@'localhost';

-- Appliquer les changements
FLUSH PRIVILEGES;

-- Vérifier
SHOW DATABASES;
USE hotel_booking;

-- Quitter
EXIT;
```

---

## 🎯 Lancer le Projet Actuel (Spring Boot + React)

### Backend (Spring Boot)

#### 1. Configurer application.properties

Naviguez vers:
```
Hotel-Booking-application-using-ReactJS-and-SpringBoot/backend/HotelBookingApplication/src/main/resources/
```

Éditez `application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/hotel_booking?useSSL=false&serverTimezone=UTC
spring.datasource.username=hotel_admin
spring.datasource.password=Hotel@2024
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true

# Server Configuration
server.port=8080

# JWT Configuration
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidation123456789
jwt.expiration=86400000

# File Upload
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# Logging
logging.level.com.avin=DEBUG
logging.level.org.springframework.security=DEBUG
```

#### 2. Lancer le Backend

```bash
# Naviguer vers le dossier backend
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/backend/HotelBookingApplication

# Option 1: Avec Maven Wrapper (recommandé)
./mvnw clean install
./mvnw spring-boot:run

# Option 2: Avec Maven installé
mvn clean install
mvn spring-boot:run

# Le serveur démarre sur http://localhost:8080
```

**Vérification:**
- Ouvrez: http://localhost:8080/actuator/health
- Devrait afficher: `{"status":"UP"}`

---

### Frontend (React)

#### 1. Installer les Dépendances

```bash
# Naviguer vers le dossier frontend
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application

# Installer les dépendances
npm install
```

#### 2. Configurer l'API URL (si nécessaire)

Vérifiez le fichier:
```
src/components/utils/ApiFunctions.js
```

Assurez-vous que l'URL de base est correcte:
```javascript
const API_BASE_URL = "http://localhost:8080";
```

#### 3. Lancer le Frontend

```bash
# Démarrer le serveur de développement
npm run dev

# Le serveur démarre sur http://localhost:5173 (Vite)
```

**Vérification:**
- Ouvrez: http://localhost:5173
- Vous devriez voir la page d'accueil de l'application

---

## 🧪 Tester l'Application

### 1. Créer un Compte Admin

**Option A: Via l'interface**
1. Allez sur http://localhost:5173
2. Cliquez sur "Register"
3. Créez un compte

**Option B: Via la base de données**
```sql
USE hotel_booking;

-- Insérer un rôle admin
INSERT INTO roles (name) VALUES ('ROLE_ADMIN');
INSERT INTO roles (name) VALUES ('ROLE_USER');

-- Vérifier
SELECT * FROM roles;
```

### 2. Tester les Fonctionnalités

#### Utilisateur Normal
- ✅ Inscription/Connexion
- ✅ Rechercher des chambres
- ✅ Faire une réservation
- ✅ Voir ses réservations
- ✅ Annuler une réservation

#### Admin
- ✅ Ajouter une chambre
- ✅ Modifier une chambre
- ✅ Supprimer une chambre
- ✅ Voir toutes les réservations
- ✅ Annuler n'importe quelle réservation

---

## 🐛 Résolution des Problèmes Courants

### Problème: Port 8080 déjà utilisé

**Solution:**
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

Ou changez le port dans `application.properties`:
```properties
server.port=8081
```

### Problème: Erreur de connexion MySQL

**Vérifications:**
1. MySQL est démarré
2. Base de données existe
3. Utilisateur et mot de passe corrects
4. Port 3306 accessible

```bash
# Tester la connexion
mysql -u hotel_admin -p hotel_booking
```

### Problème: npm install échoue

**Solutions:**
```bash
# Nettoyer le cache
npm cache clean --force

# Supprimer node_modules et réinstaller
rm -rf node_modules package-lock.json
npm install

# Utiliser une version spécifique de Node
nvm use 18
```

### Problème: CORS Error

**Solution:** Vérifiez la configuration CORS dans le backend:
```java
// CorsConfig.java devrait permettre http://localhost:5173
```

---

## 📊 Vérifier que Tout Fonctionne

### Checklist Backend
- [ ] Backend démarre sans erreur
- [ ] http://localhost:8080/actuator/health retourne UP
- [ ] Tables créées dans MySQL
- [ ] Logs affichent "Started HotelBookingApplication"

### Checklist Frontend
- [ ] Frontend démarre sans erreur
- [ ] Page d'accueil s'affiche
- [ ] Pas d'erreurs dans la console navigateur
- [ ] Peut naviguer entre les pages

### Checklist Intégration
- [ ] Inscription fonctionne
- [ ] Connexion fonctionne
- [ ] Peut voir les chambres
- [ ] Peut créer une réservation (si admin: peut ajouter chambre)

---

## 📝 Commandes Utiles

### Backend
```bash
# Build sans tests
mvn clean install -DskipTests

# Voir les logs
tail -f logs/spring-boot-logger.log

# Nettoyer
mvn clean
```

### Frontend
```bash
# Build production
npm run build

# Preview build
npm run preview

# Linter
npm run lint
```

### Base de Données
```sql
-- Voir toutes les tables
SHOW TABLES;

-- Voir la structure d'une table
DESCRIBE users;

-- Voir les données
SELECT * FROM users;
SELECT * FROM rooms;
SELECT * FROM bookings;

-- Réinitialiser (ATTENTION: supprime toutes les données)
DROP DATABASE hotel_booking;
CREATE DATABASE hotel_booking;
```

---

## 🎯 Prochaines Étapes

Une fois que tout fonctionne:

1. ✅ **Explorez le code** pour comprendre l'architecture
2. ✅ **Testez toutes les fonctionnalités** existantes
3. ✅ **Notez les bugs** éventuels
4. ✅ **Lisez** `ACTION_PLAN.md` pour la suite
5. ✅ **Commencez** la Phase 2: Migration Java EE 8

---

## 📞 Besoin d'Aide?

Si vous rencontrez des problèmes:

1. Vérifiez les logs (backend et frontend)
2. Consultez la documentation officielle
3. Recherchez l'erreur sur Stack Overflow
4. Vérifiez les issues GitHub du projet original

---

## 🎉 Félicitations!

Si vous êtes arrivé ici et que tout fonctionne, vous êtes prêt à commencer le développement! 🚀

**Prochaine lecture:** `ACTION_PLAN.md` pour le plan détaillé de migration vers Java EE 8.
