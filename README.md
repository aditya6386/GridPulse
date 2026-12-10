# GridPulse

Cross-browser Selenium WebDriver and TestNG E2E automation framework targeting [SauceDemo](https://www.saucedemo.com) across Chrome, Firefox, and Edge, using the Page Object Model and Dockerized Selenium Grid.

## Key Capabilities
- **Page Object Model**: modular `BasePage`, `LoginPage`, `InventoryPage`, `CartPage`, and `CheckoutPage` classes using explicit `WebDriverWait` helpers.
- **Parallel cross-browser execution**: `testng.xml` runs Chrome, Firefox, and Edge suites in parallel with `ThreadLocal<WebDriver>` isolation.
- **Flake isolation & diagnostics**: `RetryAnalyzer` (`IRetryAnalyzer`) retries transient failures (`-Dretry.max=1`), while `TestFailureListener` captures failure screenshots (`target/artifacts/screenshots`) and browser console logs (`target/artifacts/logs`).
- **Grid parity**: `docker-compose.yml` provisions Selenium Grid 4 (`selenium/hub` + Chrome, Firefox, and Edge nodes) used identically in local runs and GitHub Actions.

## Prerequisites
- Java 17 (`JAVA_HOME` configured)
- Maven 3.9+
- Docker + Docker Compose (for Selenium Grid execution)

## Running Tests

### 1. Against Docker Selenium Grid (Recommended)
```bash
docker compose up -d
mvn test -Dgrid.url=http://localhost:4444/wd/hub -Dheadless=true
docker compose down
```

### 2. Local Headless Single-Browser Smoke Run
```bash
mvn test -DsuiteXmlFile=src/test/resources/testng-smoke.xml -Dbrowser=chrome -Dheadless=true
```

### 3. Configuration Properties
| Property | Env Var | Default | Description |
| --- | --- | --- | --- |
| `base.url` | `BASE_URL` | `https://www.saucedemo.com` | Target application URL |
| `browser` | `BROWSER` | `chrome` | Default browser for smoke runs (`chrome`, `firefox`, `edge`) |
| `headless` | `HEADLESS` | `true` | Run browsers headless |
| `grid.url` | `GRID_URL` | _(unset)_ | Remote Selenium Grid hub URL |
| `wait.seconds` | `WAIT_SECONDS` | `10` | Explicit `WebDriverWait` timeout |
| `retry.max` | `RETRY_MAX` | `1` | Max retries per failed test |

## Reports & Failure Artifacts
- TestNG / Surefire reports: `target/surefire-reports/`
- Failure screenshots: `target/artifacts/screenshots/<browser>_<class>_<method>_<timestamp>.png`
- Browser console logs (Chrome/Edge): `target/artifacts/logs/<browser>_<class>_<method>_<timestamp>.log`

## Project Layout

```text
.
├── .github/workflows/ci.yml
├── docker-compose.yml
├── pom.xml
└── src
    ├── main/java/com/gridpulse
    │   ├── config/TestConfig.java
    │   ├── driver/DriverFactory.java
    │   ├── listeners/
    │   │   ├── RetryAnalyzer.java
    │   │   ├── RetryAnnotationTransformer.java
    │   │   └── TestFailureListener.java
    │   ├── pages/
    │   │   ├── BasePage.java
    │   │   ├── CartPage.java
    │   │   ├── CheckoutPage.java
    │   │   ├── InventoryPage.java
    │   │   └── LoginPage.java
    │   └── support/WaitHelper.java
    └── test
        ├── java/com/gridpulse/tests/
        │   ├── AuthTests.java
        │   ├── BaseTest.java
        │   ├── CatalogTests.java
        │   └── CheckoutTests.java
        └── resources/
            ├── testng-smoke.xml
            └── testng.xml
```
