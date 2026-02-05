# 🎯 Plan d'Action - Migration & Extension du Projet

## 📌 Stratégie Globale

Nous avons **deux options** pour adapter ce projet à votre cahier des charges:

### Option A: Migration Complète vers Java EE 8 ⭐ RECOMMANDÉ
- Créer un nouveau backend Java EE 8 from scratch
- Réutiliser le frontend React existant
- Adapter les appels API

### Option B: Hybride (Spring Boot + Ajouts Java EE)
- Garder Spring Boot comme base
- Ajouter des modules Java EE (EJB, JAX-RS)
- Plus rapide mais moins conforme au cahier des charges

**Nous recommandons l'Option A** pour respecter strictement les technologies imposées.

---

## 🗓️ Planning de Développement

### PHASE 1: Setup & Configuration (2-3 jours)

#### 1.1 Configuration Base de Données
```bash
# Créer la base de données MySQL
CREATE DATABASE hotel_booking;
```

**Tâches:**
- [ ] Installer MySQL
- [ ] Créer la base de données
- [ ] Configurer les utilisateurs
- [ ] Tester la connexion

#### 1.2 Test du Projet Actuel
**Tâches:**
- [ ] Configurer `application.properties`
- [ ] Lancer le backend Spring Boot
- [ ] Installer dépendances frontend (`npm install`)
- [ ] Lancer le frontend React
- [ ] Tester les fonctionnalités existantes
- [ ] Documenter les bugs éventuels

---

### PHASE 2: Création Backend Java EE 8 (1 semaine)

#### 2.1 Setup Projet Java EE 8
**Tâches:**
- [ ] Créer projet Maven Java EE 8
- [ ] Configurer `pom.xml` avec dépendances:
  - Java EE 8 API
  - JAX-RS (Jersey)
  - EJB
  - JPA (Hibernate)
  - MySQL Connector
  - Quartz Scheduler
  - JavaMail
  - Swagger/OpenAPI

**Structure:**
```
backend-javaee/
├── src/main/java/
│   └── com/hotel/
│       ├── entity/          # Entités JPA
│       ├── ejb/             # Session Beans
│       ├── rest/            # JAX-RS Resources
│       ├── dto/             # Data Transfer Objects
│       ├── security/        # JWT & Security
│       ├── scheduler/       # Quartz Jobs
│       └── util/            # Utilitaires
├── src/main/resources/
│   ├── META-INF/
│   │   └── persistence.xml
│   └── application.properties
└── pom.xml
```

#### 2.2 Migration des Entités
**Tâches:**
- [ ] Migrer `User.java`
- [ ] Migrer `Role.java`
- [ ] Migrer `Room.java`
- [ ] Migrer `BookedRoom.java`
- [ ] Ajouter entité `Payment.java`
- [ ] Ajouter entité `EmailLog.java`
- [ ] Configurer relations JPA

#### 2.3 Création des EJB
**Tâches:**
- [ ] `UserServiceBean` (Stateless)
- [ ] `RoomServiceBean` (Stateless)
- [ ] `BookingServiceBean` (Stateless)
- [ ] `PaymentServiceBean` (Stateless)
- [ ] `EmailServiceBean` (Stateless)
- [ ] `NotificationServiceBean` (Stateless)

#### 2.4 Implémentation JAX-RS
**Tâches:**
- [ ] `AuthResource` (login, register)
- [ ] `RoomResource` (CRUD chambres)
- [ ] `BookingResource` (CRUD réservations)
- [ ] `PaymentResource` (paiements)
- [ ] `UserResource` (profil, gestion)
- [ ] Configuration CORS
- [ ] Gestion des exceptions

#### 2.5 Sécurité JWT
**Tâches:**
- [ ] Créer `JWTFilter`
- [ ] Implémenter génération token
- [ ] Validation token
- [ ] Gestion des rôles
- [ ] Secured endpoints

---

### PHASE 3: Nouvelles Fonctionnalités Backend (1 semaine)

#### 3.1 Quartz Scheduler
**Tâches:**
- [ ] Configuration Quartz
- [ ] Job: Rappel 24h avant réservation
- [ ] Job: Nettoyage réservations expirées
- [ ] Job: Rapport quotidien admin
- [ ] Job: Prédiction no-shows

