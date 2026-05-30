# Student Record Management System

A **JavaFX** desktop application that performs full **CRUD** (Create, Read, Update, Delete) operations on student records, connected to a **Supabase PostgreSQL** database via **JDBC**.

Built as a practice project for **Topic 7: JDBC + PostgreSQL**.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Java 21+** | Programming language (built with BellSoft Liberica JDK 26) |
| **JavaFX 21** | GUI framework (desktop UI with FXML) |
| **JDBC** | Java Database Connectivity API |
| **PostgreSQL** | Relational database (hosted on Supabase) |
| **Supabase** | Cloud-hosted PostgreSQL database platform |
| **Maven** | Build tool and dependency management |

---

## Features

- **Add** new student records (name, course, year level)
- **View** all student records in a TableView
- **Update** existing student records by selecting a row
- **Delete** student records with confirmation dialog
- **Clear** input fields with a single click
- **Input validation** — prevents empty fields from being submitted
- **Status bar** — displays connection status and operation results
- **Secure credentials** — database credentials stored in `.env` file (never committed to Git)

---

## Prerequisites

Before running this project, make sure you have:

- [x] **Java JDK 21 or higher** installed ([BellSoft Liberica JDK Full](https://bell-sw.com/pages/downloads/) recommended — includes JavaFX)
- [x] **Apache Maven** installed ([Download Maven](https://maven.apache.org/download.cgi))
- [x] A **Supabase** account ([Sign up free](https://supabase.com))
- [x] **IntelliJ IDEA** (or any Java IDE)

> **Note:** If you use a standard JDK (not Liberica Full), JavaFX will be automatically downloaded by Maven as a dependency.

---

## Setup Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/<your-username>/topic_7_jdbc_practice.git
cd topic_7_jdbc_practice
```

### 2. Set Up the Supabase Database

1. Go to [Supabase Dashboard](https://supabase.com/dashboard) and open your project.
2. Navigate to **SQL Editor** (left sidebar).
3. Run the following SQL to create the `students` table:

```sql
CREATE TABLE students (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100),
    course VARCHAR(50),
    year_level VARCHAR(20)
);
```

> **Note:** `year_level` is `VARCHAR(20)` (not `INT`) because the application stores human-readable values like "1st Year", "2nd Year", etc.

### 3. Configure Environment Variables

1. Copy the example environment file:

```bash
cp .env.example .env
```

2. Open `.env` and fill in your Supabase credentials:

```env
SUPABASE_DB_URL=jdbc:postgresql://db.xxxxxxxxxxxxx.supabase.co:5432/postgres
SUPABASE_DB_USER=postgres
SUPABASE_DB_PASSWORD=your_actual_password_here
```

**Where to find your credentials:**
- Go to **Supabase Dashboard** → click **Connect** (top navigation bar) → select **JDBC** from the Type dropdown
- Copy the **JDBC URL** (it looks like `jdbc:postgresql://db.xxxx.supabase.co:5432/postgres`)
- Your **password** is the one you set when creating the project (can be reset in Project Settings → Database)

> ⚠️ **IMPORTANT:** The `.env` file is listed in `.gitignore` and will **never** be committed to Git. Do not share your database password.

### 4. Build and Run

#### Option A: Using IntelliJ IDEA (Recommended)

1. Open IntelliJ IDEA
2. **File → Open** → select the `topic_7_jdbc_practice` folder
3. IntelliJ will detect the `pom.xml` and import the Maven project automatically
4. Set the **Project SDK** to **BellSoft Liberica JDK 26 (Full)**:
   - **File → Project Structure → Project → SDK** → select `liberica-full-26.0.1`
5. Navigate to `src/main/java/com/studentcrud/MainApp.java`
6. Click the **green Run button** ▶ next to the `main` method

#### Option B: Using Command Line (requires Maven installed)

```bash
# Compile the project
mvn compile

# Run the application
mvn javafx:run
```

The application window should open, connected to your Supabase PostgreSQL database.

---

## Project Structure

```
topic_7_jdbc_practice/
├── pom.xml                          # Maven build configuration
├── .env.example                     # Template for database credentials
├── .env                             # Your actual credentials (git-ignored)
├── .gitignore                       # Git ignore rules
├── README.md                        # This file
└── src/
    └── main/
        ├── java/
        │   ├── module-info.java     # Java module descriptor
        │   └── com/
        │       └── studentcrud/
        │           ├── MainApp.java       # Application entry point
        │           ├── DBConnection.java  # Supabase JDBC connection
        │           ├── Student.java       # Student model (JavaFX properties)
        │           ├── YearLevel.java     # Year level enum
        │           └── Controller.java    # CRUD controller
        └── resources/
            └── com/
                └── studentcrud/
                    └── main.fxml          # GUI layout (SceneBuilder-compatible)
```

---

## How It Works

### Database Connection (`DBConnection.java`)

The application reads Supabase credentials from a `.env` file and establishes a JDBC connection with SSL enabled:

```
jdbc:postgresql://<host>:5432/postgres?sslmode=require
```

- SSL is **required** by Supabase for all database connections
- Falls back to system environment variables if `.env` is not found

### CRUD Operations (`Controller.java`)

| Operation | SQL | Description |
|---|---|---|
| **Create** | `INSERT INTO students(name, course, year_level) VALUES (?, ?, ?)` | Adds a new student |
| **Read** | `SELECT * FROM students ORDER BY id ASC` | Loads all students into TableView |
| **Update** | `UPDATE students SET name=?, course=?, year_level=? WHERE id=?` | Updates selected student |
| **Delete** | `DELETE FROM students WHERE id=?` | Deletes selected student |

All queries use **PreparedStatement** to prevent SQL injection.

### Year Level Enum (`YearLevel.java`)

Provides type-safe year level options displayed in a ChoiceBox:

| Enum Value | Display Text |
|---|---|
| `FIRST_YEAR` | 1st Year |
| `SECOND_YEAR` | 2nd Year |
| `THIRD_YEAR` | 3rd Year |
| `FOURTH_YEAR` | 4th Year |

---

## Application Behavior

As required by the assignment:

- ✅ All records are displayed in the TableView upon loading
- ✅ Clicking a row populates the input fields
- ✅ Buttons perform correct CRUD operations
- ✅ Input validation prevents empty fields from being submitted
- ✅ Delete operation requires confirmation

---

## Troubleshooting

| Problem | Solution |
|---|---|
| **"Connection failed" error** | Check your `.env` file has the correct Supabase host, port, username, and password |
| **SSL error** | Make sure `?sslmode=require` is in the connection URL (already configured) |
| **"Table not found" error** | Run the `CREATE TABLE` SQL in your Supabase SQL Editor |
| **"Password authentication failed"** | Reset your database password in Supabase Dashboard → Project Settings → Database |
| **JavaFX not found** | Use BellSoft Liberica JDK Full (includes JavaFX) or let Maven download the dependencies |
| **Maven not found** | Install Maven and add it to your system PATH |

---

## Built With

- [Java](https://www.java.com/) — Programming language
- [JavaFX](https://openjfx.io/) — GUI framework
- [Supabase](https://supabase.com/) — Cloud PostgreSQL database
- [Maven](https://maven.apache.org/) — Build tool

---

## License

This project is for educational purposes as part of a JDBC + PostgreSQL practice activity.
