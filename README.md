# ActivityManager

**Aplicație Java pentru gestionarea activităților studențești**

> Autor: Madar Gabriel  
> Versiune: 10 Decembrie 2025

---

## 📋 Descriere

ActivityManager este o aplicație web dezvoltată în Java cu Spring Boot care permite studenților să își organizeze activitățile cotidiene pentru facultate. Aplicația oferă:

- ✅ Gestionare CRUD activități (Adăugare, Vizualizare, Modificare, Ștergere)
- ✅ 5 stări pentru activități: În desfășurare, Suspendată, Reluată, Repetată, Finalizată
- ✅ Indicatori de progres pentru fiecare activitate
- ✅ Categorizare: Curs, Laborator, Proiect, Examen
- ✅ Sortare și filtrare cu Java Streams
- ✅ Export în format CSV
- ✅ Statistici detaliate
- ✅ Validare date pe server (backend)
- ✅ Confirmare ștergere în 2 pași

---

## 🛠️ Tehnologii utilizate

| Componentă | Tehnologie |
|------------|------------|
| Backend | Java 17, Spring Boot 3.2 |
| Security | Spring Security |
| Template Engine | Thymeleaf |
| UI Framework | Bootstrap 5 |
| Bază de date | H2 (in-memory) |
| Build Tool | Maven |
| Arhitectură | MVC |

---

## 🚀 Rulare aplicație

### Prerequisite
- Java 17+ instalat
- Maven instalat (sau folosește wrapper-ul)

### Pași

1. **Navighează în directorul proiectului:**
   ```bash
   cd e:\Scoala\AWJ\ActivityManager
   ```

2. **Compilează și rulează:**
   ```bash
   mvn spring-boot:run
   ```

3. **Deschide browserul:**
   ```
   http://localhost:8080
   ```

4. **Credențiale demo:**
   - Email: `gabriel@test.com`
   - Parolă: `parola123`

---

## 📁 Structura proiectului

```
ActivityManager/
├── pom.xml                                    # Configurare Maven
├── src/main/java/com/madar/activitymanager/
│   ├── ActivityManagerApplication.java        # Clasa principală
│   ├── config/
│   │   └── SecurityConfig.java               # Configurare Spring Security
│   ├── model/                                # Entități JPA
│   │   ├── User.java
│   │   ├── Activity.java
│   │   ├── ProgressIndicator.java
│   │   ├── ActivityStatus.java (enum)
│   │   └── CategoryType.java (enum)
│   ├── repository/                           # Spring Data Repositories
│   ├── service/                              # Logica de business
│   │   ├── UserService.java
│   │   ├── ActivityService.java
│   │   ├── ProgressIndicatorService.java
│   │   └── CsvExportService.java
│   └── controller/                           # MVC Controllers
│       ├── AuthController.java
│       ├── DashboardController.java
│       ├── ActivityController.java
│       └── ExportController.java
└── src/main/resources/
    ├── application.properties                # Configurări
    ├── data.sql                              # Date demo
    ├── templates/                            # Thymeleaf templates
    └── static/css/style.css                  # Stiluri CSS
```

---

## 🔐 Funcționalități de securitate

- Autentificare cu Spring Security
- Parole criptate cu BCrypt
- Sesiuni HTTP securizate
- Protecție CSRF

---

## 📊 Acces H2 Console

Pentru debuggare, accesează consola H2:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:activitydb`
- User: `sa`
- Password: (gol)

---

## 📝 API Endpoints

| Endpoint | Metodă | Descriere |
|----------|--------|-----------|
| `/login` | GET/POST | Autentificare |
| `/register` | GET/POST | Înregistrare |
| `/dashboard` | GET | Pagină principală |
| `/activities` | GET | Lista activități |
| `/activities/new` | GET/POST | Adăugare activitate |
| `/activities/{id}` | GET/POST | Detalii/Editare |
| `/activities/{id}/confirm-delete` | GET | Confirmare ștergere |
| `/activities/{id}/delete` | POST | Ștergere (după confirmare) |
| `/activities/export` | GET | Export CSV |
| `/statistics` | GET | Statistici |

---

## ✨ Bonus Features (Nota 10)

1. **Java Streams** - Filtrare și sortare cu `stream().filter().sorted()`
2. **Măsurare timp execuție** - Afișat în ms pe pagina de activități
3. **Export CSV** - Download activități în format CSV
4. **Progress bars** - Vizualizare procent completare indicatori
