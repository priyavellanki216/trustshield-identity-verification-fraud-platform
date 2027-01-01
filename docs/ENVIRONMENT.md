# Environment inventory

Recorded 2027-01-01 in the Manus cloud sandbox. These versions describe the Linux execution environment, not the user's Windows computer.

| Tool | Observed version / availability |
|---|---|
| OS / architecture | Ubuntu Linux cloud sandbox; ARM64/aarch64 |
| Java / javac | OpenJDK 21.0.13.1 |
| Maven | 3.8.7 (project setup instructions request Maven 3.9+) |
| Node.js / npm | v22.23.4 / 10.9.9 |
| Git / GitHub CLI | 2.43.0 / 2.106.1 |
| PostgreSQL | 16.16, installed locally; disposable V3-to-V4 migration/API smoke passed |
| Redis | 7.0.15, installed locally; `PING` returned `PONG`; not used by the application |
| Docker / Compose | Not installed |
| Terraform | Not installed |
| AWS CLI | Not installed |
| Browser automation | Headless Chromium 156 used for 4 Angular component-class unit tests; no end-to-end automation |
| Load testing tool | Not installed or verified |
| Python | Available; used for independent fixture generation and HTTP smoke checks |

The backend passed `mvn -B verify` with 523 tests. Angular `npm test` passed 4 component-class unit tests and `npm run build` passed. A disposable PostgreSQL database was migrated through V3 and then V4. The API persisted synthetic verification history and audit records, and concurrent verification requests were serialized to one result. The application does not use Redis.

Feature-branch GitHub Actions run [53092602824](https://github.com/priyavellanki216/trustshield-identity-verification-fraud-platform/actions/runs/53092602824) passed both jobs for commit `6da5a6025c1443f08b1194f8e83be1608f2a59e2`; the PR-specific checks also passed. A clean clone of that remote feature SHA passed `mvn -B verify` (523 tests), `npm ci`, `npm test` (4/4), and `npm run build`. PR #1 is mergeable to `main`; it had not yet been merged when this inventory was updated. Docker Compose, browser end-to-end acceptance, Terraform, AWS, external identity checks, and load tests have not been run for this tranche. No cloud deployment is claimed.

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
mvn -B verify
mvn spring-boot:run
```

In a second terminal, run the frontend checks and start the Angular development server:

```powershell
cd frontend
npm ci
npm test
npm run build
npm start
```

Visit `http://localhost:4200`; API health is at `http://localhost:8080/api/health`. These commands are documented only; they have not been executed on Windows. Do not reuse sample local passwords or development fallback values outside an isolated workstation.
