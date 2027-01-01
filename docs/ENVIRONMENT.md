# Environment inventory

Recorded in the Manus cloud sandbox on 2027-01-01. These versions describe this Linux execution environment, not the user's Windows computer.

| Tool | Observed version / availability |
|---|---|
| OS / architecture | Ubuntu Linux cloud sandbox; ARM64/aarch64 |
| Java / javac | OpenJDK 21.0.13.1 |
| Maven | 3.8.7 (project setup instructions request Maven 3.9+) |
| Node.js / npm | v22.23.4 / 10.9.9 |
| Git / GitHub CLI | 2.43.0 / 2.106.1 |
| PostgreSQL | 16.16, installed locally; migrations V1 through V3 applied |
| Redis | 7.0.15, installed locally; `PING` returned `PONG` |
| Docker / Compose | Not installed |
| Terraform | Not installed |
| AWS CLI | Not installed |
| Browser automation | Not installed or verified |
| Load testing tool | Not installed or verified |
| Python | Available; used for independent fixture generation and HTTP smoke checks |

The Spring Boot API was run locally against PostgreSQL using a sandbox-only JWT secret. Flyway validated and applied migrations V1 through V3; the live smoke suite passed 16/16 checks. A separate H2-backed MockMvc test profile supports reproducible API/auth integration tests in CI without Docker. Redis is not used by the application.

The Angular production build and Maven verification ran successfully. A fresh GitHub clone of commit `39c3eeb15038142e6dd45b1d7fdfb6ed39bafa13` passed backend verification (516 tests) and the frontend production build. GitHub Actions run [53088173396](https://github.com/priyavellanki216/trustshield-identity-verification-fraud-platform/actions/runs/53088173396) passed. Docker Compose, browser/visual acceptance, screenshots, Windows execution, Terraform, AWS, external identity checks, and load tests were not run. No cloud deployment is claimed.

## Windows 10 / PowerShell setup

Install Git, Java 21 JDK, Maven, Node.js 22, npm, and PostgreSQL 16. Clone the repository in PowerShell:

```powershell
git clone https://github.com/priyavellanki216/trustshield-identity-verification-fraud-platform.git
cd trustshield-identity-verification-fraud-platform
code .
```

Create the `trustshield` database and a dedicated PostgreSQL user. In a backend PowerShell terminal, set local values and start the API:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/trustshield"
$env:DB_USER = "trustshield"
$env:DB_PASSWORD = "<local database password>"
$env:JWT_SECRET = "<random value at least 32 UTF-8 bytes>"
cd backend
mvn spring-boot:run
```

In a second terminal, start the Angular development server:

```powershell
cd frontend
npm ci
npm start
```

Visit `http://localhost:4200`; API health is at `http://localhost:8080/api/health`. These commands are documented only; they have not been executed on Windows. Do not reuse sample local passwords or development fallback values outside an isolated workstation.
