package com.darii.gateway.config;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HttpConfiguration {

    /**
     * Configuration of the general connection manager.
     * Defines the basic parameters of manager: total max opened connections, their
     * distribution and connection timeout.
     * 
     * @return a custom pooling manager.
     */

    @Bean
    public PoolingHttpClientConnectionManager connectionManager() {
        PoolingHttpClientConnectionManager poolingManager = new PoolingHttpClientConnectionManager();
        poolingManager.setMaxTotal(100);
        poolingManager.setDefaultMaxPerRoute(20);

        ConnectionConfig connectionConfig = ConnectionConfig.custom().setConnectTimeout(Timeout.ofSeconds(2)).build();
        poolingManager.setDefaultConnectionConfig(connectionConfig);

        return poolingManager;
    }

    /**
     * Client settings, which sends the requests.
     * 
     * @param poolingManager connection pool that manages and reuses connection.
     * @return the client for request operations.
     */

    @Bean
    public CloseableHttpClient httpClient(PoolingHttpClientConnectionManager poolingManager) {
        RequestConfig config = RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.ofSeconds(5))
                .setResponseTimeout(Timeout.ofSeconds(5)).build();

        CloseableHttpClient client = HttpClients.custom().setConnectionManager(poolingManager)
                .setDefaultRequestConfig(config).build();

        return client;
    }
}
