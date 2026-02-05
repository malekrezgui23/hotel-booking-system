# 🔀 Git Workflow - Bonnes Pratiques

## 📌 Structure des Branches

```
main (production)
  ├── develop (développement)
  │   ├── feature/java-ee-migration
  │   ├── feature/payment-system
  │   ├── feature/email-notifications
  │   ├── feature/quartz-scheduler
  │   ├── feature/dashboard-analytics
  │   └── feature/docker-deployment
  └── hotfix/* (corrections urgentes)
```

---

## 🚀 Initialisation

### 1. Configuration Git Initiale

```bash
# Configurer votre identité
git config --global user.name "Votre Nom"
git config --global user.email "votre.email@example.com"

# Vérifier la configuration
git config --list
```

### 2. Créer un Nouveau Repository

```bash
# Option A: Créer un nouveau repo pour votre projet
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot
rm -rf .git  # Supprimer l'historique du projet original
git init
git add .
git commit -m "Initial commit: Cloned base project"

# Créer un repo sur GitHub/GitLab et le lier
git remote add origin https://github.com/votre-username/hotel-booking-javaee.git
git branch -M main
git push -u origin main
```

---

## 🌿 Workflow de Développement

### 1. Créer la Branche Develop

```bash
# Créer et basculer sur develop
git checkout -b develop
git push -u origin develop
```

### 2. Travailler sur une Fonctionnalité

```bash
# Créer une branche feature depuis develop
git checkout develop
git pull origin develop
git checkout -b feature/java-ee-migration

# Faire vos modifications...
# Ajouter les fichiers modifiés
git add .

# Commiter avec un message clair
git commit -m "feat: Add Java EE 8 project structure with EJB and JAX-RS"

# Pousser la branche
git push -u origin feature/java-ee-migration
```

### 3. Merger une Fonctionnalité

```bash
# Retourner sur develop
git checkout develop

# Merger la feature
git merge feature/java-ee-migration

# Pousser develop
git push origin develop

# Supprimer la branche feature (optionnel)
git branch -d feature/java-ee-migration
git push origin --delete feature/java-ee-migration
```

---

## 📝 Convention de Commits

Utilisez des messages de commit clairs et structurés:

### Format
```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types
- `feat`: Nouvelle fonctionnalité
- `fix`: Correction de bug
- `docs`: Documentation
- `style`: Formatage, point-virgules manquants, etc.
- `refactor`: Refactoring du code
- `test`: Ajout de tests
- `chore`: Maintenance, dépendances, etc.

### Exemples

```bash
# Nouvelle fonctionnalité
git commit -m "feat(backend): Add EJB for room management"

# Correction de bug
git commit -m "fix(frontend): Fix booking date validation"

# Documentation
git commit -m "docs: Add API documentation with Swagger"

# Tests
git commit -m "test(booking): Add unit tests for booking service"

# Refactoring
git commit -m "refactor(auth): Improve JWT token validation"

# Configuration
git commit -m "chore: Update Maven dependencies"
```

---

## 🔍 Commandes Git Utiles

### Statut et Historique

```bash
# Voir le statut
git status

# Voir l'historique
git log --oneline --graph --all

# Voir les différences
git diff

# Voir les différences d'un fichier spécifique
git diff src/main/java/com/hotel/service/BookingService.java
```

### Annuler des Modifications

```bash
# Annuler les modifications d'un fichier (non stagé)
git checkout -- fichier.java

# Annuler tous les fichiers non stagés
git checkout -- .

# Retirer un fichier du staging
git reset HEAD fichier.java

# Annuler le dernier commit (garde les modifications)
git reset --soft HEAD~1

# Annuler le dernier commit (supprime les modifications)
git reset --hard HEAD~1
```

### Branches

```bash
# Lister toutes les branches
git branch -a

# Créer une nouvelle branche
git branch feature/new-feature

# Basculer sur une branche
git checkout feature/new-feature

# Créer et basculer en une commande
git checkout -b feature/new-feature

# Supprimer une branche locale
git branch -d feature/old-feature

# Supprimer une branche distante
git push origin --delete feature/old-feature

# Renommer une branche
git branch -m old-name new-name
```

### Synchronisation

```bash
# Récupérer les changements sans merger
git fetch origin

# Récupérer et merger
git pull origin develop

# Pousser les changements
git push origin feature/my-feature

# Pousser tous les tags
git push --tags
```

### Stash (Mettre de côté)

```bash
# Mettre de côté les modifications
git stash

# Lister les stash
git stash list

# Appliquer le dernier stash
git stash apply

# Appliquer et supprimer le stash
git stash pop

# Supprimer un stash
git stash drop stash@{0}
```

---

## 🏷️ Tags et Versions

### Créer des Tags

```bash
# Tag léger
git tag v1.0.0

# Tag annoté (recommandé)
git tag -a v1.0.0 -m "Version 1.0.0 - Initial release with Java EE 8"

# Pousser un tag
git push origin v1.0.0

