@echo off
setlocal
cd /d "%~dp0"

set /p "DB_USERNAME=MySQL username [root]: "
if "%DB_USERNAME%"=="" set "DB_USERNAME=root"

for /f "usebackq delims=" %%p in (`powershell -NoProfile -Command "$p = Read-Host 'MySQL password' -AsSecureString; [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($p))"`) do set "DB_PASSWORD=%%p"

if "%DB_URL%"=="" set "DB_URL=jdbc:mysql://localhost:3306/fakestore_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"

echo Starting Fake Store Backend on http://localhost:8082 ...
call mvnw.cmd spring-boot:run
