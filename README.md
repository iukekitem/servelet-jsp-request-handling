# Servlet/JSP Playground

A Jakarta Servlet and JSP learning project for building form-driven web applications with Java, Maven, Apache Tomcat, HTML, and MySQL.

The project currently contains two exercises:

1. **Customer/shop form** — a simple servlet that validates a name and gender.
2. **NJIT registration system** — a database-backed interface for searching courses by semester or checking whether a course is available for registration.

> **Project name:** The repository is spelled `servelet-jsp-playground` and `servelet-jsp-request-handling` in several places. “Servlet” is spelled correctly in the code and documentation when referring to the Java API.

---

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [How the Application Works](#how-the-application-works)
- [Prerequisites](#prerequisites)
- [Database Setup](#database-setup)
- [Build the Project](#build-the-project)
- [Deploy with Apache Tomcat](#deploy-with-apache-tomcat)
- [Application URLs](#application-urls)
- [Customer/Shop Exercise](#customershop-exercise)
- [NJIT Registration Exercise](#njit-registration-exercise)
- [Request Examples](#request-examples)
- [Servlet Request Flow](#servlet-request-flow)
- [Validation and Responses](#validation-and-responses)
- [Troubleshooting](#troubleshooting)
- [Development Notes and Security](#development-notes-and-security)
- [Suggested Improvements](#suggested-improvements)
- [License](#license)

---

## Features

### General

- Jakarta Servlet annotations
- HTML forms submitted through HTTP `POST`
- JSP entry-point redirection
- Maven WAR packaging
- Servlet-to-browser HTML responses
- Server-side validation
- Apache Tomcat deployment
- Direct JDBC access to MySQL
- Parameterized SQL queries with `PreparedStatement`
- Case-insensitive course ID and semester matching

### NJIT registration module

- Two user modes selected in the browser:
  - **Course Search**
  - **Course Registration**
- JavaScript switches between the two forms without a page reload
- Search for courses by semester
- Register/verify a course using a course ID and semester
- Display available courses in an HTML table
- Display success, validation, and database error messages
- Link back to `registration.html`

---

## Technology Stack

| Technology | Configuration |
|---|---|
| Language | Java |
| Web API | Jakarta Servlet |
| Servlet API version | 6.0.0 |
| Build tool | Apache Maven |
| Packaging | WAR |
| Servlet container | Apache Tomcat 10.1+ or Tomcat 11 |
| Database | MySQL |
| JDBC driver | `com.mysql:mysql-connector-j:8.3.0` |
| Front end | HTML, CSS, JavaScript |
| JSP | `index.jsp` redirect |
| Test dependency | JUnit 3.8.1 |

The servlet imports use the Jakarta namespace:

```java
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
```

Do not run this project on Tomcat 9 or an older `javax.servlet` container unless the source and Maven dependency are migrated back to the Java EE namespace.

---

## Project Structure

```text
servelet-jsp-playground/
├── pom.xml
├── README.md
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── joao/
│       │           ├── Main.java
│       │           └── RegistrationServlet.java
│       └── webapp/
│           ├── index.jsp
│           ├── Main.html
│           ├── registration.html
│           └── WEB-INF/
│               └── web.xml
└── target/
    └── servelet-jsp-playground.war
```

### Important source files

| File | Responsibility |
|---|---|
| `pom.xml` | Maven coordinates, Jakarta Servlet dependency, MySQL dependency, and WAR configuration |
| `Main.java` | Simple customer/shop form servlet mapped to `/Main` |
| `Main.html` | Customer name and gender form |
| `RegistrationServlet.java` | MySQL search and registration logic mapped to `/RegistrationServlet` |
| `registration.html` | NJIT search/register forms and JavaScript mode switching |
| `index.jsp` | Redirects the root URL to `Main.html` |
| `WEB-INF/web.xml` | Basic web application deployment descriptor |

---

## How the Application Works

### Customer exercise

```text
Main.html
   │
   │ POST: firstName, lastName, gender
   ▼
Main servlet (/Main)
   │
   ├── Missing or blank values → HTML validation error
   └── Valid values → personalized welcome response
```

### NJIT registration exercise

```text
registration.html
   │
   ├── Search mode
   │   └── POST actionType=search, semester
   │
   └── Registration mode
       └── POST actionType=register, courseID, semester
              │
              ▼
      RegistrationServlet (/RegistrationServlet)
              │
              ├── Input validation
              ├── JDBC connection
              └── PreparedStatement query
                     │
                     ├── Search → course table
                     └── Register check → success or “course not offered”
```

---

## Prerequisites

Install and configure:

1. A supported Java JDK.
2. Apache Maven 3.x.
3. Apache Tomcat 10.1+ or Tomcat 11.
4. MySQL Server or MySQL-compatible server.
5. A MySQL database named `NJIT`.

Verify Java and Maven:

```bash
java -version
javac -version
mvn -version
```

The Jakarta Servlet API uses `provided` scope:

```xml
<dependency>
  <groupId>jakarta.servlet</groupId>
  <artifactId>jakarta.servlet-api</artifactId>
  <version>6.0.0</version>
  <scope>provided</scope>
</dependency>
```

Tomcat supplies that API at runtime, so it does not need to be copied into the WAR.

---

## Database Setup

`RegistrationServlet` currently uses this connection configuration:

```java
private static final String DB_URL =
    "jdbc:mysql://localhost:3306/NJIT"
    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

### Create the database

```sql
CREATE DATABASE IF NOT EXISTS NJIT;
USE NJIT;
```

### Create the `Courses` table

The servlet expects the following table and columns:

```sql
CREATE TABLE Courses (
    CourseID VARCHAR(20) NOT NULL,
    Semester VARCHAR(20) NOT NULL,
    CourseName VARCHAR(150) NOT NULL,
    PRIMARY KEY (CourseID, Semester)
);
```

### Insert sample courses

```sql
INSERT INTO Courses (CourseID, Semester, CourseName) VALUES
    ('CS670', 'Fall2025', 'Computer Science Project'),
    ('CS656', 'Fall2025', 'Internet and Higher Layer Protocols'),
    ('CS643', 'Fall2025', 'Cloud Computing'),
    ('CS490', 'Spring2026', 'Guided Design in Software Engineering'),
    ('CS643', 'Spring2026', 'Cloud Computing');
```

Verify the data:

```sql
SELECT CourseID, Semester, CourseName
FROM Courses
ORDER BY Semester, CourseID;
```

### Confirm MySQL is running

On macOS with Homebrew, a typical command may look like:

```bash
mysql.server start
mysql -u root
```

The exact startup command depends on the MySQL installation method.

---

## Build the Project

Run the following in the project root:

```bash
mvn clean package
```

For a faster build without test execution:

```bash
mvn clean package -DskipTests
```

Validate the Maven model:

```bash
mvn validate
```

Compile only:

```bash
mvn compile
```

The WAR is created at:

```text
target/servelet-jsp-playground.war
```

The MySQL Connector/J dependency is packaged into the WAR because it is not provided by Tomcat:

```xml
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <version>8.3.0</version>
</dependency>
```

---

## Deploy with Apache Tomcat

### Option A: Manual WAR deployment

1. Build the application:

   ```bash
   mvn clean package
   ```

2. Copy the WAR to Tomcat:

   ```bash
   cp target/servelet-jsp-playground.war /path/to/tomcat/webapps/
   ```

3. Start Tomcat.
4. Open:

   ```text
   http://localhost:8080/servelet-jsp-playground/
   ```

Tomcat derives the default context path from the WAR filename.

### Option B: IntelliJ IDEA and Smart Tomcat

1. Open the project in IntelliJ IDEA.
2. Open **Maven** in the right tool window.
3. Run **Reload All Maven Projects** after dependency changes.
4. Configure Tomcat 10.1+ or 11.
5. Configure the deployment artifact or exploded web application.
6. Set or confirm the application context:

   ```text
   /servelet-jsp-playground
   ```

7. Start the server.
8. Redeploy after editing Java or Maven dependencies.

---

## Application URLs

For the default local configuration:

| URL | Method | Description |
|---|---|---|
| `/servelet-jsp-playground/` | GET | JSP root that redirects to `Main.html` |
| `/servelet-jsp-playground/index.jsp` | GET | Explicit JSP entry point |
| `/servelet-jsp-playground/Main.html` | GET | Customer/shop form |
| `/servelet-jsp-playground/Main` | POST/GET | Customer/shop servlet |
| `/servelet-jsp-playground/registration.html` | GET | NJIT registration interface |
| `/servelet-jsp-playground/RegistrationServlet` | POST/GET | NJIT course search and registration logic |

Example base URL:

```text
http://localhost:8080/servelet-jsp-playground
```

> Servlet and URL paths are case-sensitive on many systems. `/Main` and `/main` are not equivalent.

---

## Customer/Shop Exercise

Open:

```text
http://localhost:8080/servelet-jsp-playground/Main.html
```

### Form fields

| Field | HTML name | Example |
|---|---|---|
| First name | `firstName` | `Joao` |
| Last name | `lastName` | `Christiansen` |
| Gender | `gender` | `Male`, `Female`, or `Other` |

The form submits:

```html
<form action="Main" method="POST">
```

### Example

```text
firstName=Joao
lastName=Christiansen
gender=Male
```

The response begins:

```text
Welcome to my shop
Thank you Mr. Joao Christiansen.
```

`Main` trims names, then applies:

- `Mr.` for `Male`
- `Ms.` for `Female`
- No title for `Other`

---

## NJIT Registration Exercise

Open:

```text
http://localhost:8080/servelet-jsp-playground/registration.html
```

The page has a radio-button mode selector:

```text
Course Search
Course Registration
```

JavaScript displays only the selected form:

```javascript
function toggleForm(mode) {
  document.getElementById('search-section').style.display =
      (mode === 'search') ? 'block' : 'none';

  document.getElementById('register-section').style.display =
      (mode === 'register') ? 'block' : 'none';
}
```

### Course Search

Search form parameters:

| Field | HTML name | Values |
|---|---|---|
| Action | `actionType` | `search` |
| Semester | `semester` | `Fall2025`, `Spring2026` |

Example request body:

```text
actionType=search&semester=Fall2025
```

The servlet runs:

```sql
SELECT CourseID, Semester, CourseName
FROM Courses
WHERE Semester = ?
```

The result is rendered as:

| Course ID | Semester | Course Name |
|---|---|---|
| CS670 | Fall2025 | Computer Science Project |
| CS656 | Fall2025 | Internet and Higher Layer Protocols |

### Course Registration

Registration form parameters:

| Field | HTML name | Example |
|---|---|---|
| Action | `actionType` | `register` |
| Course ID | `courseID` | `CS670` |
| Semester | `semester` | `Fall2025` |

Example request body:

```text
actionType=register&courseID=CS670&semester=Fall2025
```

The servlet runs a case-insensitive lookup:

```sql
SELECT CourseName, Semester
FROM Courses
WHERE UPPER(CourseID) = UPPER(?)
  AND UPPER(Semester) = UPPER(?)
```

Possible success response:

```text
You are registered in Computer Science Project for Fall2025.
```

If no matching course exists:

```text
The course is not offered.
```

---

## Request Examples

### Search a semester

```bash
curl -i \
  -X POST \
  -d "actionType=search" \
  -d "semester=Fall2025" \
  http://localhost:8080/servelet-jsp-playground/RegistrationServlet
```

### Attempt to register for a course

```bash
curl -i \
  -X POST \
  -d "actionType=register" \
  -d "courseID=CS670" \
  -d "semester=Fall2025" \
  http://localhost:8080/servelet-jsp-playground/RegistrationServlet
```

### Test missing registration fields

```bash
curl -i \
  -X POST \
  -d "actionType=register" \
  -d "courseID=" \
  -d "semester=" \
  http://localhost:8080/servelet-jsp-playground/RegistrationServlet
```

### Submit the customer form

```bash
curl -i \
  -X POST \
  -d "firstName=Joao" \
  -d "lastName=Christiansen" \
  -d "gender=Other" \
  http://localhost:8080/servelet-jsp-playground/Main
```

### Fetch the HTML forms

```bash
curl -i http://localhost:8080/servelet-jsp-playground/Main.html
curl -i http://localhost:8080/servelet-jsp-playground/registration.html
```

---

## Servlet Request Flow

Both servlet classes extend `HttpServlet`.

### `Main`

```java
@WebServlet("/Main")
public class Main extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {
        // Read parameters, validate, and generate HTML
    }
}
```

### `RegistrationServlet`

```java
@WebServlet("/RegistrationServlet")
public class RegistrationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {
        String actionType = request.getParameter("actionType");

        if ("search".equalsIgnoreCase(actionType)) {
            handleCourseSearch(request, out);
        } else if ("register".equalsIgnoreCase(actionType)) {
            handleCourseRegistration(request, out);
        }
    }
}
```

Both methods:

1. Set the response content type.
2. Acquire a `PrintWriter`.
3. Read parameters with `request.getParameter(...)`.
4. Validate or process the data.
5. Generate HTML.
6. Close or let the container manage the writer lifecycle.

---

## Validation and Responses

### Customer form

| Condition | Result |
|---|---|
| First name missing | “Please enter your First Name.” |
| Last name missing | “Please enter your Last Name.” |
| Both names missing | “Please enter both your First Name and Last Name.” |
| Gender missing | “Please select a Gender.” |
| All fields present | Personalized welcome message |

### Course search

| Condition | Result |
|---|---|
| Placeholder semester selected | Select-valid-semester error |
| Semester missing or blank | Select-valid-semester error |
| No matching courses | “No courses found for semester …” |
| Matching courses | HTML results table |
| Database failure | “Database error occurred: …” |

### Course registration

| Condition | Result |
|---|---|
| Course ID missing | “Please enter CourseID.” |
| Semester missing | “Please enter Semester.” |
| Both missing | “Please enter both CourseID and Semester.” |
| Matching database row | Success message |
| No matching row | “The course is not offered.” |
| Database failure | “Database error occurred: …” |

---

## Troubleshooting

### 404 for `/RegistrationServlet`

Verify:

1. Tomcat is running.
2. The WAR deployed successfully.
3. The context path is `/servelet-jsp-playground`.
4. The URL is `/RegistrationServlet` with the correct capitalization.
5. The latest WAR or deployed artifact is running.

### 404 for `/registration.html`

Confirm that `registration.html` exists in:

```text
src/main/webapp/registration.html
```

Then rebuild and redeploy.

### `No suitable driver` or MySQL driver errors

Confirm that `mysql-connector-j:8.3.0` is present in `pom.xml`, reload Maven, and rebuild:

```bash
mvn -U clean package
```

The servlet loads the driver in `init()`:

```java
Class.forName("com.mysql.cj.jdbc.Driver");
```

### `Communications link failure`

Check:

- MySQL is running.
- Port `3306` is available.
- The database is named `NJIT`.
- The host is `localhost`.
- The root account is permitted to connect.
- Credentials in `RegistrationServlet` match the local MySQL installation.

### Database access denied

The project currently uses a blank password for the `root` account. MySQL installations often require a password or non-root account.

Move credentials into environment variables or a configuration file before using the application outside an educational local environment.

### `javax.servlet` or package errors

The project uses Jakarta Servlet 6:

- Use Tomcat 10.1+ or 11.
- Keep `jakarta.servlet.*` imports.
- Keep `jakarta.servlet-api:6.0.0` in Maven.
- Do not add `javax.servlet.*` imports.

### Maven dependency not found

Check that the dependency is inside `<dependencies>`, not after `</project>`:

```bash
mvn -U clean package
```

In IntelliJ, run **Reload All Maven Projects**.

### Changes do not appear in the browser

```bash
mvn clean package
```

Redeploy the new WAR or restart Tomcat. Confirm Tomcat logs do not contain a failed deployment.

### Browser shows an old JSP or HTML page

Hard-refresh the browser or append a cache-busting query string. Also verify which context path Tomcat is actually deploying.

---

## Development Notes and Security

This repository is primarily an educational servlet/JDBC playground. It is not production-ready.

### Credential handling

- Database credentials are currently Java constants.
- The password is empty.
- Credentials should not be committed to public GitHub repositories.
- Prefer environment variables or a servlet/container connection pool for real applications.

Example environment-variable approach:

```java
String dbUrl = System.getenv("DB_URL");
String dbUser = System.getenv("DB_USER");
String dbPassword = System.getenv("DB_PASSWORD");
```

### SQL safety

Search and registration queries use `PreparedStatement` with `?` placeholders. Avoid concatenating user input directly into SQL strings.

For example, the registration query is parameterized:

```java
ps.setString(1, courseID.trim());
ps.setString(2, semester.trim());
```

### HTML escaping

The servlet prints database values and request values directly into HTML. A production application must HTML-escape untrusted values to prevent stored or reflected cross-site scripting.

Database values should be escaped before output; if course names or user input contain HTML characters, they must not be inserted as raw markup.

### Database errors

The servlet currently exposes `SQLException.getMessage()` to the browser. That is useful during local development but may disclose sensitive database or server information in production.

### Registration behavior

The current “registration” action does not insert a student-registration record or update a course roster. It verifies that a matching course exists and reports a success message. Persistent enrollment would require an additional registration table, transaction logic, duplicate prevention, and authentication.

### Servlet lifecycle

`init()` loads the MySQL JDBC driver explicitly. Modern JDBC implementations commonly auto-register drivers, but this explicit example makes the class-loading step visible for learning.

### HTTP semantics

`doGet()` currently delegates to `doPost()` in both servlets. This makes direct GET testing possible but is not ideal REST or HTTP design. In a larger application, GET should retrieve or render data while POST should perform mutations.

### Legacy page

The `index.jsp` file redirects to `Main.html`, while the newer NJIT page is `registration.html`. Update `index.jsp` if `registration.html` should become the main entry point.

### Legacy web descriptor

`web.xml` contains an older public DTD. The current servlet mappings use `@WebServlet` annotations, so the descriptor is mostly a base web application deployment file and can be modernized later.

---

## Suggested Improvements

1. Move database configuration to environment variables or Tomcat JNDI.
2. Replace direct HTML generation with JSP or a template engine.
3. HTML-escape all output from request parameters and database fields.
4. Add a real student and enrollment table.
5. Enforce primary and foreign keys for registrations.
6. Prevent duplicate course registrations.
7. Add authentication and authorization.
8. Modernize `web.xml` to a Servlet 6 descriptor.
9. Add a Maven compiler plugin with an explicit Java release.
10. Add unit tests for validation and integration tests for MySQL.
11. Add a database migration tool such as Flyway or Liquibase.
12. Replace generic SQLException messages with safe, logged server-side errors.
13. Make `index.jsp` redirect to `registration.html` as the project’s primary page.
14. Rename `servelet` to `servlet` consistently, if backward compatibility is not required.

---

## License

No license is currently declared. Add a license before distributing or publishing the project for purposes outside this educational environment.
