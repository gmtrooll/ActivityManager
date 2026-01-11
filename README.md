# ActivityManager

**Aplicație Java pentru gestionarea activităților studențești**

> Autor: Madar Gabriel  
> Versiune: 10 Ianuarie 2026

---

## Descriere

ActivityManager este o aplicație web dezvoltată în Java cu Spring Boot care permite studenților să își organizeze activitățile cotidiene pentru facultate. Aplicația oferă:

- Gestionare CRUD activități (Adăugare, Vizualizare, Modificare, Ștergere)
- 3 stări pentru activități: În desfășurare, Suspendată, Finalizată
- Indicatori de progres pentru fiecare activitate
- Categorizare: Curs, Laborator, Seminar, Proiect, Examen, Studiu Individual, Timp Liber, Altceva
- Categorii personalizate (utilizatorii pot crea propriile categorii)
- Sortare și filtrare cu Java Streams
- Export în format CSV
- Statistici detaliate
- Validare date pe server (backend)
- Confirmare ștergere în 2 pași

---

## Tehnologii utilizate

| Componentă | Tehnologie |
|------------|------------|
| Backend | Java 17, Spring Boot 3.2 |
| Security | Spring Security |
| Template Engine | Thymeleaf |
| UI Framework | Bootstrap 5 |
| Bază de date | H2 (file-based) |
| Build Tool | Maven |
| Arhitectură | MVC |

---

## Rulare aplicație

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
   - Email: `test@test.com`
   - Parolă: `test123`

---

## Structura proiectului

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
│   │   ├── CategoryType.java (enum)
│   │   └── CustomCategory.java
│   ├── repository/                           # Spring Data Repositories
│   │   ├── UserRepository.java
│   │   ├── ActivityRepository.java
│   │   ├── ProgressIndicatorRepository.java
│   │   └── CustomCategoryRepository.java
│   ├── service/                              # Logica de business
│   │   ├── UserService.java
│   │   ├── ActivityService.java
│   │   ├── ProgressIndicatorService.java
│   │   └── CsvExportService.java
│   └── controller/                           # MVC Controllers
│       ├── AuthController.java
│       ├── DashboardController.java
│       ├── ActivityController.java
│       ├── ActivityRestController.java       # REST API pentru POSTMAN
│       ├── ExportController.java
│       └── DemoDataController.java
└── src/main/resources/
    ├── application.properties                # Configurări
    ├── data.sql                              # Date demo
    ├── templates/                            # Thymeleaf templates
    │   ├── activities/
    │   ├── fragments/
    │   ├── dashboard.html
    │   ├── login.html
    │   ├── register.html
    │   └── statistics.html
    └── static/
        ├── css/style.css
        └── js/validation.js
```

---

## Funcționalități de securitate

- Autentificare cu Spring Security
- Parole criptate cu BCrypt
- Sesiuni HTTP securizate
- Protecție CSRF

---

## Acces H2 Console

Pentru debuggare, accesează consola H2:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/activitydb`
- User: `sa`
- Password: (gol)

---

## API Endpoints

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
| `/api/activities` | GET | REST API - Lista activități (JSON) |
| `/api/activities/{id}` | GET | REST API - Detalii activitate (JSON) |

---

## Bonus Features

1. **Java Streams** - Procesare avansată cu `stream()`:
   - Filtrare (`filter()`), Sortare (`sorted()`), Comparare (`Comparator.comparing()`)
   - Count (`count()`), Average (`mapToInt().average()`)
   - Grouping (`Collectors.groupingBy()`), Min/Max (prin sortare)
2. **Măsurare timp execuție** - Afișat în ms pe pagina de activități (`System.nanoTime()`)
3. **Export CSV** - Download activități în format CSV
4. **Progress bars** - Vizualizare procent completare indicatori
5. **REST API** - Endpoint-uri JSON pentru testare cu POSTMAN
6. **Statistici avansate** - Scor de productivitate, rata de completare, focus score
