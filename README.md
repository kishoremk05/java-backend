# Coolie Backend

Spring Boot backend for the Coolie Management System.

## Tech Stack

- Java 17
- Spring Boot 3
- Gradle
- PostgreSQL
- Docker

## 1. Push This Project To GitHub

Run these commands from the project root.

```powershell
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

If the repository already exists locally, skip `git init` and only set/update remote:

```powershell
git remote remove origin
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

## 2. Deploy On Render

Use Render Web Service with Docker.

1. Push code to GitHub.
2. In Render, click New + > Web Service.
3. Connect your GitHub account and select this repository.
4. Render auto-detects Dockerfile. Keep Docker deployment.
5. Set these environment variables in Render:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

6. Click Create Web Service.

### Database on Render

Create a PostgreSQL database in Render first, then copy its connection values into the variables above.

Tip: If Render gives an internal database URL, use that value directly for `SPRING_DATASOURCE_URL`.

## 3. Local Run (Optional)

```powershell
./gradlew bootRun
```

## Notes

- App port is configured as `server.port=${PORT:8080}` for Render compatibility.
- Do not store real DB credentials in source files.
