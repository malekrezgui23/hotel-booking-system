# Hotel Booking System - Java EE 8 Backend

## 📋 Description

Backend Java EE 8 pour le système de réservation d'hôtel avec EJB, JAX-RS, JPA, Quartz Scheduler et JavaMail.

## 🛠️ Technologies

- **Java EE 8**
- **EJB 3.2** - Enterprise Java Beans
- **JAX-RS 2.1** - REST API
- **JPA 2.2** - Persistence
- **CDI 2.0** - Dependency Injection
- **Quartz Scheduler** - Tâches planifiées
- **JavaMail** - Envoi d'emails
- **JWT** - Authentification
- **MySQL 8.0** - Base de données
- **JUnit 5** - Tests unitaires

## 📁 Structure du Projet

```
backend-javaee/
├── src/main/java/com/hotel/
│   ├── entity/          # Entités JPA
│   ├── ejb/             # Session Beans
│   ├── rest/            # REST Resources
│   ├── dto/             # Data Transfer Objects
│   ├── security/        # JWT & Security
│   └── scheduler/       # Quartz Jobs
├── src/main/resources/
│   ├── META-INF/
│   │   └── persistence.xml
│   └── application.properties
├── src/main/webapp/
│   └── WEB-INF/
│       ├── web.xml
│       └── beans.xml
└── pom.xml
```

## 🚀 Installation

### Prérequis

- JDK 8 ou supérieur
- Maven 3.6+
- MySQL 8.0
- GlassFish 5.1 ou Payara Server

### Configuration Base de Données

```sql
CREATE DATABASE hotel_booking;
CREATE USER 'hotel_admin'@'localhost' IDENTIFIED BY 'Hotel@2024';
GRANT ALL PRIVILEGES ON hotel_booking.* TO 'hotel_admin'@'localhost';
FLUSH PRIVILEGES;
```

### Build

```bash
mvn clean install
```

### Déploiement

```bash
# GlassFish
asadmin deploy target/hotel-booking.war

# Payara
asadmin deploy target/hotel-booking.war
```

## 📡 API Endpoints

### Authentication
- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion

### Rooms
- `GET /api/rooms` - Liste des chambres
- `GET /api/rooms/{id}` - Détails chambre
- `POST /api/rooms` - Créer chambre
- `PUT /api/rooms/{id}` - Modifier chambre
- `DELETE /api/rooms/{id}` - Supprimer chambre

### Bookings
- `GET /api/bookings` - Liste réservations
- `GET /api/bookings/{id}` - Détails réservation
- `POST /api/bookings` - Créer réservation
- `PUT /api/bookings/{id}` - Modifier réservation
- `DELETE /api/bookings/{id}` - Supprimer réservation
- `PUT /api/bookings/{id}/cancel` - Annuler réservation

### Payments
- `POST /api/payments` - Traiter paiement
- `GET /api/payments/{id}` - Détails paiement
- `PUT /api/payments/{id}/refund` - Rembourser

### Users
- `GET /api/users` - Liste utilisateurs
- `GET /api/users/{id}` - Détails utilisateur
- `PUT /api/users/{id}` - Modifier utilisateur

## ⏰ Tâches Planifiées

### Booking Reminder Job
- **Fréquence:** Quotidien à 9h00
- **Action:** Envoie des rappels pour les check-ins du lendemain

### Cleanup Expired Bookings Job
- **Fréquence:** Quotidien à minuit
- **Action:** Marque les réservations expirées comme NO_SHOW

## 📧 Configuration Email

Modifier `application.properties`:

```properties
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.username=your_email@gmail.com
mail.password=your_password
```

## 🧪 Tests

```bash
mvn test
```

## 📝 Notes

- JWT Token expire après 24 heures
- Les mots de passe sont hashés avec BCrypt
- Les QR codes sont générés pour chaque réservation
- CORS activé pour tous les origins (à modifier en production)

## 🔒 Sécurité

- Authentification JWT
- Validation des entrées
- Hashage des mots de passe (BCrypt)
- Protection CORS
- Validation des cartes bancaires (Luhn Algorithm)

## 📚 Documentation

Pour plus d'informations, consultez:
- [Java EE 8 Documentation](https://javaee.github.io/tutorial/)
- [JAX-RS Specification](https://eclipse-ee4j.github.io/jersey/)
- [Quartz Scheduler](http://www.quartz-scheduler.org/)