**Exemple Job:**
```java
@Stateless
public class BookingReminderJob implements Job {
    @EJB
    private EmailServiceBean emailService;
    
    @Override
    public void execute(JobExecutionContext context) {
        // Envoyer rappels
    }
}
```

#### 3.2 JavaMail Integration
**Tâches:**
- [ ] Configuration SMTP
- [ ] Templates HTML emails
- [ ] Email confirmation réservation
- [ ] Email rappel
- [ ] Email annulation
- [ ] Génération QR Code (ZXing)
- [ ] Logs des emails envoyés

**Templates à créer:**
- `booking-confirmation.html`
- `booking-reminder.html`
- `booking-cancellation.html`

#### 3.3 Système de Paiement Simulé
**Tâches:**
- [ ] Créer entité `Payment`
- [ ] Mock Stripe API
- [ ] Validation numéro carte (Luhn algorithm)
- [ ] Génération transaction ID
- [ ] Logs sécurisés
- [ ] Statuts paiement (pending, completed, failed)
- [ ] Webhook simulation

#### 3.4 WebSocket pour Temps Réel
**Tâches:**
- [ ] Configuration WebSocket (JSR 356)
- [ ] Endpoint disponibilités temps réel
- [ ] Notification nouvelles réservations
- [ ] Update dashboard admin en temps réel

---

### PHASE 4: Frontend React - Extensions (4-5 jours)

#### 4.1 Intégration Paiement
**Tâches:**
- [ ] Composant `PaymentForm.jsx`
- [ ] Validation carte bancaire
- [ ] Intégration Stripe mock
- [ ] Page confirmation paiement
- [ ] Historique paiements

#### 4.2 Dashboard Admin Avancé
**Tâches:**
- [ ] Installer Chart.js ou Recharts
- [ ] Graphique taux d'occupation
- [ ] Graphique revenus mensuels
- [ ] Graphique tendances saisonnières
- [ ] Statistiques temps réel
- [ ] Export données (CSV/Excel)

**Composants:**
```jsx
- DashboardStats.jsx
- OccupancyChart.jsx
- RevenueChart.jsx
- SeasonalTrendsChart.jsx
- ExportButton.jsx
```

#### 4.3 Calendrier Temps Réel
**Tâches:**
- [ ] Améliorer composant calendrier
- [ ] WebSocket client
- [ ] Update automatique disponibilités
- [ ] Indicateurs visuels (disponible/occupé)
- [ ] Prévention double réservation

#### 4.4 Notifications & Emails
**Tâches:**
- [ ] Affichage QR code réservation
- [ ] Prévisualisation emails
- [ ] Notifications in-app
- [ ] Toast notifications

