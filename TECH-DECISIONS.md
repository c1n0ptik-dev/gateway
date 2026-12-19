## Technical decisions

### 1. Apache Connection Pooling - Reuse the existing connections (skip TCP and handshakes). 
External Library: org.apache.httpcomponents.client5. Conveniently simple setup, provides the basic configuration for classic (blocking) I/O. 
It maintains per-route and total connection limits, meanwhile reuses the existing connections when possible. In comparison to the java.net.http.HttpClient, which is simpler, but provides less control over the pooling. Config: HttpConfiguration.java
Setup choice: 

1. Max total connections 100: a starting value, will be tuned after the load testing.
2. Connections per route 20: a slow service can use at most 20 connections, meanwhile others won't get blocked. 
3. Connection config timeout 2: the time period to establish initial connection. Prevents unreachable host from trapping system resources.
4. Connect request timeout 5s: waiting for free slot from the pool. 
5. Response 5s: time gap between data packates. Prevents blocking a connection if there is a server-side issue. 

### 2. Forward Request Structure - Pass the necessary data only.
The incoming request is modified in order to send only the necessary information without modifying the core. 

1. Removed headers: 

* Hop-by-hop (connection, keep-alive, transfer-encoding, te, trailer, upgrade): they describe a single connection.
* Proxy credentials (proxy-authorization, proxy-authenticate): they are meant for the gateway itself, and forwarding them would leak them downstream.
* Recomputed (host, content-length): the HTTP client sets them correctly for the new request.

2. Body is passed as an array of bytes, to forward all the information unchanged, that could get lost during the encoding.
3. Http method is not modified, because modifing it will change what the endpoint does. 

### 3. application.yml - Routes defined in configuration.
All route configuration was moved from the code into an application.yml file, so routes can change without touching the core.

1. Configuration over code:

* No recompile: adding or changing a route is a config change, not a code change.
* Per-environment routes: each environment (dev, Docker) can define its own routes.

2. GatewayProperties is bound from the yml file using @ConfigurationProperties and registered as a bean, so it can be injected into any other bean.
3. RouteDefinition was introduced to hold the fields each route needs.

### 4. Migrations with Flyway
* Flyway owns a schema and Hibernate validates that entities match the tables. (ddl-auto: validate)
* Track schema changes: keep a version-controlled schema for the database.
* Database updates applied consistently across the environments.

### 5. Authentication & Authorization
* For a learning purpose I chose to use only a spring-security-crypto module out of the whole spring-security library. 
* Trade offs: in production I would use Spring Security, since it is tested and allows a lot of configuration possibilities. 
* BCrypt over SHA-256: SHA-256 is desinged to be very fast, which is not good for passwords, because cpu can try billion guesses per second. Meanwhile BCrypt was desinged to be slow and also includes salt. 
* Timing defense: to avoid account enumeration I chose to return the same exception response for both invalid password and account does not exists. However the attacker can measure the proccessing time and since passwords validation takes more than db access it can reveal which emails are registered. Therefore it was introduced a dummyHash and if the account does not exists it still runs encoder.matches() to make both paths take the same time. 
* Multiple roles per user: a user can hold several roles (e.g. a customer can also become a seller on a marketplace). Implemented as a many-to-many relation between `users` and `roles` through the `users_roles` table, added with a Flyway migration.
* Roles in the JWT: roles are stored in the token alongside the user id, so no DB lookup is required per request.
  * Trade-off: if a user's role changes, the old token keeps its access to protected APIs until a new token is issued.
* Route access types:
  * `PUBLIC`: no token required
  * `AUTHENTICATED`: any valid JWT
  * `ROLES`: a valid JWT plus at least one matching role (any-of)
* Secure by default: a missing access type defaults to `AUTHENTICATED`, and invalid combinations are rejected at startup.


### Docker containerization
* Multi-stage Dockerfile. The main purpose is to build the project first and then extract only the executable .jar file to the final image. Benchmark testing demonstrated that multistage building needs half of the full project image size (975 MB → 589 MB). 
* Since application is dependend on the database, I have added health check to make sure that the connection to db is set and it spun up succesfully before the spring-boot application. 
* All the internal communication between service is done inside single network, therefore only the gateway port is exposed. 
* Secrets are passed at runtime from a gitignored .env, never baked into the image.
* Volumes are needed to store the data outside of the containers lifecycle, so data survives docker compose down. 

### API Rate limiter
* I have researched multiple common rate limiting algorithms and selected 'Sliding Window Counter'. The main advantage is that fixes the well-known burst problem of fixed window. Also, it scales much better than sliding window log, which requirs to keep track of time requests. However, the main problem is that it assumes rather than tracking exact timestamp therefore can allow burst to slip through for uneven traffic. The calculation.
<p align="center">
  <img src="docs/diagrams/Sliding_window_computations.png" alt="Sliding window computations" width="700">
</p>

* If there are going to run multiple gateways, there must be a source of truth where the counters live, therefore I decided to implement it through a Redis storage. Also, the source of time will be also on the Redis server and called via TIME. 
* Parameters:  
  * Key structure: Authenticated: r:{route}:user:{id}:{n}. Non authenticated r:{route}:ip:{ip}:{n}.
  * Key TTL: equals 2x window size, because use it to compute the limit for the next window only.
  * Retry-After: set to the window size as a safe upper bound. 