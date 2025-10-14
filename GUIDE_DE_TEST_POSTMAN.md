# Guide de Test Postman pour VisApp Famiglia

## **Informations de Base**

- **Base URL**: `http://localhost:8080` (en fonction de ta configuration)
- **Port**: 8080
- **Base de données**: MySQL (port 3306)

## **Authentification**

### **1. Connexion (Login)**
```http
POST {{baseUrl}}/api/auth/login
Content-Type: application/json

{
  "email": "etudiant@test.com",
  "password": "password123"
}
---> Tu obtiens un jeton (token) que tu dois insérer ensuite dans les requêtes protégées pour récupérer les informations de profil

GET {{baseUrl}}/api/users/profile-user-connecte
```
**Réponse attendue:**
```json
{
  "id": "35353065-3834-3030-2d65-3239622d3431",
  "email": "etudiant@test.com",
  "roles": [
    "ROLE_ETUDIANT"
  ],
  "preferredLocale": "fr",
  "premiumActive": false,
  "emailVerified": true
}

```
### **2. Creer un compte (Register)**
```http
**2.1. Créer un compte utilisateur (étudiant)

POST {{baseUrl}}/api/auth/register/student
Content-Type: application/json

---> Entre les données de l'utilisateur dans le body de la requête POST puis exécute la requête
{
  "email": "nouveau.etudiant@test.com",
  "password": "password123",
  "confirmPassword": "password123",
  "firstName": "Jean",
  "lastName": "Dupont",
  "birthDate": "2000-05-15",
  "birthCountry": "Cameroun",
  "visaDepositCountry": "Italie",
  "currentStudyLevel": "BAC+2",
  "preferredLanguage": "fr",
  "languageCertificate": {
    "filename": "toefl_cert.pdf",
    "certificateType": "TOEFL",
    "level": "B2",
    "score": "85/120"
  }
}

```
**Réponse attendue:**
```json
---> La réponse attendue est une clé (token) qui sera utilisée pour obtenir les informations de l'utilisateur comme pour le login.
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlcyI........."
}
```
**Voici tous les détails pour tester les endpoints de dossier dans Postman :**
-------------------------------------------------------------------------------
Ordre de test recommandé :
1- Register → Créer le compte (ou login si le compte existe déjà)
2- Login → Obtenir le token JWT
3- Create Dossier → Créer un dossier (note l'ID retourné)
4- Get Dossier → Récupérer le dossier créé
5- Submit Dossier → Soumettre le dossier
-------------------------------------------------------------------
1. Créer un compte étudiant (si pas déjà fait)
2. Se connecter pour obtenir le JWT
3. Créer un dossier de visa : POST /api/dossiers
{
  "visaCountry": "Italie"
}
Réponse attendue :
{
  "id": "uuid-généré",
  "visaCountry": "Italie",
  "status": "DRAFT"
}

4. Récupérer un dossier par ID: GET /api/dossiers/{ID_DU_DOSSIER}
    Authorization: Bearer <TOKEN_JWT>
    
Réponse attendue :
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "visaCountry": "Italie",
  "status": "DRAFT"
}
5. Soumettre un dossier pour traitement: POST /api/dossiers/{ID_DU_DOSSIER}/submit
Authorization: Bearer <TOKEN_JWT>

{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "visaCountry": "Italie",
  "status": "SUBMITTED"
}
=========================================================================================
Endpoints documents — données de test rapides
-------------------------------------------------
Base URL: http://localhost:8087
Auth: JWT Bearer (obligatoire)
Max fichier: 1 MB
Types MIME acceptés: application/pdf, image/jpeg, image/png
DocumentType possibles: LANGUAGE_CERT, ADMISSION_RIEPILOGO, LANGUAGE_CERTIFICATE, VISA_SUPPORTING_DOC
Prefix actuel contrôleur: api/documents (c’est bien “7api”, pas “api”)
---------------------------------------------------------------------
1) Obtenir un token (se connecter)
POST http://localhost:8087/api/auth/login
Récupérer token pour l’Authorization.

