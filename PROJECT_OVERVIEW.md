# 📋 Vue d'Ensemble du Projet - Hotel Booking Application

## 🎯 Projet Cloné
**Repository:** [Avinash4231/Hotel-Booking-application-using-ReactJS-and-SpringBoot](https://github.com/Avinash4231/Hotel-Booking-application-using-ReactJS-and-SpringBoot)

---

## 📁 Structure du Projet

```
Hotel-Booking-application-using-ReactJS-and-SpringBoot/
├── backend/HotelBookingApplication/          # Backend Spring Boot
│   ├── src/main/java/com/avin/
│   │   ├── controller/                       # REST Controllers
│   │   │   ├── AuthController.java
│   │   │   ├── BookingController.java
│   │   │   ├── RoleController.java
│   │   │   ├── RoomController.java
│   │   │   └── UserController.java
│   │   ├── model/                            # Entités JPA
│   │   │   ├── BookedRoom.java
│   │   │   ├── Role.java
│   │   │   ├── Room.java
│   │   │   └── User.java
│   │   ├── repository/                       # Repositories JPA
│   │   ├── service/                          # Services métier
│   │   ├── security/                         # Configuration sécurité + JWT
│   │   ├── exception/                        # Gestion des exceptions
│   │   ├── request/                          # DTOs requêtes
│   │   └── response/                         # DTOs réponses
│   └── pom.xml
│
└── frontend/Hotel-booking-application/       # Frontend React
    ├── src/
    │   ├── components/
    │   │   ├── admin/                        # Pages admin
    │   │   ├── auth/                         # Authentification
    │   │   ├── booking/                      # Réservations
    │   │   ├── room/                         # Gestion chambres
    │   │   ├── common/                       # Composants réutilisables
    │   │   ├── layout/                       # Layout (Header, Footer, NavBar)
    │   │   ├── home/                         # Page d'accueil
    │   │   └── utils/                        # API Functions
    │   ├── assets/                           # Images
    │   ├── App.jsx
    │   └── main.jsx
    └── package.json
```

---

## 🛠️ Technologies Actuelles

### Backend
- ✅ **Spring Boot 3.3.0** (Java 17)
- ✅ **Spring Security** (Authentification JWT)
- ✅ **Spring Data JPA** + Hibernate
- ✅ **MySQL** (Base de données)
- ✅ **Maven** (Gestion dépendances)
- ✅ **Lombok** (Réduction boilerplate)
- ✅ **JWT** (io.jsonwebtoken)

### Frontend
- ✅ **React 18.2.0**
- ✅ **Vite** (Build tool)
- ✅ **React Router DOM 6.23.1**
- ✅ **Axios** (HTTP client)
- ✅ **Bootstrap 5.3.2** + React Bootstrap
- ✅ **React Icons**
- ✅ **React Date Range**
- ✅ **Moment.js** + date-fns
- ✅ **JWT Decode**

---

## ✅ Fonctionnalités Existantes

### Rôles
- **Admin:** Gestion complète (chambres, réservations)
- **User:** Réservation et consultation

### Fonctionnalités Implémentées
1. ✅ **Authentification & Autorisation**
   - Inscription/Connexion
   - JWT Token
   - Gestion des rôles (Admin/User)
   - Profil utilisateur

2. ✅ **Gestion des Chambres**
   - CRUD complet (Admin)
   - Upload d'images
   - Types de chambres
   - Filtrage et recherche
   - Pagination
   - Carousel d'images

3. ✅ **Système de Réservation**
   - Formulaire de réservation
   - Vérification des disponibilités
   - Calcul automatique du prix
   - Confirmation de réservation
   - Historique des réservations
   - Annulation de réservation

4. ✅ **Interface Utilisateur**
   - Design responsive (Bootstrap)
   - Navigation intuitive
   - Recherche de chambres
   - Filtres par type/prix
   - Calendrier de dates

---

## 🔧 Fonctionnalités à Ajouter (Cahier des Charges)

### 1. Migration vers Java EE 8
- ⚠️ **Remplacer Spring Boot par Java EE 8**
  - EJB pour la logique métier
  - JAX-RS pour REST API
  - CDI pour injection de dépendances
  - JPA (déjà présent, à adapter)
  - Serveur: GlassFish ou WildFly

### 2. Temps Réel & Disponibilités
- 🔧 **WebSocket** pour mises à jour en temps réel
- 🔧 **AJAX** pour rafraîchissement automatique
- 🔧 **Prédiction des no-shows** (algorithme ML basique)

### 3. Système de Paiement
- 🔧 **Passerelle simulée** (Stripe mock)
- 🔧 **Validation de cartes**
- 🔧 **Logs sécurisés des transactions**
- 🔧 **Historique des paiements**

### 4. Notifications Email
- 🔧 **JavaMail API**
- 🔧 **Templates HTML**
- 🔧 **QR Codes** (bibliothèque ZXing)
- 🔧 **Types d'emails:**
  - Confirmation de réservation
  - Rappels automatiques
  - Annulations
  - Modifications

### 5. Scheduler & Automatisation
- 🔧 **Quartz Scheduler**
- 🔧 **Tâches planifiées:**
  - Rappels 24h avant
  - Nettoyage réservations expirées
  - Rapports automatiques

### 6. Tableau de Bord Gestionnaire
- 🔧 **Graphiques** (Chart.js ou Recharts)
  - Taux d'occupation
  - Revenus
  - Tendances saisonnières
- 🔧 **Analytics:**
  - Statistiques réservations
  - Taux d'annulation
  - Chambres populaires
- 🔧 **Export comptable** (CSV/Excel)

### 7. Documentation API
- 🔧 **Swagger/OpenAPI 3.0**
- 🔧 **Documentation interactive**
- 🔧 **Collection Postman**

### 8. Conformité GDPR
- 🔧 **Consentement cookies**
- 🔧 **Politique de confidentialité**
- 🔧 **Droit à l'oubli**
- 🔧 **Export données personnelles**
- 🔧 **Chiffrement données sensibles**

### 9. Tests
- 🔧 **Backend:** JUnit 5 + Mockito
- 🔧 **Frontend:** Jest + React Testing Library
- 🔧 **Tests d'intégration**
- 🔧 **Coverage > 70%**

### 10. Déploiement
- 🔧 **Dockerisation**
  - Dockerfile backend
  - Dockerfile frontend
  - docker-compose.yml
- 🔧 **CI/CD** (optionnel)

### 11. Diagrammes UML
- 🔧 **Cas d'utilisation**
- 🔧 **Diagramme de classes**
- 🔧 **Diagramme d'activités**
- 🔧 **Diagramme de séquence**
- 🔧 **Outil:** PlantUML

---

## 📊 API Endpoints Existants

### Authentication
- `POST /auth/register-user` - Inscription
- `POST /auth/login` - Connexion

### Rooms (Admin)
- `GET /rooms/all-rooms` - Liste chambres
- `POST /api/admin/rooms` - Ajouter chambre
- `PUT /api/admin/rooms/{id}` - Modifier chambre
- `DELETE /api/admin/rooms/{id}` - Supprimer chambre
- `GET /rooms/room-types` - Types de chambres

### Bookings
- `POST /api/user/bookings` - Créer réservation
- `GET /api/user/bookings` - Réservations utilisateur
- `GET /api/admin/bookings` - Toutes réservations (Admin)
- `DELETE /api/admin/bookings/{id}` - Annuler réservation

---

## 🚀 Prochaines Étapes

### Phase 1: Configuration & Setup
1. ✅ Cloner le projet
2. 📝 Analyser l'architecture existante
3. 🔧 Configurer la base de données MySQL
4. 🔧 Tester le projet actuel

### Phase 2: Migration Java EE 8
1. Créer nouveau projet Java EE 8
2. Migrer les entités JPA
3. Créer EJB pour services
4. Implémenter JAX-RS endpoints
5. Configurer CDI

### Phase 3: Nouvelles Fonctionnalités
1. Intégrer Quartz Scheduler
2. Implémenter JavaMail
3. Ajouter système de paiement simulé
4. Créer dashboard avec graphiques
5. Ajouter WebSocket pour temps réel

### Phase 4: Documentation & Tests
1. Générer diagrammes UML
2. Documenter API avec Swagger
3. Écrire tests unitaires
4. Tests d'intégration

### Phase 5: Déploiement
1. Créer Dockerfiles
2. Configurer docker-compose
3. Documentation déploiement

---

## 📝 Notes Importantes

- Le projet utilise **Spring Boot 3.3.0** qui nécessite **Java 17**
- Pour Java EE 8, nous devrons créer un nouveau module backend
- Le frontend React peut être réutilisé tel quel
- La base de données MySQL est compatible avec Java EE

---

## 🔗 Ressources

- [Documentation Spring Boot](https://spring.io/projects/spring-boot)
- [Documentation Java EE 8](https://javaee.github.io/javaee-spec/javadocs/)
- [React Documentation](https://react.dev/)
- [Quartz Scheduler](http://www.quartz-scheduler.org/)
- [JavaMail API](https://javaee.github.io/javamail/)
