# RecruitFlow

A Java REST API for managing and searching candidate information.

## Requirements

- Java 25
- Maven
- MySQL 8

## Run locally

1. Start MySQL and create the `recruit_flow` database:

   ```bash
   mysql -u YOUR_MYSQL_USER -p -e "CREATE DATABASE IF NOT EXISTS recruit_flow;"
   ```

2. Create your local database configuration if it does not already exist:

   ```bash
   cp -n config/database.yml.example config/database.yml
   ```

   Edit `config/database.yml` and replace the username and password values with
   your MySQL credentials, keeping valid YAML syntax. This file is ignored by Git.

3. Start the application from the project directory:

   ```bash
   mvn spring-boot:run
   ```

   Flyway creates the tables automatically. The application connects to MySQL
   on `localhost:3306` by default.

4. Open `http://localhost:8080/api/hello` to check that it is running.

## Try the API

Import the [Postman collection](postman/RecruitFlow.postman_collection.json).
For example, list candidates at `http://localhost:8080/api/v1/candidates`.
See the [technical design](DESIGN.md) for an overview of the application.
See [AI usage](AI_USAGE.md) for the development process.

## Run tests

```bash
mvn test
```

Tests use an in-memory H2 database by default; MySQL-specific tests are
optional and run when `RUN_MYSQL_TESTS=true`.

> The API has no authentication and is intended for local development.

