# Production-Grade URL Shortener Microservice

[![Java 17](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://jdk.java.net/17/)
[![Spring Boot 3.2.5](https://img.shields.io/badge/Spring%20Boot-3.2.5-green?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Hibernate](https://img.shields.io/badge/JPA%20/%20Hibernate-enabled-blue?logo=hibernate&logoColor=white)](https://hibernate.org/)
[![H2 Database](https://img.shields.io/badge/H2--Database-in--memory-yellow)](https://www.h2database.com/)
[![OpenAPI/Swagger](https://img.shields.io/badge/Swagger%20UI-OpenAPI%203-brightgreen?logo=swagger&logoColor=white)](https://swagger.io/)
[![License: MIT](https://img.shields.io/badge/License-MIT-purple.svg)](https://opensource.org/licenses/MIT)

A high-performance, production-grade URL shortener microservice designed to showcase clean code architecture, atomic operations, recursive redirection guards, and robust validation.

---

## 🏗️ Architecture & High-Level Design

```
+--------------------------------------------------------------------------------+
|                                  USER / CLIENT                                 |
+------------------------------------+-------------------------------------------+
                                     |
             +-----------------------+-----------------------+
             | (Shorten Requests)                            | (Redirect Requests)
             v                                               v
+------------+-----------------------+             +---------+-------------------+
|  UrlShortenerController            |             |  RedirectController         |
|  - POST /api/v1/shorten            |             |  - GET /{shortCode}         |
|  - POST /api/v1/shorten/bulk       |             +---------+-------------------+
|  - DELETE /api/v1/urls/{shortCode} |                       |
|  - PATCH /api/v1/urls/{code}/extend|                       v
+------------+-----------------------+             +---------+-------------------+
             |                                     |  UrlShortenerService        |
             |                                     |  - Resolves short code      |
             |                                     |  - Validates Expiry / Active|
             v                                     |  - Logs Click Event         |
+------------+-----------------------+             |  - Triggers Atomic Update   |
|  UrlShortenerService               |             +---------+-------------------+
|  - Validates Destination URL       |                       |
|  - Resolves Custom Alias Conflicts |                       |
|  - Encodes using custom Base62     |                       |
+------------+-----------------------+                       |
             |                                               |
             +-----------------------+-----------------------+
                                     |
                                     v
                  +------------------+------------------+
                  |  JPA / Hibernate Persistence Layer  |
                  +------------------+------------------+
                                     |
                                     v
                  +------------------+------------------+
                  |            H2 DATABASE              |
                  |  - url_mappings                     |
                  |  - click_events                     |
                  +-------------------------------------+
```

---

## ⚙️ How It Works (The 3-Step Flow)

```
[1. SUBMIT]   --> User requests to shorten 'https://google.com'.
                  Optional inputs: 'customAlias', 'expiryDays'.
                      
[2. ENCODE]   --> System runs safety validations (rejects loops, localhost, private IPs).
                  Generates an unpredictable 6-character Base62 token.
                  Saves mappings to H2 database.
                      
[3. REDIRECT] --> Visitor navigates to 'http://localhost:8080/sprbot'.
                  System intercepts the request, verifies expiration, records request details (IP, Agent, Referer),
                  atomically increments total click counter, and issues an HTTP 302 redirect.
```

---

## 🔑 Custom Base62 Encoding Algorithm

We implement a custom Base62 encoding utility rather than pulling in external third-party libraries.

### Design Choices & Mitigation of Guessing Attacks
Using sequential values (like auto-increment database IDs `1`, `2`, `3`) to generate codes produces predictable short URLs (e.g. `000001`, `000002`). This exposes the service to enumeration attacks where malicious users scan the entire database.

**Our Solution:**
1. A **SecureRandom** generator creates a cryptographically strong random positive `long` integer bounded within $[0, 62^6 - 1]$.
2. The custom `Base62Encoder` converts the random `long` to its Base62 string representation.
3. If the resulting code is shorter than 6 characters, it is **left-padded** with the first character of the Base62 alphabet (`0`) to guarantee an **exact 6-character code**.
4. In case of an extremely rare collision in the database, the service retries up to 15 times with a new random long value.

### Character Set
We use the character set: `0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ` ($62$ characters).

---

## 🛡️ Validation Rules (Loop & Private IP Safeguards)

To prevent URL Shortener loop recursion and infrastructure exploitation, our `UrlValidator` enforces:
* **Protocol check:** Enforces `http://` or `https://` prefix.
* **Format validation:** Strictly validates the destination host using domain regex.
* **Loop prevention:** Compares the destination host with the application's own configured base URL (`localhost:8080`) and rejects it to prevent infinite redirect loops.
* **SSRF Protection:** Parses IP addresses and rejects `localhost`, `127.0.0.1`, loopbacks (`::1`, `0.0.0.0`), and all private RFC 1918 subnets (`10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`, `169.254.0.0/16`).

---

## 🗂️ API Documentation

### URL Shortening & Management APIs

| Endpoint | Method | Description | Sample Payload / Params | Response Wrapped |
| :--- | :---: | :--- | :--- | :---: |
| `/api/v1/shorten` | `POST` | Shortens a single long URL | `{"originalUrl": "https://spring.io", "customAlias": "spring", "expiryDays": 10}` | Yes |
| `/api/v1/shorten/bulk` | `POST` | Shortens multiple URLs | `[{"originalUrl": "https://spring.io"}, {"originalUrl": "https://github.com"}]` | Yes |
| `/{shortCode}` | `GET` | Redirects to the original URL | *None (Header logs User-Agent, Referer, IP)* | No (Redirect) |
| `/api/v1/urls/{shortCode}` | `DELETE` | Deactivates a shortened URL | *Path Variable* | Yes |
| `/api/v1/urls/{shortCode}/extend` | `PATCH` | Extends the expiry duration | `?days=15` | Yes |
| `/api/v1/urls` | `GET` | Lists all URLs paginated | `?page=0&size=10&sort=createdAt,desc` | Yes |

### Analytics APIs

| Endpoint | Method | Description | Params | Response Wrapped |
| :--- | :---: | :--- | :--- | :---: |
| `/api/v1/analytics/{shortCode}` | `GET` | Retrieves analytics summary and last 10 clicks | *Path Variable* | Yes |
| `/api/v1/analytics/{shortCode}/clicks` | `GET` | Filter click history log within date-time range | `?from=2026-06-01T00:00:00&to=2026-06-30T23:59:59` | Yes |
| `/api/v1/analytics/top` | `GET` | Retrieves top N most-clicked shortened URLs | `?limit=5` | Yes |

### Health & Monitoring

| Endpoint | Method | Description |
| :--- | :---: | :--- |
| `/actuator/health` | `GET` | Returns Spring Boot Actuator status (Disk, DB, Liveness) |

---

## 🚀 Running Locally

### Prerequisites
* Java 17 or higher
* Maven 3.6+

### Execution Commands

1. **Clone the repository and compile:**
   ```bash
   mvn clean install
   ```

2. **Start the application server:**
   ```bash
   mvn spring-boot:run
   ```

3. **Access APIs & Utilities:**
   * **Swagger Interactive Documentation:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
   * **API Docs JSON:** [http://localhost:8080/api-docs](http://localhost:8080/api-docs)
   * **H2 Database Console:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:urlshortenerdb`, User: `sa`, Password: *[Leave Blank]*)

---

## 📡 Sample Curl Commands

### 1. Create a Shortened URL with Custom Alias
```bash
curl -X POST http://localhost:8080/api/v1/shorten \
  -H "Content-Type: application/json" \
  -d '{
    "originalUrl": "https://github.com/Haripriya-clou",
    "customAlias": "mygithub",
    "expiryDays": 45
  }'
```

### 2. Follow Redirect (Verify HTTP 302 Redirection & Clicks Logged)
```bash
curl -i http://localhost:8080/mygithub
```

### 3. Check Analytics Summary
```bash
curl http://localhost:8080/api/v1/analytics/mygithub
```

### 4. Fetch Clicks within a Date Range
```bash
curl "http://localhost:8080/api/v1/analytics/mygithub/clicks?from=2026-06-01T00:00:00&to=2026-06-30T23:59:59"
```

### 5. Check System Health
```bash
curl http://localhost:8080/actuator/health
```

---

## 🧑‍💻 Author

Built with ❤️ by **Haripriya** | [github.com/Haripriya-clou](https://github.com/Haripriya-clou)
