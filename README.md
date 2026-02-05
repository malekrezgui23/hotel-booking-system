# 🏨 Plateforme de Réservation en Ligne - Hotel Booking System

> Système de réservation dynamique pour hôtel/restaurant avec fonctionnalités temps réel, paiement sécurisé et conformité GDPR

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![React](https://img.shields.io/badge/React-18.2-blue.svg)](https://reactjs.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.0-green.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-Academic-yellow.svg)]()

---

## 📋 Table des Matières

- [À Propos](#-à-propos)
- [Fonctionnalités](#-fonctionnalités)
- [Technologies](#-technologies)
- [Architecture](#-architecture)
- [Installation](#-installation)
- [Documentation](#-documentation)
- [Roadmap](#-roadmap)
- [Contributeurs](#-contributeurs)

---

## 🎯 À Propos

Ce projet est une **plateforme de réservation en ligne** développée dans le cadre d'un projet académique. L'objectif est de créer un système complet de gestion de réservations pour hôtels et restaurants, avec des fonctionnalités avancées:

- ✅ Réservation en temps réel
- ✅ Gestion des disponibilités
- ✅ Système de paiement sécurisé (simulé)
- ✅ Notifications par email avec QR codes
- ✅ Tableau de bord analytique
- ✅ Conformité GDPR

### 🎓 Contexte Académique

**Projet:** Plateforme de Réservation en Ligne  
**Technologies Imposées:** Java EE 8, JAX-RS, React, Quartz, JavaMail  
**Base:** Projet GitHub cloné et étendu

---

## ✨ Fonctionnalités

### 🔐 Authentification & Autorisation
- Inscription/Connexion sécurisée
- JWT Token Authentication
- Gestion des rôles (Admin/User)
- Profil utilisateur

### 🏨 Gestion des Chambres
- CRUD complet (Admin)
- Upload d'images
- Types de chambres multiples
- Filtrage et recherche avancée
- Pagination
- Carousel d'images

### 📅 Système de Réservation
- Interface de réservation intuitive
- Calendrier interactif
- Vérification disponibilités en temps réel
- Calcul automatique des prix
- Confirmation instantanée
- Historique des réservations
- Annulation de réservation

### 💳 Paiement (À venir)
- Passerelle de paiement simulée (Stripe)
- Validation de cartes bancaires
- Logs sécurisés des transactions
- Historique des paiements

### 📧 Notifications Email (À venir)
- Confirmation de réservation
- Rappels automatiques (24h avant)
- Notifications d'annulation
- QR Codes pour check-in
- Templates HTML personnalisés

### 📊 Dashboard Admin (À venir)
- Graphiques de taux d'occupation
- Analyse des revenus
- Tendances saisonnières
- Statistiques en temps réel
- Export comptable (CSV/Excel)

### ⏰ Automatisation (À venir)
- Quartz Scheduler
- Rappels automatiques
- Nettoyage des réservations expirées
- Rapports périodiques

### 🔒 Conformité GDPR (À venir)
- Consentement cookies
- Politique de confidentialité
- Droit à l'oubli
- Export des données personnelles

---

## 🛠️ Technologies

### Backend (Actuel - Spring Boot)
- **Java 17**
- **Spring Boot 3.3.0**
- **Spring Security** (JWT)
- **Spring Data JPA** + Hibernate
- **MySQL 8.0**
- **Maven**
- **Lombok**

### Backend (Cible - Java EE 8)
- **Java EE 8**
- **EJB 3.2** (Enterprise Java Beans)
- **JAX-RS 2.1** (REST API)
- **CDI 2.0** (Contexts and Dependency Injection)
- **JPA 2.2** + Hibernate
- **Quartz Scheduler**
- **JavaMail API**
- **GlassFish 5.1** / **Payara Server**

### Frontend
- **React 18.2.0**
- **Vite** (Build tool)
- **React Router DOM 6.23.1**
- **Axios** (HTTP client)
- **Bootstrap 5.3.2**
- **React Bootstrap**
- **Chart.js** / **Recharts** (À venir)
- **React Icons**
- **React Date Range**

### Base de Données
- **MySQL 8.0**
- **JPA/Hibernate** (ORM)

### DevOps
- **Docker** (À venir)
- **Docker Compose** (À venir)
- **Git** (Version control)

### Documentation
- **Swagger/OpenAPI 3.0** (À venir)
- **PlantUML** (Diagrammes UML)
- **Postman** (Collection API)

### Tests
- **JUnit 5** (Backend)
- **Mockito** (Mocking)
- **Jest** (Frontend)
- **React Testing Library**

---

## 🏗️ Architecture

### Architecture Actuelle (Spring Boot)

```
┌─────────────────────────────────────────────────────────┐
│                    Frontend (React)                      │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐              │
│  │  Pages   │  │Components│  │  Utils   │              │
│  └──────────┘  └──────────┘  └──────────┘              │
└─────────────────────────────────────────────────────────┘
                         │ HTTP/REST
                         ▼
┌─────────────────────────────────────────────────────────┐
│              Backend (Spring Boot)                       │
│  ┌──────────────────────────────────────────────────┐  │
│  │           REST Controllers                        │  │
│  │  (Auth, Room, Booking, User)                     │  │
│  └──────────────────────────────────────────────────┘  │
│                         │                                │
│  ┌──────────────────────────────────────────────────┐  │
│  │           Services (Business Logic)              │  │
│  └──────────────────────────────────────────────────┘  │
│                         │                                │
│  ┌──────────────────────────────────────────────────┐  │
│  │           Repositories (JPA)                     │  │
│  └──────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│                  MySQL Database                          │
└─────────────────────────────────────────────────────────┘
```

### Architecture Cible (Java EE 8)

```
┌─────────────────────────────────────────────────────────┐
│                    Frontend (React)                      │
└─────────────────────────────────────────────────────────┘
                         │ HTTP/REST
                         ▼
┌─────────────────────────────────────────────────────────┐
│              Backend (Java EE 8)                         │
│  ┌──────────────────────────────────────────────────┐  │
│  │        JAX-RS Resources (REST API)               │  │
│  └──────────────────────────────────────────────────┘  │
│                         │                                │
│  ┌──────────────────────────────────────────────────┐  │
│  │        EJB Session Beans (Business Logic)        │  │
│  │  - Stateless Beans                               │  │
│  │  - Message-Driven Beans                          │  │
│  └──────────────────────────────────────────────────┘  │
│                         │                                │
│  ┌──────────────────────────────────────────────────┐  │
│  │        JPA Entities & Repositories               │  │
│  └──────────────────────────────────────────────────┘  │
│                                                          │
│  ┌──────────────────────────────────────────────────┐  │
│  │        Quartz Scheduler (Jobs)                   │  │
│  └──────────────────────────────────────────────────┘  │
│                                                          │
│  ┌──────────────────────────────────────────────────┐  │
│  │        JavaMail Service                          │  │
│  └──────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│                  MySQL Database                          │
└─────────────────────────────────────────────────────────┘
```

---

## 🚀 Installation

### Prérequis

- Java 17+
- Node.js 18+
- MySQL 8.0
- Maven 3.6+
- Git

### Guide Rapide

```bash
# 1. Cloner le repository
git clone <votre-repo-url>
cd hotel-booking-system

# 2. Configurer MySQL
mysql -u root -p
CREATE DATABASE hotel_booking;

# 3. Configurer le backend
cd backend/HotelBookingApplication
# Éditer src/main/resources/application.properties
./mvnw spring-boot:run

# 4. Configurer le frontend
cd ../../frontend/Hotel-booking-application
npm install
npm run dev
```

**Pour plus de détails, consultez:** [QUICK_START.md](./QUICK_START.md)

---

## 📚 Documentation

### Guides Disponibles

- 📖 [**QUICK_START.md**](./QUICK_START.md) - Guide de démarrage rapide
- 📋 [**PROJECT_OVERVIEW.md**](./PROJECT_OVERVIEW.md) - Vue d'ensemble du projet
- 🗺️ [**ACTION_PLAN.md**](./ACTION_PLAN.md) - Plan d'action détaillé
- 🔀 [**GIT_WORKFLOW.md**](./GIT_WORKFLOW.md) - Workflow Git et bonnes pratiques

### API Documentation (À venir)

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`

### Diagrammes UML (À venir)

- Cas d'utilisation
- Diagramme de classes
- Diagramme de séquence
- Diagramme d'activités

---

## 🗺️ Roadmap

### ✅ Phase 1: Setup & Configuration (Terminé)
- [x] Cloner le projet de base
- [x] Analyser l'architecture
- [x] Créer la documentation

### 🔄 Phase 2: Migration Java EE 8 (En cours)
- [ ] Créer projet Java EE 8
- [ ] Migrer les entités JPA
- [ ] Créer les EJB
- [ ] Implémenter JAX-RS
- [ ] Configurer la sécurité JWT

### 📅 Phase 3: Nouvelles Fonctionnalités (Planifié)
- [ ] Intégrer Quartz Scheduler
- [ ] Implémenter JavaMail
- [ ] Système de paiement simulé
- [ ] Dashboard avec graphiques
- [ ] WebSocket temps réel

### 🧪 Phase 4: Tests & Documentation (Planifié)
- [ ] Tests unitaires (JUnit)
- [ ] Tests frontend (Jest)
- [ ] Documentation API (Swagger)
- [ ] Diagrammes UML (PlantUML)

### 🐳 Phase 5: Déploiement (Planifié)
- [ ] Dockerisation
- [ ] Docker Compose
- [ ] Documentation déploiement

---

## 👥 Contributeurs

### Équipe de Développement

- **Votre Nom** - Développeur Principal
- **Projet Original** - [Avinash4231](https://github.com/Avinash4231/Hotel-Booking-application-using-ReactJS-and-SpringBoot)

---

## 📄 Licence

Ce projet est développé dans un cadre académique.

---

## 🙏 Remerciements

- Projet de base: [Avinash4231/Hotel-Booking-application](https://github.com/Avinash4231/Hotel-Booking-application-using-ReactJS-and-SpringBoot)
- Spring Boot Community
- React Community
- Java EE Community

---

## 📞 Contact

Pour toute question concernant ce projet académique, veuillez contacter l'équipe de développement.

---

## 🎓 Contexte Académique

Ce projet est réalisé dans le cadre d'un cursus universitaire et respecte les contraintes suivantes:

- **Technologies imposées:** Java EE 8, EJB, JAX-RS, React, Quartz, JavaMail
- **Livrables requis:** API REST documentée, Interface responsive, Tests unitaires, Diagrammes UML, Déploiement Docker
- **Objectif pédagogique:** Maîtriser le développement full-stack avec Java EE et React

---

<div align="center">

**⭐ Si ce projet vous aide, n'hésitez pas à lui donner une étoile! ⭐**

Made with ❤️ for Academic Excellence

</div>
