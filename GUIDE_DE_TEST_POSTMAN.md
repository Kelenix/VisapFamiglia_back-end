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