# 🔐 Firebase Authentication — Android (Java)

Guide complet pour intégrer Firebase Authentication dans une application Android avec inscription et connexion par email/mot de passe.

---

## 📋 Table des matières

1. [Étape 1 : Créer un projet Firebase](#étape-1--créer-un-projet-firebase)
2. [Étape 2 : Ajouter l'application Android au projet Firebase](#étape-2--ajouter-lapplication-android-au-projet-firebase)
3. [Étape 3 : Configuration de Firebase dans Android Studio](#étape-3--configuration-de-firebase-dans-android-studio)
4. [Étape 4 : Activer Email/Password Authentication](#étape-4--activer-emailpassword-authentication)
5. [Étape 5 : Implémentation du code d'inscription (Register)](#étape-5--implémentation-du-code-dinscription-register)
6. [Étape 6 : Implémentation du code de connexion (Login)](#étape-6--implémentation-du-code-de-connexion-login)
7. [Code complet](#code-complet)

---

## 🎯 Étape 1 : Créer un projet Firebase

1. Aller sur [https://console.firebase.google.com](https://console.firebase.google.com)
2. Cliquer sur **"Ajouter un projet"**
3. Donner un nom au projet (exemple : `QuizApplication`)
4. Désactiver Google Analytics (optionnel, pas obligatoire pour ce tutoriel)
5. Cliquer sur **"Créer le projet"**
6. Attendre la fin de la création du projet

![Créer un nouveau projet Firebase](images/img.png)

---

## 📱 Étape 2 : Ajouter l'application Android au projet Firebase

1. Dans le projet Firebase, cliquer sur **l'icône Android** (⚡ Ajouter une application)
2. Entrer le **nom du package** de votre application Android
   ```
   Exemple : com.example.quiz_application
   ```
   > ⚠️ **Important :** Le nom du package doit correspondre exactement à celui défini dans votre fichier `AndroidManifest.xml`

3. Télécharger le fichier **`google-services.json`**
4. Placer ce fichier dans le dossier `app/` de votre projet Android Studio
   ```
   MonProjet/
   └── app/
       └── google-services.json  ← Ici
   ```

5. Suivre les instructions de configuration Gradle (voir étape suivante)

---

## ⚙️ Étape 3 : Configuration de Firebase dans Android Studio

### 3.1 Configuration du fichier Gradle racine

Ouvrir le fichier **`build.gradle.kts`** (niveau **projet**, le premier fichier Gradle) :

![Premier fichier Gradle](images/img_1.png)

Ajouter le plugin Google Services :

```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    id("com.google.gms.google-services") version "4.4.4" apply false  // ← AJOUTER
}
```

---

### 3.2 Configuration du fichier Gradle de l'application

Ouvrir le fichier **`build.gradle.kts`** (niveau **app**, le deuxième fichier Gradle) :

![Deuxième fichier Gradle](images/img_2.png)

**En haut du fichier**, ajouter le plugin :

```kotlin
plugins {
    id("com.android.application")
    id("com.google.gms.google-services")  // ← AJOUTER cette ligne
}
```

**Dans la section `dependencies`**, ajouter les dépendances Firebase :

```kotlin
dependencies {
    // ... autres dépendances existantes ...
    
    // Firebase BOM (Bill of Materials) — gère les versions automatiquement
    implementation(platform("com.google.firebase:firebase-bom:34.13.0"))
    
    // Firebase Analytics (optionnel mais recommandé)
    implementation("com.google.firebase:firebase-analytics")
    
    // Firebase Authentication — pour l'inscription et la connexion
    implementation("com.google.firebase:firebase-auth:24.1.0")
}
```

> 💡 **Note :** Toutes ces configurations sont fournies automatiquement par Firebase lors de la création de l'application.

---

### 3.3 Synchroniser le projet

Après avoir modifié les fichiers Gradle :

1. Cliquer sur **"Sync Now"** dans la barre de notification Android Studio
2. Attendre la fin de la synchronisation
3. Vérifier qu'il n'y a pas d'erreurs dans l'onglet "Build"

---

## 🔓 Étape 4 : Activer Email/Password Authentication

1. Retourner dans la **Firebase Console** → [https://console.firebase.google.com](https://console.firebase.google.com)
2. Sélectionner votre projet
3. Dans le menu de gauche, cliquer sur **"Authentication"**
4. Aller dans l'onglet **"Sign-in method"**
5. Cliquer sur **"Email/Password"**
6. **Activer** l'option et cliquer sur **"Enregistrer"**

> ⚠️ **Important :** Sans cette activation, votre application ne pourra pas créer de comptes utilisateur par email/mot de passe.

---

## 📝 Étape 5 : Implémentation du code d'inscription (Register)

### 5.1 Déclaration de l'objet FirebaseAuth

Dans votre classe `Register.java`, déclarer l'objet Firebase Authentication :

```java
public class Register extends AppCompatActivity {
    EditText email;
    EditText password;
    Button register;
    
    FirebaseAuth myAuth;  // ← ATTENTION : Variable globale pour Firebase Auth
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // ... (code existant)
    }
}
```

---

### 5.2 Initialisation de Firebase dans onCreate()

**Dans la méthode `onCreate()`**, initialiser Firebase **AVANT** `setContentView()` :

```java
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    
    // ← ATTENTION : Initialiser Firebase avant tout
    FirebaseApp.initializeApp(getApplicationContext());
    
    EdgeToEdge.enable(this);
    setContentView(R.layout.activity_register);
    
    // Lier les vues XML aux variables Java
    email = findViewById(R.id.emailId);
    password = findViewById(R.id.passwordId);
    register = findViewById(R.id.btnRegister);
    
    // ← ATTENTION : Obtenir l'instance de FirebaseAuth (Singleton)
    myAuth = FirebaseAuth.getInstance();
    
    // Gestion du clic sur le bouton d'inscription
    register.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String emailText = email.getText().toString();
            String passwordText = password.getText().toString();
            
            // Appel de la méthode d'inscription
            signUp(emailText, passwordText);
        }
    });
}
```

---

### 5.3 Méthode signUp() — Créer un compte utilisateur

Créer la méthode `signUp()` qui utilise Firebase pour créer un compte :

```java
public void signUp(String email, String password) {
    // Appel de la méthode Firebase pour créer un utilisateur
    myAuth.createUserWithEmailAndPassword(email, password)
        .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                
                // ← Vérification si la création du compte a réussi
                if (task.isSuccessful()) {
                    // Succès : afficher un message et rediriger vers la page d'accueil
                    Toast.makeText(Register.this, 
                        "Création de compte réussie !", 
                        Toast.LENGTH_SHORT).show();
                    
                    Intent intent = new Intent(getApplicationContext(), Home.class);
                    startActivity(intent);
                    
                } else {
                    // Échec : afficher un message d'erreur
                    Toast.makeText(Register.this, 
                        "Échec de création de compte. Vérifiez vos informations.", 
                        Toast.LENGTH_SHORT).show();
                }
            }
        });
}
```

---

### 5.4 Explications du code

| Ligne de code | Explication |
|---------------|-------------|
| `FirebaseAuth myAuth;` | Déclaration d'une variable globale pour gérer l'authentification |
| `FirebaseApp.initializeApp(...)` | Initialise Firebase dans l'application (à faire UNE SEULE FOIS) |
| `myAuth = FirebaseAuth.getInstance()` | Récupère l'instance unique de FirebaseAuth (pattern Singleton) |
| `createUserWithEmailAndPassword(...)` | Méthode Firebase qui crée un nouveau compte utilisateur |
| `addOnCompleteListener(...)` | Callback appelé lorsque l'opération est terminée (succès ou échec) |
| `task.isSuccessful()` | Vérifie si la création du compte a réussi |
| `startActivity(intent)` | Redirige l'utilisateur vers la page d'accueil après inscription |

---

## 🔑 Étape 6 : Implémentation du code de connexion (Login)

La logique de connexion est similaire à l'inscription, mais utilise la méthode `signInWithEmailAndPassword()` au lieu de `createUserWithEmailAndPassword()`.

### Code de la méthode login()

```java
public void login(String email, String password) {
    myAuth.signInWithEmailAndPassword(email, password)
        .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                
                if (task.isSuccessful()) {
                    // Connexion réussie
                    Toast.makeText(Login.this, 
                        "Connexion réussie !", 
                        Toast.LENGTH_SHORT).show();
                    
                    Intent intent = new Intent(getApplicationContext(), Home.class);
                    startActivity(intent);
                    
                } else {
                    // Échec de connexion
                    Toast.makeText(Login.this, 
                        "Email ou mot de passe incorrect.", 
                        Toast.LENGTH_SHORT).show();
                }
            }
        });
}
```

### Différence entre signUp() et login()

| Méthode | Utilisation |
|---------|-------------|
| `createUserWithEmailAndPassword()` | **Inscription** — Crée un nouveau compte dans Firebase |
| `signInWithEmailAndPassword()` | **Connexion** — Authentifie un utilisateur existant |

---

## 💻 Code complet

### Register.java (Code complet)

```java
package com.example.firebase_auth_test;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class Register extends AppCompatActivity {
    
    // Déclaration des vues
    EditText email;
    EditText password;
    Button register;
    
    // Instance Firebase Authentication
    FirebaseAuth myAuth;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialisation de Firebase
        FirebaseApp.initializeApp(getApplicationContext());
        
        setContentView(R.layout.activity_register);
        
        // Configuration des marges système
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Liaison des vues XML
        email = findViewById(R.id.emailId);
        password = findViewById(R.id.passwordId);
        register = findViewById(R.id.btnRegister);
        
        // Obtenir l'instance de FirebaseAuth
        myAuth = FirebaseAuth.getInstance();
        
        // Gestion du clic sur le bouton d'inscription
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String emailText = email.getText().toString().trim();
                String passwordText = password.getText().toString().trim();
                
                // Validation basique des champs
                if (emailText.isEmpty() || passwordText.isEmpty()) {
                    Toast.makeText(Register.this, 
                        "Veuillez remplir tous les champs", 
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Appel de la méthode d'inscription
                signUp(emailText, passwordText);
            }
        });
    }
    
    /**
     * Méthode pour créer un nouveau compte utilisateur avec Firebase
     * @param email Email de l'utilisateur
     * @param password Mot de passe de l'utilisateur
     */
    public void signUp(String email, String password) {
        myAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    
                    if (task.isSuccessful()) {
                        // Succès de la création du compte
                        Toast.makeText(Register.this, 
                            "Création de compte réussie !", 
                            Toast.LENGTH_SHORT).show();
                        
                        // Redirection vers la page d'accueil
                        Intent intent = new Intent(getApplicationContext(), Home.class);
                        startActivity(intent);
                        finish(); // Ferme l'activité d'inscription
                        
                    } else {
                        // Échec de la création du compte
                        String errorMessage = task.getException() != null 
                            ? task.getException().getMessage() 
                            : "Erreur inconnue";
                        
                        Toast.makeText(Register.this, 
                            "Échec : " + errorMessage, 
                            Toast.LENGTH_LONG).show();
                    }
                }
            });
    }
}
```

---

### Login.java (Code complet)

```java
package com.example.firebase_auth_test;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class Login extends AppCompatActivity {
    
    EditText email;
    EditText password;
    Button login;
    Button goToRegister;
    
    FirebaseAuth myAuth;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialisation de Firebase
        FirebaseApp.initializeApp(getApplicationContext());
        
        setContentView(R.layout.activity_login);
        
        // Liaison des vues
        email = findViewById(R.id.emailId);
        password = findViewById(R.id.passwordId);
        login = findViewById(R.id.btnLogin);
        goToRegister = findViewById(R.id.btnGoToRegister);
        
        // Instance Firebase
        myAuth = FirebaseAuth.getInstance();
        
        // Bouton de connexion
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String emailText = email.getText().toString().trim();
                String passwordText = password.getText().toString().trim();
                
                if (emailText.isEmpty() || passwordText.isEmpty()) {
                    Toast.makeText(Login.this, 
                        "Veuillez remplir tous les champs", 
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                
                signIn(emailText, passwordText);
            }
        });
        
        // Bouton pour aller vers l'inscription
        goToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), Register.class);
                startActivity(intent);
            }
        });
    }
    
    /**
     * Méthode pour connecter un utilisateur existant
     * @param email Email de l'utilisateur
     * @param password Mot de passe de l'utilisateur
     */
    public void signIn(String email, String password) {
        myAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    
                    if (task.isSuccessful()) {
                        // Connexion réussie
                        Toast.makeText(Login.this, 
                            "Connexion réussie !", 
                            Toast.LENGTH_SHORT).show();
                        
                        Intent intent = new Intent(getApplicationContext(), Home.class);
                        startActivity(intent);
                        finish();
                        
                    } else {
                        // Échec de connexion
                        String errorMessage = task.getException() != null 
                            ? task.getException().getMessage() 
                            : "Email ou mot de passe incorrect";
                        
                        Toast.makeText(Login.this, 
                            "Échec : " + errorMessage, 
                            Toast.LENGTH_LONG).show();
                    }
                }
            });
    }
}
```

---

## 📌 Points importants à retenir

### 1️⃣ Initialisation Firebase
```java
FirebaseApp.initializeApp(getApplicationContext());
```
- ✅ À appeler **UNE SEULE FOIS** dans `onCreate()`
- ✅ **AVANT** `setContentView()`
- ⚠️ Si oublié → erreur `FirebaseApp not initialized`

---

### 2️⃣ Instance FirebaseAuth (Singleton)
```java
myAuth = FirebaseAuth.getInstance();
```
- Pattern Singleton : une seule instance pour toute l'application
- À récupérer **après** `FirebaseApp.initializeApp()`

---

### 3️⃣ Différence inscription vs connexion

| Action | Méthode Firebase | Résultat |
|--------|------------------|----------|
| **Inscription** | `createUserWithEmailAndPassword()` | Crée un nouveau compte dans Firebase |
| **Connexion** | `signInWithEmailAndPassword()` | Authentifie un utilisateur existant |

---

### 4️⃣ Gestion des erreurs courantes

| Code d'erreur Firebase | Signification | Solution |
|------------------------|---------------|----------|
| `email-already-in-use` | Email déjà utilisé | Demander à l'utilisateur de se connecter |
| `invalid-email` | Format email invalide | Vérifier le format (@, domaine) |
| `weak-password` | Mot de passe trop faible | Minimum 6 caractères requis par Firebase |
| `user-not-found` | Utilisateur inexistant | Proposer de créer un compte |
| `wrong-password` | Mot de passe incorrect | Demander de réessayer |

---

### 5️⃣ Validation des champs (recommandé)

Avant d'appeler Firebase, toujours vérifier :

```java
if (email.isEmpty() || password.isEmpty()) {
    Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
    return;
}

if (password.length() < 6) {
    Toast.makeText(this, "Le mot de passe doit contenir au moins 6 caractères", Toast.LENGTH_SHORT).show();
    return;
}
```

---

## 🎯 Checklist de vérification

Avant de tester l'application, vérifier que :

- ✅ Le fichier `google-services.json` est dans le dossier `app/`
- ✅ Les plugins Gradle sont ajoutés (projet + app)
- ✅ Les dépendances Firebase sont ajoutées
- ✅ Le projet est synchronisé (`Sync Now`)
- ✅ Email/Password est activé dans Firebase Console
- ✅ `FirebaseApp.initializeApp()` est appelé dans `onCreate()`
- ✅ Les champs email et password sont correctement liés avec `findViewById()`
- ✅ Les méthodes `signUp()` et `signIn()` sont appelées au bon moment

---

## 🚀 Tester l'application

### Test d'inscription
1. Lancer l'application
2. Aller sur la page Register
3. Entrer un email valide (exemple : `test@example.com`)
4. Entrer un mot de passe (minimum 6 caractères)
5. Cliquer sur "S'inscrire"
6. **Résultat attendu :** Toast "Création de compte réussie !" + redirection vers Home

### Vérification dans Firebase Console
1. Aller dans Firebase Console → Authentication → Users
2. **Vous devez voir** l'utilisateur créé avec son email

### Test de connexion
1. Relancer l'application
2. Aller sur la page Login
3. Entrer les mêmes identifiants
4. Cliquer sur "Se connecter"
5. **Résultat attendu :** Toast "Connexion réussie !" + redirection vers Home

---

## ⚠️ Erreurs courantes et solutions

| Erreur | Cause | Solution |
|--------|-------|----------|
| `FirebaseApp not initialized` | Firebase pas initialisé | Ajouter `FirebaseApp.initializeApp()` dans `onCreate()` |
| `google-services.json` manquant | Fichier JSON pas téléchargé | Télécharger depuis Firebase Console et placer dans `app/` |
| Plugin Google Services manquant | Configuration Gradle incomplète | Ajouter `id("com.google.gms.google-services")` |
| `The email address is badly formatted` | Format email invalide | Vérifier que l'email contient `@` et un domaine |
| `The given password is invalid` | Mot de passe < 6 caractères | Firebase exige minimum 6 caractères |

---

## 📚 Ressources supplémentaires

- [Documentation officielle Firebase Android](https://firebase.google.com/docs/auth/android/start)
- [Gestion des erreurs Firebase Auth](https://firebase.google.com/docs/reference/android/com/google/firebase/auth/FirebaseAuthException)
- [Bonnes pratiques Firebase Authentication](https://firebase.google.com/docs/auth/android/manage-users)

---

**Fin du guide Firebase Authentication Android** 🎉