# Pousser tous les tags
git push --tags

# Lister les tags
git tag -l
```

### Versions Sémantiques

```
v1.0.0
 │ │ │
 │ │ └─ PATCH: Corrections de bugs
 │ └─── MINOR: Nouvelles fonctionnalités (rétrocompatible)
 └───── MAJOR: Changements majeurs (non rétrocompatible)
```

**Exemples:**
- `v1.0.0` - Release initiale
- `v1.1.0` - Ajout du système de paiement
- `v1.1.1` - Correction bug paiement
- `v2.0.0` - Migration complète vers Java EE 8

---

## 🔄 Workflow Complet - Exemple

### Scénario: Ajouter le système de paiement

```bash
# 1. Partir de develop à jour
git checkout develop
git pull origin develop

# 2. Créer la branche feature
git checkout -b feature/payment-system

# 3. Développer la fonctionnalité
# ... coder ...

# 4. Commiter régulièrement
git add src/main/java/com/hotel/service/PaymentService.java
git commit -m "feat(payment): Add PaymentService EJB"

git add src/main/java/com/hotel/rest/PaymentResource.java
git commit -m "feat(payment): Add REST endpoint for payments"

git add src/test/java/com/hotel/service/PaymentServiceTest.java
git commit -m "test(payment): Add unit tests for PaymentService"

# 5. Pousser la branche
git push -u origin feature/payment-system

# 6. Créer une Pull Request sur GitHub/GitLab
# (via l'interface web)

# 7. Après review et approbation, merger dans develop
git checkout develop
git pull origin develop
git merge feature/payment-system
git push origin develop

# 8. Supprimer la branche feature
git branch -d feature/payment-system
git push origin --delete feature/payment-system

# 9. Créer un tag si c'est une release
git tag -a v1.1.0 -m "Version 1.1.0 - Add payment system"
git push origin v1.1.0
```

---

## 🚨 Situations d'Urgence

### Hotfix en Production

```bash
# 1. Créer une branche hotfix depuis main
git checkout main
git pull origin main
git checkout -b hotfix/critical-bug

# 2. Corriger le bug
# ... fix ...

# 3. Commiter
git commit -am "fix: Critical security vulnerability in authentication"

# 4. Merger dans main ET develop
git checkout main
git merge hotfix/critical-bug
git push origin main

git checkout develop
git merge hotfix/critical-bug
git push origin develop

# 5. Tag la nouvelle version
git tag -a v1.0.1 -m "Hotfix: Security patch"
git push origin v1.0.1

# 6. Supprimer la branche hotfix
git branch -d hotfix/critical-bug
```

### Résoudre des Conflits

```bash
# Lors d'un merge avec conflits
git merge feature/my-feature
# CONFLICT (content): Merge conflict in src/main/java/...

# 1. Voir les fichiers en conflit
git status

# 2. Éditer les fichiers et résoudre les conflits
# Chercher les marqueurs: <<<<<<<, =======, >>>>>>>

# 3. Marquer comme résolu
git add fichier-resolu.java

# 4. Finaliser le merge
git commit -m "merge: Resolve conflicts in feature/my-feature"
```

---

## 📋 .gitignore Recommandé

Créez un fichier `.gitignore` à la racine:

```gitignore
# Java
*.class
*.jar
*.war
*.ear
target/
*.log

# Maven
.mvn/
mvnw
mvnw.cmd

# IDE
.idea/
*.iml
.vscode/
.settings/
.project
.classpath

# Node
node_modules/
npm-debug.log
dist/
build/

# OS
.DS_Store
Thumbs.db

# Application
application-local.properties
*.env
logs/

# Database
*.db
*.sqlite

# Uploads
uploads/
temp/
```

---

## 🎯 Checklist Avant Chaque Commit

- [ ] Code compile sans erreur
- [ ] Tests passent
- [ ] Pas de code commenté inutile
- [ ] Pas de console.log() ou System.out.println() de debug
- [ ] Fichiers sensibles exclus (.env, passwords, etc.)
- [ ] Message de commit clair et descriptif
- [ ] Code formaté correctement

---

## 📚 Ressources

- [Git Documentation](https://git-scm.com/doc)
- [GitHub Flow](https://guides.github.com/introduction/flow/)
- [Conventional Commits](https://www.conventionalcommits.org/)
- [Semantic Versioning](https://semver.org/)

---

## 💡 Conseils

1. **Commitez souvent** - Petits commits fréquents > gros commits rares
2. **Messages clairs** - Expliquez le "pourquoi", pas le "quoi"
3. **Branches courtes** - Mergez rapidement pour éviter les conflits
4. **Pull avant Push** - Toujours synchroniser avant de pousser
5. **Review de code** - Utilisez les Pull Requests pour la qualité
6. **Backup** - Poussez régulièrement sur le remote

---

## 🎉 Bonne Pratique Git = Projet Réussi!

Un bon workflow Git facilite la collaboration et évite les problèmes. Prenez le temps de bien l'utiliser! 🚀
