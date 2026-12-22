package com.dogununkizlari;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * MySQL baglanti ayarlarini guvenli sekilde dis kaynaklardan okur.
 * Sifre hicbir zaman kaynak koda yazilmaz.
 */
public final class DatabaseConfig {
    public static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/dogunun_kizlari?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Istanbul&characterEncoding=UTF-8";
    public static final String DEFAULT_USER = "root";
    private static final String PLACEHOLDER_PASSWORD = "SIFRENIZI_BURAYA_YAZIN";

    private final String url;
    private final String user;
    private final String password;
    private final String source;

    private DatabaseConfig(String url, String user, String password, String source) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.source = source;
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public String getSource() {
        return source;
    }

    /**
     * Sirasiyla su kaynaklari kontrol eder:
     * 1) Ortam degiskenleri (DB_URL, DB_USER, DB_PASSWORD)
     * 2) Calisma klasorundeki ./config.properties
     * 3) Kullanici klasorundeki ~/DogununKizlariMarket/config.properties
     *
     * Gecerli bir sifre bulunamazsa null doner.
     */
    public static DatabaseConfig load() {
        String envPassword = System.getenv("DB_PASSWORD");
        if (isValidPassword(envPassword)) {
            String url = firstNonBlank(System.getenv("DB_URL"), DEFAULT_URL);
            String user = firstNonBlank(System.getenv("DB_USER"), DEFAULT_USER);
            return new DatabaseConfig(url, user, envPassword.trim(), "Ortam degiskenleri (DB_*)");
        }

        Path[] candidates = new Path[] {
                Paths.get("config.properties"),
                Paths.get(System.getProperty("user.home"), "DogununKizlariMarket", "config.properties")
        };

        for (Path path : candidates) {
            if (Files.isRegularFile(path)) {
                DatabaseConfig cfg = loadFromFile(path);
                if (cfg != null) {
                    return cfg;
                }
            }
        }
        return null;
    }

    private static DatabaseConfig loadFromFile(Path path) {
        Properties props = new Properties();
        try (Reader reader = new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            System.err.println("config.properties okunamadi (" + path + "): " + e.getMessage());
            return null;
        }
        String password = props.getProperty("db.password");
        if (!isValidPassword(password)) {
            return null;
        }
        String url = firstNonBlank(props.getProperty("db.url"), DEFAULT_URL);
        String user = firstNonBlank(props.getProperty("db.user"), DEFAULT_USER);
        return new DatabaseConfig(url, user, password.trim(), path.toAbsolutePath().normalize().toString());
    }

    private static boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }
        String trimmed = password.trim();
        return !trimmed.isEmpty() && !PLACEHOLDER_PASSWORD.equals(trimmed);
    }

    private static String firstNonBlank(String value, String fallback) {
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        return fallback;
    }
}