2) Créer un dossier pour avoir un dossierId
POST http://localhost:8087/api/dossiers
Headers: Authorization: Bearer <TOKEN(token obtenu après login)>, Content-Type: application/json
Body: 
{ 
    "visaCountry": "France" 
}
Note l’id retourné, ex: dossierId = "df3bf0ed-77f8-451c-8057-9b4ac179a7fb"
3) Upload d’un document
POST http://localhost:8087/7api/documents/{dossierId}
Headers: Authorization: Bearer <TOKEN(token obtenu après login)>
Content-Type: multipart/form-data
Champs form-data:
type = LANGUAGE_CERT (ou un autre parmi l’énum)
file = votre fichier (ex: toefl_cert.pdf)
Réponse: DocumentResponse contenant id du document. Ex: documentId = "2a4d...c71"
Exemple curl:
4) Vérifier (ADMIN/AGENT uniquement)
POST http://localhost:8087/7api/documents/{documentId}/verify
Headers: Authorization: Bearer <TOKEN_ADMIN>, Content-Type: application/json
Body (au choix): 
{ 
    "status": "VERIFIED" 
}
ou
{ 
    "status": "REJECTED", 
    "reason": "Document flou ou incomplet" 
}

5) Télécharger un document
GET http://localhost:8087/7api/documents/{documentId}/download
Headers: Authorization: Bearer <TOKEN>
Accès autorisé si:
Admin, ou
Uploader du document, ou
Propriétaire du dossier lié

2) Verifier un document :  POST /api/documents/{documentId}/verify avec un token Agent/Admin et un body:
{ "status": "VERIFIED" }
ou { "status": "REJECTED", "reason": "...(reason du rejet)" }



CREER UN ADMIN
{
  "email": "admin@test.com",
  "password": "Admin@12345",
  "roles": ["ROLE_ADMIN"]
}
TOKEN : ADMIN
--------------------------
CREER UN AGENT
{
  "email": "agent@test.com",
  "password": "Agent@12345",
  "roles": ["ROLE_AGENT"]
}
TOKEN : AGENT

=========================================================================
Endpoints pour les relations entres parent-étudiant

1) Créer un étudiant ou se connecter si l'etudiant existe déjà (pour avoir l’enfant)
{
  "email": "etudiant1@test.com",
  "password": "Passw0rd!",
  "confirmPassword": "Passw0rd!",
  "firstName": "Jean",
  "lastName": "Dupont",
  "birthDate": "2004-05-15",
  "birthCountry": "Cameroun",
  "visaDepositCountry": "Italie",
  "currentStudyLevel": "BAC+2",
  "preferredLanguage": "fr",
  "languageCertificate": {
    "filename": "toefl.pdf",
    "certificateType": "TOEFL",
    "level": "B2",
    "score": "85/120"
  }
}
--> Récupère le token étudiant via la réponse ou en te connectant.

2) Créer un parent
{
  "email": "parent1@test.com",
  "password": "Parent@123",
  "roles": ["ROLE_PARENT"]
}
--> Login parent pour obtenir le token:
{ 
   "email": "parent1@test.com", 
   "password": "Parent@123"
}

3) Créer un lien parent-enfant (Parent) : POST /api/parent-links
    Headers: Authorization: Bearer <TOKEN_PARENT>
    Body: { "childUserId": "IDENTIFIANT-DE-L-ETUDIANT" }

Réponse attendue (exemple):
{
  "id": "7f2c...a3",
  "parentUserId": "9c1b...2e",
  "childUserId": "1a0d...88",
  "status": "PENDING",
  "verifiedAt": null
}

4) Lister mes liens (Parent) : GET /api/parent-links/parent/parent
    Headers: Authorization: Bearer <TOKEN_PARENT>

5) Lister mes liens (Étudiant) : GET /api/parent-links/parent/child
    Headers: Authorization: Bearer <TOKEN_ETUDIANT>

