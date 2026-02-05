# 🚀 Démarrage Rapide du Projet

## ✅ Tout est Prêt!

Le backend Java EE 8 complet a été créé. Voici comment démarrer:

---

## 📋 Option 1: Démarrage avec Docker (RECOMMANDÉ)

### Prérequis
- Docker installé
- Docker Compose installé

### Commandes

```bash
# À la racine du projet
docker-compose up --build
```

**C'est tout!** 🎉

Les services démarrent automatiquement:
- MySQL: localhost:3306
- Backend: http://localhost:8080
- Frontend: http://localhost:3000

---

## 📋 Option 2: Démarrage Manuel

### 1. MySQL

```bash
# Démarrer MySQL
mysql -u root -p

# Créer la base
CREATE DATABASE hotel_booking;
CREATE USER 'hotel_admin'@'localhost' IDENTIFIED BY 'Hotel@2024';
GRANT ALL PRIVILEGES ON hotel_booking.* TO 'hotel_admin'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### 2. Backend Java EE

```bash
# Naviguer vers le backend
cd backend-javaee

# Build
mvn clean install

# Déployer sur GlassFish/Payara
asadmin deploy target/hotel-booking.war

# Ou démarrer GlassFish
asadmin start-domain
```

**Backend disponible:** http://localhost:8080/hotel-booking/api

### 3. Frontend React

```bash
# Naviguer vers le frontend
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application

# Installer
npm install

# Démarrer
npm run dev
```

**Frontend disponible:** http://localhost:5173

---

## 🧪 Tester l'API

### 1. Avec curl

```bash
# Tester les chambres
curl http://localhost:8080/hotel-booking/api/rooms

# Register
curl -X POST http://localhost:8080/hotel-booking/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "username": "johndoe",
    "password": "password123"
  }'

# Login
curl -X POST http://localhost:8080/hotel-booking/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "password123"
  }'
```

### 2. Avec Postman

1. Importer la collection (à créer)
2. Tester les endpoints
3. Vérifier les réponses

---

## 📊 Vérifications

### Backend
```bash
# Vérifier que le WAR est déployé
asadmin list-applications

# Vérifier les logs
tail -f /opt/payara/glassfish/domains/domain1/logs/server.log
```

### MySQL
```bash
# Se connecter
mysql -u hotel_admin -p hotel_booking

# Vérifier les tables
SHOW TABLES;
```

### Docker
```bash
# Voir les containers
docker ps

# Voir les logs
docker-compose logs -f backend
```

---

## 🎯 Endpoints Disponibles

### Authentication
- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion

### Rooms
- `GET /api/rooms` - Liste chambres
- `GET /api/rooms/{id}` - Détails
- `POST /api/rooms` - Créer
- `PUT /api/rooms/{id}` - Modifier
- `DELETE /api/rooms/{id}` - Supprimer

### Bookings
- `GET /api/bookings` - Liste réservations
- `POST /api/bookings` - Créer réservation
- `PUT /api/bookings/{id}/cancel` - Annuler

### Payments
- `POST /api/payments` - Traiter paiement

### Users
- `GET /api/users` - Liste utilisateurs
- `GET /api/users/{id}` - Détails

---

## 🔧 Configuration

### Modifier la Base de Données

Éditer `backend-javaee/src/main/resources/META-INF/persistence.xml`

### Modifier le Port

Éditer `docker-compose.yml` ou configuration GlassFish

### Modifier CORS

Éditer `backend-javaee/src/main/java/com/hotel/security/CORSFilter.java`

---

## 📝 Logs

### Backend
```bash
# GlassFish/Payara
tail -f /opt/payara/glassfish/domains/domain1/logs/server.log

# Docker
docker logs -f hotel-booking-backend
```

### MySQL
```bash
# Docker
docker logs -f hotel-booking-mysql
```

---

## 🐛 Problèmes Courants

### Port 8080 déjà utilisé
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

### MySQL ne démarre pas
```bash
# Vérifier le service
systemctl status mysql

# Redémarrer
systemctl restart mysql
```

### Backend ne se déploie pas
```bash
# Vérifier les logs
tail -f /opt/payara/glassfish/domains/domain1/logs/server.log

# Rebuild
cd backend-javaee
mvn clean install
```

---

## 📚 Documentation

- `README.md` - Vue d'ensemble
- `GETTING_STARTED.md` - Guide complet
- `DEPLOYMENT_GUIDE.md` - Déploiement
- `COMPLETION_SUMMARY.md` - Résumé projet
- `backend-javaee/README.md` - Doc backend

---

## 🎉 C'est Parti!

Votre projet est prêt à être utilisé. Bon développement! 🚀

**Commande la plus simple:**
```bash
docker-compose up --build
```

**Puis ouvrez:** http://localhost:3000