#### 4.5 GDPR Compliance
**Tâches:**
- [ ] Banner cookies
- [ ] Page politique confidentialité
- [ ] Formulaire consentement
- [ ] Export données personnelles
- [ ] Suppression compte (droit à l'oubli)

---

### PHASE 5: Documentation API (2 jours)

#### 5.1 Swagger/OpenAPI
**Tâches:**
- [ ] Configurer Swagger
- [ ] Annoter tous les endpoints
- [ ] Définir schémas
- [ ] Exemples requêtes/réponses
- [ ] Documentation authentification
- [ ] UI Swagger accessible

#### 5.2 Collection Postman
**Tâches:**
- [ ] Créer collection complète
- [ ] Variables d'environnement
- [ ] Tests automatisés
- [ ] Documentation inline
- [ ] Export collection

---

### PHASE 6: Tests (3-4 jours)

#### 6.1 Tests Backend (JUnit 5)
**Tâches:**
- [ ] Tests unitaires EJB
- [ ] Tests repositories
- [ ] Tests REST endpoints
- [ ] Tests sécurité
- [ ] Tests scheduler
- [ ] Tests email service
- [ ] Mock database (H2)

**Objectif:** Coverage > 70%

#### 6.2 Tests Frontend (Jest)
**Tâches:**
- [ ] Tests composants React
- [ ] Tests hooks personnalisés
- [ ] Tests intégration
- [ ] Tests E2E (optionnel - Cypress)
- [ ] Snapshot testing

---

### PHASE 7: Diagrammes UML (2 jours)

#### 7.1 PlantUML
**Tâches:**
- [ ] Installer PlantUML
- [ ] Diagramme cas d'utilisation
- [ ] Diagramme de classes
- [ ] Diagramme de séquence (réservation)
- [ ] Diagramme d'activités
- [ ] Diagramme de déploiement
- [ ] Export PNG/SVG

**Fichiers à créer:**
```
docs/uml/
├── use-case-diagram.puml
├── class-diagram.puml
├── sequence-booking.puml
├── activity-diagram.puml
└── deployment-diagram.puml
```

---

### PHASE 8: Dockerisation (2 jours)

#### 8.1 Backend Dockerfile
```dockerfile
FROM payara/server-full:5.2022.3-jdk11
COPY target/hotel-booking.war $DEPLOY_DIR
```

#### 8.2 Frontend Dockerfile
```dockerfile
FROM node:18-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
```

#### 8.3 Docker Compose
**Tâches:**
- [ ] Service MySQL
- [ ] Service Backend (GlassFish/Payara)
- [ ] Service Frontend (Nginx)
- [ ] Volumes persistants
- [ ] Network configuration
- [ ] Variables d'environnement

```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_DATABASE: hotel_booking
      MYSQL_ROOT_PASSWORD: root
    volumes:
      - mysql-data:/var/lib/mysql
  
  backend:
    build: ./backend-javaee
    ports:
      - "8080:8080"
    depends_on:
      - mysql
  
  frontend:
    build: ./frontend
    ports:
      - "3000:80"
    depends_on:
      - backend

volumes:
  mysql-data:
```

---

## 📋 Checklist Finale

### Livrables Requis
- [ ] API REST documentée (Swagger)
- [ ] Interface responsive (tests multi-navigateurs)
- [ ] Tests unitaires (JUnit + Jest)
- [ ] Diagrammes UML (PlantUML)
- [ ] Déploiement Dockerisé (docker-compose)
- [ ] README complet
- [ ] Guide d'installation
- [ ] Documentation utilisateur

### Fonctionnalités Obligatoires
- [ ] Interface réservation temps réel
- [ ] Gestion disponibilités
- [ ] Système paiement simulé
- [ ] Emails confirmation (avec QR codes)
- [ ] Tableau de bord gestionnaire
- [ ] Graphiques et analytics
- [ ] Export comptable

### Technologies Imposées
- [ ] Java EE 8
- [ ] EJB
- [ ] JAX-RS
- [ ] React
- [ ] Quartz Scheduler
- [ ] JavaMail
- [ ] MySQL
- [ ] Docker

---

## 🚀 Commandes Rapides

### Backend
```bash
# Build
mvn clean install

# Run (GlassFish)
asadmin deploy target/hotel-booking.war

# Tests
mvn test
```

### Frontend
```bash
# Install
npm install

# Dev
npm run dev

# Build
npm run build

# Tests
npm test
```

### Docker
```bash
# Build & Run
docker-compose up --build

# Stop
docker-compose down

# Logs
docker-compose logs -f
```

---

## 📊 Estimation Temps Total

| Phase | Durée Estimée |
|-------|---------------|
| Phase 1: Setup | 2-3 jours |
| Phase 2: Backend Java EE | 7 jours |
| Phase 3: Nouvelles fonctionnalités | 7 jours |
| Phase 4: Frontend extensions | 4-5 jours |
| Phase 5: Documentation API | 2 jours |
| Phase 6: Tests | 3-4 jours |
| Phase 7: UML | 2 jours |
| Phase 8: Docker | 2 jours |
| **TOTAL** | **29-35 jours** |

---

## 💡 Conseils

1. **Commencez par tester le projet actuel** pour comprendre son fonctionnement
2. **Créez une branche Git** pour chaque phase
3. **Committez régulièrement** avec des messages clairs
4. **Documentez au fur et à mesure** (ne pas attendre la fin)
5. **Testez chaque fonctionnalité** avant de passer à la suivante
6. **Demandez des reviews** de code si possible

---

## 🆘 Ressources Utiles

- [Java EE 8 Tutorial](https://javaee.github.io/tutorial/)
- [JAX-RS Documentation](https://eclipse-ee4j.github.io/jersey/)
- [Quartz Scheduler Guide](http://www.quartz-scheduler.org/documentation/)
- [JavaMail API Guide](https://javaee.github.io/javamail/docs/api/)
- [React Documentation](https://react.dev/)
- [Docker Documentation](https://docs.docker.com/)
- [PlantUML Guide](https://plantuml.com/)
