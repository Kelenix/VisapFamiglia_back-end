@echo off
echo ========================================
echo Reset de la base de données VisApp
echo ========================================
echo.

echo 1. Arrêt propre de l'application Spring Boot...
echo    (Attendre que l'application s'arrête complètement)
echo.

REM Arrêter l'application de manière plus douce
for /f "tokens=2" %%i in ('jps -l ^| findstr "VisApp"') do (
    echo Arrêt de l'application PID: %%i
    taskkill /PID %%i /F
    timeout /t 3 /nobreak >nul
)

REM Vérifier qu'il n'y a plus de processus Java
echo Vérification qu'il n'y a plus de processus Java...
jps -l | findstr "VisApp"
if %errorlevel% equ 0 (
    echo Application encore en cours, attente...
    timeout /t 5 /nobreak >nul
    taskkill /f /im java.exe 2>nul
    timeout /t 3 /nobreak >nul
)

echo 2. Démarrage de MySQL...
start /b start-mysql.bat
timeout /t 5 /nobreak >nul

echo 3. Nettoyage de la base de données...
mysql -u root -e "DROP DATABASE IF EXISTS visapp_famiglia_db; CREATE DATABASE visapp_famiglia_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>nul

echo 4. Base de données nettoyée et recréée !
echo.
echo 5. Vous pouvez maintenant démarrer l'application :
echo    ./mvnw spring-boot:run
echo.
echo 6. Flyway exécutera automatiquement les migrations V1 et V2
echo    qui créeront toutes les tables et données de test
echo    et vérifieront que les migrations sont bien enregistrées
echo.
echo 7. Pour arrêter proprement l'application :
echo    Ctrl+C (attendre 30 secondes pour l'arrêt graceful)
echo.
pause