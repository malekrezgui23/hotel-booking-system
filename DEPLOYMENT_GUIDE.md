# 🚀 Guide de Déploiement - Hotel Booking System

## 📋 Table des Matières

1. [Prérequis](#prérequis)
2. [Déploiement Local](#déploiement-local)
3. [Déploiement Docker](#déploiement-docker)
4. [Déploiement Production](#déploiement-production)
5. [Configuration](#configuration)
6. [Troubleshooting](#troubleshooting)

---

## 🔧 Prérequis

### Pour Déploiement Local
- JDK 8 ou supérieur
- Node.js 18+
- MySQL 8.0
- Maven 3.6+
- GlassFish 5.1 ou Payara Server

### Pour Déploiement Docker
- Docker 20.10+
- Docker Compose 2.0+

---

## 💻 Déploiement Local

### 1. Configuration Base de Données

```bash
# Se connecter à MySQL
mysql -u root -p

# Créer la base de données
CREATE DATABASE hotel_booking CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'hotel_admin'@'localhost' IDENTIFIED BY 'Hotel@2024';
GRANT ALL PRIVILEGES ON hotel_booking.* TO 'hotel_admin'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### 2. Backend Java EE

```bash
# Naviguer vers le backend
cd backend-javaee

# Build le projet
mvn clean install

# Déployer sur GlassFish
asadmin deploy target/hotel-booking.war

# Ou sur Payara
asadmin deploy target/hotel-booking.war
```

### 3. Frontend React

```bash
# Naviguer vers le frontend
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application

# Installer les dépendances
npm install

# Démarrer en mode développement
npm run dev

# Ou build pour production
npm run build
npm run preview
```

### 4. Vérification

- Backend: http://localhost:8080/hotel-booking/api
- Frontend: http://localhost:5173 (dev) ou http://localhost:3000 (prod)

---

## 🐳 Déploiement Docker

### 1. Build et Démarrage

```bash
# À la racine du projet
docker-compose up --build
```

### 2. Arrêt

```bash
docker-compose down
```

### 3. Arrêt avec suppression des volumes

```bash
docker-compose down -v
```

### 4. Voir les logs

```bash
# Tous les services
docker-compose logs -f

# Service spécifique
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f mysql
```

### 5. Accès aux Services

- **Frontend:** http://localhost:3000
- **Backend API:** http://localhost:8080/hotel-booking/api
- **MySQL:** localhost:3306
- **GlassFish Admin:** http://localhost:4848

---

## 🌐 Déploiement Production

### 1. Préparation

#### Backend

```bash
cd backend-javaee

# Build avec profil production
mvn clean install -Pprod

# Le WAR est dans target/hotel-booking.war
```

#### Frontend

```bash
cd frontend/Hotel-booking-application

# Build production
npm run build

# Les fichiers sont dans dist/
```

### 2. Serveur d'Application

#### Option A: GlassFish/Payara

```bash
# Copier le WAR
scp target/hotel-booking.war user@server:/opt/payara/deployments/

# Se connecter au serveur
ssh user@server

# Déployer
asadmin deploy /opt/payara/deployments/hotel-booking.war
```

#### Option B: Docker en Production

```bash
# Sur le serveur
git clone <your-repo>
cd hotel-booking-system

# Modifier docker-compose.yml pour production
# Puis démarrer
docker-compose -f docker-compose.prod.yml up -d
```

### 3. Serveur Web (Nginx)

```nginx
server {
    listen 80;
    server_name yourdomain.com;

    # Redirect to HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name yourdomain.com;

    ssl_certificate /etc/ssl/certs/your-cert.crt;
    ssl_certificate_key /etc/ssl/private/your-key.key;

    # Frontend
    location / {
        root /var/www/hotel-booking/frontend;
        try_files $uri $uri/ /index.html;
    }

    # Backend API
    location /api {
        proxy_pass http://localhost:8080/hotel-booking/api;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

---

## ⚙️ Configuration

### Variables d'Environnement

#### Backend

```properties
# application.properties
db.url=jdbc:mysql://localhost:3306/hotel_booking
db.username=hotel_admin
db.password=Hotel@2024

jwt.secret=YourSecretKeyHere
jwt.expiration=86400000

mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.username=your-email@gmail.com
mail.password=your-password
```

#### Frontend

```javascript
// src/config.js
export const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/hotel-booking/api';
```

### Configuration Email

Pour Gmail:
1. Activer "Accès moins sécurisé" ou utiliser un mot de passe d'application
2. Modifier `application.properties`

### Configuration MySQL

```sql
-- Optimisations pour production
SET GLOBAL max_connections = 200;
SET GLOBAL innodb_buffer_pool_size = 1G;
```

---

## 🔍 Troubleshooting

### Problème: Backend ne démarre pas

**Solution:**
```bash
# Vérifier les logs
tail -f /opt/payara/glassfish/domains/domain1/logs/server.log

# Vérifier MySQL
mysql -u hotel_admin -p hotel_booking
```

### Problème: Erreur de connexion MySQL

**Solution:**
```bash
# Vérifier que MySQL est démarré
systemctl status mysql

# Tester la connexion
mysql -u hotel_admin -p -h localhost hotel_booking
```

### Problème: CORS Error

**Solution:**
Vérifier que `CORSFilter.java` est bien déployé et que l'URL du frontend est autorisée.

### Problème: JWT Token invalide

**Solution:**
- Vérifier que le secret JWT est le même partout
- Vérifier que le token n'est pas expiré
- Vérifier le format: `Bearer <token>`

### Problème: Emails ne sont pas envoyés

**Solution:**
```bash
# Vérifier la configuration SMTP
# Vérifier les logs
grep "EmailServiceBean" /opt/payara/glassfish/domains/domain1/logs/server.log
```

### Problème: Docker - Container ne démarre pas

**Solution:**
```bash
# Voir les logs
docker logs hotel-booking-backend

# Vérifier l'état
docker ps -a

# Reconstruire
docker-compose down
docker-compose up --build
```

---

## 📊 Monitoring

### Logs

```bash
# Backend
tail -f /opt/payara/glassfish/domains/domain1/logs/server.log

# MySQL
tail -f /var/log/mysql/error.log

# Nginx
tail -f /var/log/nginx/access.log
tail -f /var/log/nginx/error.log
```

### Health Checks

```bash
# Backend
curl http://localhost:8080/hotel-booking/api/rooms

# MySQL
mysqladmin -u hotel_admin -p ping
```

---

## 🔐 Sécurité Production

### Checklist

- [ ] Changer tous les mots de passe par défaut
- [ ] Utiliser HTTPS (SSL/TLS)
- [ ] Configurer un firewall
- [ ] Limiter les connexions MySQL à localhost
- [ ] Désactiver les endpoints de debug
- [ ] Configurer des backups automatiques
- [ ] Mettre en place un monitoring
- [ ] Configurer des logs rotatifs
- [ ] Restreindre CORS aux domaines autorisés
- [ ] Utiliser des secrets managers pour les credentials

---

## 📝 Commandes Utiles

```bash
# Backup MySQL
mysqldump -u hotel_admin -p hotel_booking > backup_$(date +%Y%m%d).sql

# Restore MySQL
mysql -u hotel_admin -p hotel_booking < backup_20240130.sql

# Redémarrer Payara
asadmin restart-domain

# Voir les applications déployées
asadmin list-applications

# Undeploy application
asadmin undeploy hotel-booking

# Docker - Nettoyer tout
docker system prune -a --volumes
```

---

## 🎉 Félicitations!

Votre application Hotel Booking System est maintenant déployée! 🚀

Pour toute question, consultez la documentation ou les logs.
