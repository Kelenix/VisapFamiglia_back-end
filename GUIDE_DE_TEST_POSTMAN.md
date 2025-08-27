# Guide de Test Postman pour VisApp Famiglia

## **Informations de Base**

- **Base URL**: `http://localhost:8080`(en fonction de ta configuration)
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
--->Tu obtien un jeton (token) que tu doi inserer ensuite dans la requete get pour avoir les information du profile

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

--->Entree les donnée de l'utilisateur dans le body de la requete de type post et executer la requete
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
---> La réponse attendue est un clé (token) qui sera  utilisée pour obtenir les information de l'utilisateur comme celui du login.
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlcyI........."
}

**Voici tous les détails pour tester les endpoints de dossier dans Postman :**
-------------------------------------------------------------------------------
Ordre de test recommandé :
1- Register → Créer le compte (ou login si le compte existe deja)
2- Login → Obtenir le token JWT
3- Create Dossier → Créer un dossier (notez l'ID retourné)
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
Notez l’id retourné, ex: dossierId = "df3bf0ed-77f8-451c-8057-9b4ac179a7fb"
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