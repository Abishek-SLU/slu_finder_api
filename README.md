
## Backend Setup

### Prerequisites

- Java JDK 17
- Maven 3.x
- MySQL 8
- Eclipse, IntelliJ IDEA or VS Code
- Gmail credentials for email OTP verification

### Clone the Repository

```bash
git clone -b features/final_cleanup https://github.com/Abishek-SLU/slu_finder_api.git
cd slu_finder_api
```

### Local Configuration

Create the file:

src/main/resources/application-dev.properties

Configure your local MySQL database and email service.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/slu_finder_local?serverTimezone=UTC
spring.datasource.username=YOUR_DATABASE_USERNAME
spring.datasource.password=YOUR_DATABASE_PASSWORD

spring.mail.username=YOUR_GMAIL_ADDRESS
spring.mail.password=YOUR_GMAIL_APP_PASSWORD

gmail.api.enabled=false
```

Do not commit database passwords, email passwords,
OAuth credentials or other sensitive information.

### Run the Backend

```bash
mvn clean package -DskipTests
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The local backend runs at:

http://localhost:8080

## Matching Algorithm

SLU Finder uses Weighted Jaccard similarity to
recommend students based on their selected interests.

Weight of an interest:

w(t) = 1 + ln((N + 1) / (df(t) + 1))

Where:

- N is the total number of profiles used for weighting.
- df(t) is the number of profiles containing interest t.

Weighted Jaccard similarity is calculated by dividing
the total weight of shared interests by the total
weight of all unique interests between two students.

The resulting score is used to calculate the match
percentage and rank student recommendations.

The matching algorithm is implemented in:

src/main/java/com/app/util/MatchingAlgorithmUtil.java

## Main API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/register/generate-otp | Generate email OTP |
| POST | /api/register/verify-otp | Verify email OTP |
| POST | /auth/login | Student login |
| GET | /api/student/discover | Discover matching students |
| PUT | /api/student/profile/visibility | Update profile visibility |
| POST | /api/student/safety/block/{studentId} | Block student |
| DELETE | /api/student/safety/block/{studentId} | Unblock student |

Protected endpoints require a JWT access token.

## Testing

Run the matching algorithm unit tests:

```bash
mvn clean test -Dtest=MatchingAlgorithmTest
```

Expected result:

BUILD SUCCESS with zero test failures.

Build the application:

```bash
mvn clean package -DskipTests
```

Expected result:

BUILD SUCCESS and a packaged JAR in the target folder.

The recommendation algorithm was also evaluated
using synthetic student datasets containing
100, 500 and 1000 profiles.

API performance was evaluated under concurrent
requests using separate Python evaluation scripts.

## Production Deployment

The backend is deployed on Railway using Docker.
The frontend is deployed on Vercel.

- Backend: https://slufinderapi-production.up.railway.app
- Frontend: https://slufinder.vercel.app
- Database: MySQL on Railway
- Email service: Gmail REST API with OAuth 2.0

The backend communicates with MySQL through
Railway private networking to reduce latency.

### Production Environment Variables

- SPRING_PROFILES_ACTIVE
- PORT
- MYSQLHOST
- MYSQLPORT
- MYSQLDATABASE
- MYSQLUSER
- MYSQLPASSWORD
- MAIL_USERNAME
- MAIL_PASSWORD
- GMAIL_CLIENT_ID
- GMAIL_CLIENT_SECRET
- GMAIL_REFRESH_TOKEN
- GMAIL_SENDER_EMAIL

Production credentials are configured through
environment variables and must not be committed
to GitHub.

## Known Limitations

- The application is an academic prototype.
- Email verification confirms access to an email
  account, not current university enrollment.
- Matching evaluation uses synthetic student data.
- Messaging uses polling rather than WebSockets.
- Gmail OAuth testing-mode refresh tokens require
  periodic renewal.
- Permanent OAuth production configuration is
  planned as future work.

## Frontend Repository

https://github.com/Abishek-SLU/slu_finder

## Author

Abishek Arivudainambi

MS in Computer Science

Saint Louis University

CSCI 5360 - Web Technologies

Fall 2026
