# SargujaPolice\_\_Android

This repo contains **both the backend and database** code needed to run the app completely.

## 📢 Public App Purpose

The *Sashakt* mobile application is now developed for **public use**.
Users can search and verify whether a **vehicle is reported as stolen** by entering its number in the app.


## 📱 Android App Setup

1. Clone this repo.
2. Open in Android Studio.
3. Base URL in API: `http://<your-ip>/sashakt/api/`
4. Run on emulator or real device (on same WiFi as PC)

## 🖥️ Backend (PHP API + SQL)

* Folder: `sashakt/`
* Host using XAMPP in `htdocs/sashakt`
* Backend code and SQL file are included together in this repository
* Make sure PHP and MySQL are running

## 🗃️ Database Setup

1. Open phpMyAdmin
2. Create DB: `sashakt_maindb`
3. Import `sashakt_maindb.sql` from root folder

## 🔐 JWT Auth

* JWT used in `civilFetchVehicle.php`
* Config: `config/jwt_config.php`

### 🔄 2025-07-09

- Updated `sashakt_backend/civilFetchVehicle.php`
- Updated UI to reflect API changes.

---
