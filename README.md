# Smart Farm Expense Tracker with Spring AI

## Problem
Small farmers often track spending in notebooks, so it is hard to see whether a crop made money.

## Solution
A web app that records crops, expenses and sales, calculates profit or loss in Java, and optionally asks Gemini to explain the spending in simple language.

## Features
- Add, view, edit and delete crops, expenses and sales
- Filter expenses and sales by crop
- Dashboard totals and a per-crop category summary
- AI suggestions on button click only (optional)
- Validation with clear JSON errors

## Technology stack
Java 21, Spring Boot 3.5.16, Spring Web, Spring Data JPA (Hibernate), MySQL, Spring AI 1.1.8 (Google GenAI), Maven, HTML/CSS/JavaScript, JUnit 5, Mockito, H2 (tests).

## Architecture
```mermaid
flowchart LR
  UI[HTML and JavaScript] -->|REST JSON| C[Controllers] --> S[Services] --> R[Repositories] --> DB[(MySQL)]
  S --> AI[Spring AI ChatClient] --> G[Gemini API]
```
Controllers handle HTTP, services hold the rules, repositories access data, and DTOs define the JSON.

### AI request flow
Frontend → `AiAdvisorController` → `AiAdvisorService` → Spring AI → Gemini → Response

The service builds the crop's totals in Java and sends only the crop name, category totals, total expenses, total sales and profit or loss. It keeps at most 3 reply lines. A crop with no expenses does not call Gemini. Descriptions and dates are never sent.

### Profit calculation
Profit or loss = total sales − total expenses. All money uses `BigDecimal`; missing totals count as zero. See `ProfitCalculator`. A negative result is a loss.

## Folder structure
```
src/main/java/com/smartfarm/
  controller/  service/  repository/  entity/  dto/  exception/  config/ (demo data)
src/main/resources/          application.properties, static/ (frontend)
src/test/                    tests and H2 settings
database/init.sql
```

## Database relationships
One crop has many expenses and many sales. `expenses.crop_id` and `sales.crop_id` are foreign keys to `crops.id`. A crop with records cannot be deleted (HTTP 409).

## Prerequisites
JDK 21, Maven 3.9+, MySQL 8, Git. Check with `java -version`, `javac -version`, `mvn -v`.

## Setup on Windows (PowerShell)
1. Create the database. In the MySQL client (`mysql -u root -p`) run:
   ```sql
   CREATE DATABASE IF NOT EXISTS smart_farm_db;
   ```
   Hibernate creates the tables on first start. `database/init.sql` shows the schema.
2. In the project folder, set variables for this terminal window:
   ```powershell
   $env:DB_URL="jdbc:mysql://localhost:3306/smart_farm_db"
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your-mysql-password"
   ```
3. Build and run:
   ```powershell
   mvn clean package
   java -jar target/smart-farm-expense-tracker-1.0.0.jar
   ```
4. Open http://localhost:8080

Optional Maven wrapper: run `mvn -N wrapper:wrapper` once, then use `.\mvnw.cmd`.

## Demo data
```powershell
$env:SPRING_PROFILES_ACTIVE="seed"
java -jar target/smart-farm-expense-tracker-1.0.0.jar
```
Adds Tomato (profit ₹6,000) and Wheat (loss ₹1,500). A crop with the same name and season is not added again. To turn it off: `Remove-Item Env:SPRING_PROFILES_ACTIVE`.

## Enable Gemini
Create an API key in [Google AI Studio](https://aistudio.google.com/). No Google Cloud project is needed. Check current pricing and limits there.
```powershell
$env:AI_PROVIDER="google-genai"
$env:GEMINI_API_KEY="your-key"
# optional: $env:GEMINI_MODEL="gemini-3.5-flash-lite"
```
Restart the app. Without these variables everything else works and the AI button shows a friendly message. Never put the key in a file you commit.

## API
| Method | Path |
|---|---|
| GET, POST | `/api/crops` |
| GET, PUT, DELETE | `/api/crops/{id}` |
| GET | `/api/crops/{id}/summary` |
| GET, POST | `/api/expenses` (`?cropId=` to filter) |
| GET, PUT, DELETE | `/api/expenses/{id}` |
| GET, POST | `/api/sales` (`?cropId=` to filter) |
| PUT, DELETE | `/api/sales/{id}` |
| GET | `/api/dashboard` |
| POST | `/api/ai/advice/{cropId}` |

Status codes: 200, 201 created, 204 deleted, 400 invalid input, 404 not found, 409 conflict, 503 AI unavailable.

### Examples (Postman)
`POST /api/crops`
```json
{"cropName":"Tomato","season":"Kharif 2026","areaInAcres":2}
```
Response `201`: `{"id":1,"cropName":"Tomato","season":"Kharif 2026","areaInAcres":2}`

`POST /api/expenses`
```json
{"cropId":1,"category":"SEEDS","amount":3000,"expenseDate":"2026-07-01","description":"Hybrid seeds"}
```
`POST /api/sales`
```json
{"cropId":1,"amount":16000,"saleDate":"2026-10-15"}
```
`GET /api/dashboard`
```json
{"totalCrops":1,"totalExpenses":3000.00,"totalSales":16000.00,"profitOrLoss":13000.00}
```
`POST /api/ai/advice/1` (wording varies)
```json
{"suggestions":["Seeds are your only recorded expense.","Check that all costs are entered."]}
```
Validation error `400`:
```json
{"status":400,"message":"Please correct the highlighted values","fieldErrors":{"amount":"Amount must be greater than zero"}}
```

## Tests
```powershell
mvn test
```
Tests use Mockito and in-memory H2, so they need neither MySQL nor an API key. Maven needs internet on the first run.

## Demo instructions
1. Add a Tomato crop.
2. Add expenses: Seeds 3000, Fertilizer 5000, Labour 2000.
3. Add a sale of 16000 and show the ₹6,000 profit on the dashboard.
4. Open AI Advisor, choose Tomato, click **Get AI Suggestions**.

## Known limitations
- No login or multiple users. Run it locally only; do not expose it to the internet.
- No pagination. Schema changes use `ddl-auto=update`, not a migration tool.
- AI replies can be wrong despite the prompt rules. No custom request timeout or rate limit.
- Spring Boot 3.5 is past its free open-source support window. Upgrading to Boot 4 and Spring AI 2 is advisable for real use.

## Future improvements
Flyway migrations, login, pagination, CSV export, upgrade to Spring Boot 4.