6) Vérifier un lien (Agent/Admin) : 
Créer un agent/admin si besoin: POST /api/auth/register
 { 
    "email": "agent1@test.com", 
    "password": "Agent@123", 
    "roles": ["ROLE_AGENT"] 
 }
 { 
    "email": "admin1@test.com", 
    "password": "Admin@123", 
    "roles": ["ROLE_ADMIN"] 
 }

Login pour obtenir le token.
POST /api/parent-links/{id}/verify?approve=true
Headers: Authorization: Bearer <TOKEN_AGENT_OU_ADMIN>
---> approve=true pour approuver, approve=false pour rejeter

Réponse attendue après approbation:
{
  "id": "7f2c...a3",
  "parentUserId": "9c1b...2e",
  "childUserId": "1a0d...88",
  "status": "VERIFIED",
  "verifiedAt": "2025-08-27T12:40:10Z"
}
7) récupérer tous les parent
   -->Endpoint: GET api/parent-links

=========================================================================
Endpoints pour tester la gestion des guarents

-->Avoir un dossier de visa créé (ID du dossier) : 68040ffd-d2f3-445d-ba97-818f83679960
-->Avoir un utilisateur garant (ROLE_GARANT)
-->Avoir un agent (ROLE_AGENT) ou admin (ROLE_ADMIN) pour l’assignation
-->


1) Créer un garant
    -->Endpoint: POST /api/auth/register
    -->Headers: Content-Type: application/json
    -->Body: {
                "email": "garant1@test.com",
                "password": "Garant@123",
                "roles": ["ROLE_GARANT"]
             }
    
    -->Login: POST /api/auth/login
          { "email": "garant1@test.com", "password": "Garant@123" }

    -->Token: Bearer <TOKEN_GARANT>
   eyJhbGciOiJIUzI1NiJ9.eyJyb2xlcyI6WyJST0xFX0dBUkFOVCJdLCJzdWIiOiJnYXJhbnQxQHRlc3QuY29tIiwiaWF0IjoxNzU2ODE0ODUyLCJleHAiOjE3NTY4MTg0NTJ9.lHmiMwCbd7b-tFxp9yXHSbTJ6LFHlVak6kGfuKXAQ30


2) Créer un agent (si besoin)
    -->Endpoint: POST /api/auth/registe
    -->Body : 
            {
              "email": "agent1@test.com",
              "password": "Agent@123",
              "roles": ["ROLE_AGENT"]
            }
    
    -->Login pour récupérer Bearer <TOKEN_AGENT>
   eyJhbGciOiJIUzI1NiJ9.eyJyb2xlcyI6WyJST0xFX0FHRU5UIl0sInN1YiI6ImFnZW50MUB0ZXN0LmNvbSIsImlhdCI6MTc1NjgxNTA1MiwiZXhwIjoxNzU2ODE4NjUyfQ.Zx5MbbKZfh3atLNkkYer3Jjvx6e8_WCrFFleokGT0BI

3) Créer un dossier de visa (si besoin)
   -->Endpoint: POST /api/dossiers
   -->Headers: Authorization: Bearer <TOKEN_ETUDIANT>, Content-Type: application/json
   -->Body: 
          { "visaCountry": "Italie" }
  
   -->ID du dossier (68040ffd-d2f3-445d-ba97-818f83679960)


4) Assigner un garant à un dossier (AGENT/ADMIN)
   -->ndpoint: POST /api/dossiers/{dossierId}/assign-guarant
   -->Headers: Authorization: Bearer <TOKEN_AGENT_OU_ADMIN>, Content-Type: application/json
   -->Body (AssigmentGuarantRequest): 
          { "guarantId": "UUID_DU_GARANT" }

  -->Réponse attendue (GuarantAssigmentDto): 
          {
            "id": "UUID_ASSIGNATION",
            "dossierId": "UUID_DOSSIER",
            "guarantId": "UUID_GARANT",
            "status": "ASSIGNED",
            "assignedAt": "2025-08-27T12:40:10Z"
          }


