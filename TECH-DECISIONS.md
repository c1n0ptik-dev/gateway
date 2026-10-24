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

