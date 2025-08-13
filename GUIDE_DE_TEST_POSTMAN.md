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