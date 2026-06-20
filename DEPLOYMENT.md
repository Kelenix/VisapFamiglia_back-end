# 🚀 Déploiement VisApp Famiglia — VPS Hostinger (Ubuntu)

Guide complet de A à Z. VPS cible : `62.72.22.153` (root, Ubuntu, 8 Go RAM / 2 vCPU).

> Les secrets (JWT, mot de passe DB, SMTP) sont dans `.env.prod` (local, **gitignoré**).
> Identifiants admin de l'app : **visappfabrizio@gmail.com / YonkVistoApplicazione**.

---

## A. Sur votre PC — préparer les artefacts (déjà fait)

| Artefact | Chemin local |
|---|---|
| Backend (jar) | `target/vistafamiglia-0.0.1-SNAPSHOT.jar` |
| Frontend (build) | `visap_famiglia_frond_en/dist/visap_famiglia_frond_end/browser/` |
| Variables prod | `.env.prod` |

Pour reconstruire si besoin :
```bash
# Backend (depuis la racine du projet)
./mvnw clean package -DskipTests

# Frontend
cd visap_famiglia_frond_en && npx ng build --configuration production && cd ..
```

---

## B. Phase 1 — Se connecter au VPS

Panneau Hostinger → bouton **« Terminale »**, ou depuis Git Bash :
```bash
ssh root@62.72.22.153
```

## C. Phase 2 — Installer les logiciels
```bash
apt update && apt upgrade -y
apt install -y default-jre-headless postgresql nginx
java -version            # 17+ attendu
```

## D. Phase 3 — Créer la base de données
```bash
sudo -u postgres psql <<'SQL'
CREATE DATABASE visapp_famiglia_db;
CREATE USER visapp WITH PASSWORD 'db_vistoApplicazione';
GRANT ALL PRIVILEGES ON DATABASE visapp_famiglia_db TO visapp;
\c visapp_famiglia_db
GRANT ALL ON SCHEMA public TO visapp;
SQL
```

## E. Phase 4 — Créer les dossiers cibles
```bash
mkdir -p /opt/visapp /var/www/visapp
```

## F. Phase 5 — Envoyer les fichiers (depuis VOTRE PC)

Dans **Git Bash sur le PC**, à la racine du projet :
```bash
cd /c/Users/djoua/Downloads/VisapFamiglia_back-end
scp target/vistafamiglia-0.0.1-SNAPSHOT.jar root@62.72.22.153:/opt/visapp/
scp .env.prod root@62.72.22.153:/opt/visapp/
scp -r visap_famiglia_frond_en/dist/visap_famiglia_frond_end/browser/* root@62.72.22.153:/var/www/visapp/
```

## G. Phase 6 — Service backend (systemd, sur le VPS)
```bash
cat > /etc/systemd/system/visapp.service <<'EOF'
[Unit]
Description=VisApp Famiglia Backend
After=network.target postgresql.service

[Service]
Type=simple
User=root
WorkingDirectory=/opt/visapp
EnvironmentFile=/opt/visapp/.env.prod
ExecStart=/usr/bin/java -jar /opt/visapp/vistafamiglia-0.0.1-SNAPSHOT.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
systemctl enable --now visapp
sleep 25
systemctl status visapp --no-pager        # -> active (running)
```
Logs en direct : `journalctl -u visapp -f` (Ctrl+C pour quitter).

## H. Phase 7 — nginx (reverse proxy + fichiers statiques)
```bash
cat > /etc/nginx/sites-available/visapp <<'EOF'
server {
    listen 80;
    server_name 62.72.22.153;
    client_max_body_size 12M;

    root /var/www/visapp;
    index index.html;

    location /api/ {
        proxy_pass http://127.0.0.1:8087;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
EOF

ln -sf /etc/nginx/sites-available/visapp /etc/nginx/sites-enabled/visapp
rm -f /etc/nginx/sites-enabled/default
nginx -t && systemctl reload nginx
```

## I. Phase 8 — Pare-feu
```bash
ufw allow OpenSSH
ufw allow 'Nginx Full'
ufw --force enable
```

## J. Phase 9 — Vérifier 🎉
Navigateur → **http://62.72.22.153**
- Page d'accueil OK (logo, dégradé, services)
- Connexion : **visappfabrizio@gmail.com / YonkVistoApplicazione**

---

## K. Activer l'envoi d'emails (Gmail)
1. Sur le compte Google `visappfabrizio@gmail.com` : activer la **Validation en 2 étapes**, puis générer un **mot de passe d'application** (Compte Google → Sécurité → Mots de passe des applications).
2. Sur le VPS :
   ```bash
   nano /opt/visapp/.env.prod      # remplir SMTP_PASSWORD=...
   systemctl restart visapp
   ```

## L. Domaine + HTTPS (quand vous aurez un nom de domaine)
1. Chez votre registrar : enregistrement **A** `votre-domaine.com` → `62.72.22.153`.
2. Sur le VPS, remplacer `server_name 62.72.22.153;` par `server_name votre-domaine.com;` dans `/etc/nginx/sites-available/visapp`, puis :
   ```bash
   apt install -y certbot python3-certbot-nginx
   certbot --nginx -d votre-domaine.com
   systemctl reload nginx
   ```
3. Mettre à jour `/opt/visapp/.env.prod` :
   ```
   APP_BASE_URL=https://votre-domaine.com
   APP_CORS_ORIGINS=https://votre-domaine.com
   ```
   puis `systemctl restart visapp`.

---

## 🔧 Commandes utiles
```bash
systemctl status visapp           # état du backend
systemctl restart visapp          # redémarrer le backend
journalctl -u visapp -f           # logs backend
systemctl reload nginx            # recharger nginx
```

## 🔁 Mettre à jour l'app plus tard
```bash
# PC : rebuild, puis ré-upload
scp target/vistafamiglia-0.0.1-SNAPSHOT.jar root@62.72.22.153:/opt/visapp/
scp -r visap_famiglia_frond_en/dist/visap_famiglia_frond_end/browser/* root@62.72.22.153:/var/www/visapp/
# VPS :
systemctl restart visapp
```
