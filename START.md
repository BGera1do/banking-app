# Start Guide — Banking App (Step-by-step)

This file provides quick, copyable commands to start the full application locally, apply seed data (including database creation), and verify it's running. It follows the instructions in the README.

Prerequisites

- Java 17
- Node.js 18+
- Maven
- MySQL 8.0 
- Docker & Docker Compose (if not using MySQL)

1. Start MySQL 
   Verify MySQL is running on your system.

2.  Optional: Run MySQL with Docker

```bash
# From project root
docker-compose up -d
# wait a few seconds for the DB to initialize
```

Verify MySQL (Docker)
```bash
docker ps
# or connect
docker exec -it banking-mysql mysql -u root -proot -e "SELECT VERSION();"
```

3. Ensure databases exist and run seeds (creates DBs then inserts seed data)

Note: `seeds.sql` includes `CREATE DATABASE IF NOT EXISTS ...` and inserts users, accounts, cards, transactions.

```bash
# From project root
# Wait until services have been started at least once (Hibernate must create tables), then run:
mysql -u root -proot -h localhost < seeds.sql

# If using Docker mysql container:
docker exec -i banking-mysql mysql -u root -proot < seeds.sql
```

4. Start backend services (open separate terminals or use tmux)

Terminal A — Auth Service

```bash
cd banking-auth-service
./mvnw spring-boot:run
```

Terminal B — User Service

```bash
cd banking-user-service
./mvnw spring-boot:run
```

Terminal C — Transaction Service

```bash
cd banking-transaction-service
./mvnw spring-boot:run
```

Terminal D — API Gateway

```bash
cd api-gateway
./mvnw spring-boot:run
```

5. Start the frontend

```bash
cd banking-app
npm install
npm run dev
```

6. Verify services are up

- API Gateway: http://localhost:8080
- Auth Service: http://localhost:8081
- User Service: http://localhost:8082
- Transaction Service: http://localhost:8083
- Frontend: http://localhost:5173

You can also check logs in the terminals for "Started Application" or Spring Boot startup messages.

7. Test login with seeded users

| Username | Password  |
| -------- | --------- |
| admin    | admin123  |
| banker1  | banker123 |
| banker2  | banker123 |
| client1  | client123 |
| client2  | client123 |
| client3  | client123 |

8. Troubleshooting

- If seeds fail due to missing tables: start the services first (they create tables via JPA/Hibernate), then run the seed script.
- If you see duplicate-key errors, either remove the existing rows or run the seed script again (it uses `ON DUPLICATE KEY UPDATE` in several places).
- Confirm you are pointing to the correct MySQL instance (check `docker-compose.yml` for container/port and `application.properties` for connection settings).

