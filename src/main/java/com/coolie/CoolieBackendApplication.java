package com.coolie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.URI;

@SpringBootApplication
public class CoolieBackendApplication {
    public static void main(String[] args) {
        applyRenderDatabaseEnvFallback();
        SpringApplication.run(CoolieBackendApplication.class, args);
    }

    private static void applyRenderDatabaseEnvFallback() {
        String datasourceUrl = System.getenv("SPRING_DATASOURCE_URL");
        String databaseUrl = System.getenv("DATABASE_URL");

        // Render may provide DATABASE_URL as postgres://user:pass@host:port/db.
        if ((datasourceUrl == null || datasourceUrl.isBlank()) && databaseUrl != null && !databaseUrl.isBlank()) {
            String jdbcUrl = toJdbcUrl(databaseUrl);
            if (jdbcUrl != null) {
                System.setProperty("SPRING_DATASOURCE_URL", jdbcUrl);
            }
        }

        String username = System.getenv("SPRING_DATASOURCE_USERNAME");
        String password = System.getenv("SPRING_DATASOURCE_PASSWORD");
        if ((username == null || username.isBlank()) && System.getenv("DATABASE_USERNAME") != null) {
            System.setProperty("SPRING_DATASOURCE_USERNAME", System.getenv("DATABASE_USERNAME"));
        }
        if ((password == null || password.isBlank()) && System.getenv("DATABASE_PASSWORD") != null) {
            System.setProperty("SPRING_DATASOURCE_PASSWORD", System.getenv("DATABASE_PASSWORD"));
        }
    }

    private static String toJdbcUrl(String rawDatabaseUrl) {
        try {
            URI uri = URI.create(rawDatabaseUrl);
            String scheme = uri.getScheme();
            if (scheme == null) {
                return null;
            }

            if ("jdbc".equalsIgnoreCase(scheme)) {
                return rawDatabaseUrl;
            }

            if (!"postgres".equalsIgnoreCase(scheme) && !"postgresql".equalsIgnoreCase(scheme)) {
                return null;
            }

            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String path = uri.getPath() == null ? "" : uri.getPath();
            String query = uri.getQuery();

            if (host == null || path.isBlank()) {
                return null;
            }

            String jdbc = "jdbc:postgresql://" + host + ":" + port + path;
            if (query != null && !query.isBlank()) {
                jdbc = jdbc + "?" + query;
            }

            String userInfo = uri.getUserInfo();
            if (userInfo != null && !userInfo.isBlank()) {
                String[] parts = userInfo.split(":", 2);
                if (parts.length > 0 && !parts[0].isBlank() && System.getenv("SPRING_DATASOURCE_USERNAME") == null) {
                    System.setProperty("SPRING_DATASOURCE_USERNAME", parts[0]);
                }
                if (parts.length == 2 && !parts[1].isBlank() && System.getenv("SPRING_DATASOURCE_PASSWORD") == null) {
                    System.setProperty("SPRING_DATASOURCE_PASSWORD", parts[1]);
                }
            }

            return jdbc;
        } catch (Exception ignored) {
            return null;
        }
    }
}