5) Mettre à jour le statut d’une assignation (GARANT/ADMIN)
-->Endpoint: POST /api/guarant-assignments/{id}/status?status=ACCEPTED
-->Headers: Authorization: Bearer <TOKEN_GARANT_OU_ADMIN>
-->Param status (valeurs typiques): ASSIGNED, ACCEPTED, REJECTED, COMPLETED
-->Réponse: GuarantAssigmentDto mis à jour

6) Lister les assignations du garant connecté (GARANT)
-->Endpoint: GET /api/guarant-assignments/users-connecte
-->Headers: Authorization: Bearer <TOKEN_GARANT>
-->Réponse: tableau de GuarantAssigmentDto
-->Rôles nécessaires
  -->Assigner un garant: ROLE_AGENT ou ROLE_ADMIN
  -->Mettre à jour le statut: ROLE_GARANT ou ROLE_ADMIN
  -->Lister mes assignations: ROLE_GARANT
  -->Conseils rapides
7) récupérer tous les guarent
    -->Endpoint: GET /api/guarant-assignments/guarent



---------------------------------------------------
ATCH /api/students/profile: met à jour les champs fournis du profil de l’étudiant connecté.
{
"firstName": "Jean",
"lastName": "Dupont",
"birthDate": "2000-05-15",
"birthCountry": "Cameroun",
"visaSubmissionCountry": "Italie",
"currentStudyLevel": "BAC+2",
"languageLevel": "B2"
}

DELETE /api/students/profile: supprime le profil de l’étudiant connecté.

-------------------------------------------------------
PATCH /api/guarant-assignments/profile (GARANT): met à jour firstName, lastName, preferredLocal
    {   "firstName": "Leo",
        "lastName": "Idiot",
        "preferredLocale": ""

DELETE /api/guarant-assignments/profile (GARANT): retire le rôle ROLE_GARANT de l’utilisateur.

PATCH /api/parent-links/profile (PARENT): met à jour firstName, lastName, preferredLocale.
    { 
        "firstName": "Jean", 
        "lastName": "Dupont", 
        "preferredLocale": "fr" 
    }

DELETE /api/parent-links/profile (PARENT): retire le rôle ROLE_PARENT de l’utilisateur.

----------------------------------
PATCH /api/dossiers/{id}: met à jour visaCountry.
    { 
        "visaCountry": "Italie" 
    }
DELETE /api/dossiers/{id}: supprime le dossier.

PATCH /api/documents/{documentId} : met à jour originalFilename et/ou le contentType.
    { 
        "originalFilename": "passport.pdf", 
        "contentType": "application/pdf" 
    }
DELETE /api/documents/{documentId}: supprime le document et le fichier dans uploads.



POST /api/auth/register/student
{
"email": "marie.martin@example.com",
"password": "password123",
"confirmPassword": "password123",
"firstName": "Marie",
"lastName": "Martin",
"birthDate": "1999-03-20",
"birthCountry": "FR",
"visaDepositCountry": "IT",
"currentStudyLevel": "LICENCE",
"preferredLanguage": "en",
"languageCertificate": {
"filename": "toefl_certificate.pdf",
"certificateType": "TOEFL",
"level": "C1",
"score": "95/120"
}
}

PATCH /api/students/profile
{
"firstName": "Jean",
"lastName": "Dupont",
"birthDate": "2000-05-15",
"birthCountry": "CM",
"visaSubmissionCountry": "IT",
"currentStudyLevel": "MASTER",
"preferredLanguage": "fr",
"languageLevel": "B2",
"phone": "+237 6 12 34 56 78",
"address": "123 Rue de la Paix, Quartier Central",
"city": "Douala",
"countryOfResidence": "CM"
}


AGENT VISAPP
email : agentviaspp@gmail.com
password : agentvisapp1234
code : AGENT-Q6Y5I54Z