package com.dogununkizlari;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MySQL baglantisini, tablo olusturma/uyumluluk kontrolunu ve uygulama verilerinin
 * hem uygulama_verisi hem de iliskisel tablolarda saklanmasini yonetir.
 */
public final class DatabaseManager {
    private static final String[] TABLES = new String[] {
            "uygulama_verisi",
            "urunler",
            "kullanicilar",
            "siparisler",
            "siparis_kalemleri",
            "kuponlar",
            "kampanyalar"
    };

    private final DatabaseConfig config;
    private boolean connected = false;

    public DatabaseManager(DatabaseConfig config) {
        this.config = config;
    }

    public boolean isConnected() {
        return connected;
    }

    public DatabaseConfig getConfig() {
        return config;
    }

    public synchronized boolean connectAndInit() {
        if (config == null) {
            connected = false;
            return false;
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC surucusu bulunamadi (lib/mysql-connector-j-*.jar).");
            connected = false;
            return false;
        }

        try {
            ensureDatabaseExists();
            try (Connection conn = openConnection()) {
                initSchema(conn);
                ensureLegacyColumns(conn);
            }
            connected = true;
            return true;
        } catch (SQLException e) {
            System.err.println("MySQL baglantisi kurulamadi: " + e.getMessage());
            connected = false;
            return false;
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(config.getUrl(), config.getUser(), config.getPassword());
    }

    private void ensureDatabaseExists() {
        String url = config.getUrl();
        String dbName = extractDatabaseName(url);
        if (dbName == null || !dbName.matches("[A-Za-z0-9_]+")) {
            return;
        }
        // Veritabani adi olmadan sunucuya baglanip veritabanini olusturmayi dene.
        int schemeEnd = url.indexOf("://");
        if (schemeEnd < 0) {
            return;
        }
        int pathStart = url.indexOf('/', schemeEnd + 3);
        if (pathStart < 0) {
            return;
        }
        int queryStart = url.indexOf('?', pathStart);
        String serverUrl = url.substring(0, pathStart + 1) + (queryStart >= 0 ? url.substring(queryStart) : "");
        try (Connection conn = DriverManager.getConnection(serverUrl, config.getUser(), config.getPassword());
             Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException ignored) {
            // Kullanici yetkisi sinirliysa veya veritabani zaten varsa hedef URL ile devam edilir.
        }
    }

    private String extractDatabaseName(String url) {
        int schemeEnd = url.indexOf("://");
        if (schemeEnd < 0) {
            return null;
        }
        int pathStart = url.indexOf('/', schemeEnd + 3);
        if (pathStart < 0 || pathStart + 1 >= url.length()) {
            return null;
        }
        int queryStart = url.indexOf('?', pathStart);
        String db = queryStart >= 0 ? url.substring(pathStart + 1, queryStart) : url.substring(pathStart + 1);
        db = db.trim();
        return db.isEmpty() ? null : db;
    }

    private void initSchema(Connection conn) throws SQLException {
        String[] ddl = new String[] {
                "CREATE TABLE IF NOT EXISTS uygulama_verisi ("
                        + "anahtar VARCHAR(100) PRIMARY KEY, "
                        + "deger LONGTEXT NOT NULL, "
                        + "guncelleme_tarihi TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

                "CREATE TABLE IF NOT EXISTS urunler ("
                        + "id INT PRIMARY KEY, "
                        + "ad VARCHAR(200) NOT NULL, "
                        + "kategori VARCHAR(120), "
                        + "fiyat DECIMAL(10,2) NOT NULL, "
                        + "stok INT NOT NULL DEFAULT 0, "
                        + "puan INT DEFAULT 0, "
                        + "satis_sayisi INT DEFAULT 0, "
                        + "rozet VARCHAR(100), "
                        + "aciklama TEXT"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

                "CREATE TABLE IF NOT EXISTS kullanicilar ("
                        + "id VARCHAR(64) PRIMARY KEY, "
                        + "ad_soyad VARCHAR(150), "
                        + "kullanici_adi VARCHAR(100), "
                        + "eposta VARCHAR(150), "
                        + "puan INT DEFAULT 0, "
                        + "cuzdan DECIMAL(10,2) DEFAULT 0.00, "
                        + "telefon VARCHAR(40), "
                        + "adres TEXT"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

                "CREATE TABLE IF NOT EXISTS siparisler ("
                        + "id VARCHAR(64) PRIMARY KEY, "
                        + "musteri_id VARCHAR(64), "
                        + "musteri_adi VARCHAR(150), "
                        + "tarih VARCHAR(64), "
                        + "odeme_yontemi VARCHAR(100), "
                        + "ara_toplam DECIMAL(10,2) DEFAULT 0.00, "
                        + "kupon_kodu VARCHAR(50), "
                        + "toplam DECIMAL(10,2) DEFAULT 0.00, "
                        + "durum VARCHAR(50), "
                        + "teslimat_bilgisi TEXT"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

                "CREATE TABLE IF NOT EXISTS siparis_kalemleri ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "siparis_id VARCHAR(64) NOT NULL, "
                        + "urun_id INT, "
                        + "urun_adi VARCHAR(200), "
                        + "adet INT NOT NULL DEFAULT 1, "
                        + "birim_fiyat DECIMAL(10,2) NOT NULL DEFAULT 0.00, "
                        + "CONSTRAINT fk_siparis_kalemleri_siparis "
                        + "FOREIGN KEY (siparis_id) REFERENCES siparisler(id) ON DELETE CASCADE"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

                "CREATE TABLE IF NOT EXISTS kuponlar ("
                        + "id VARCHAR(64) PRIMARY KEY, "
                        + "kod VARCHAR(50) NOT NULL, "
                        + "tur VARCHAR(30), "
                        + "deger DECIMAL(10,2) DEFAULT 0.00, "
                        + "min_sepet DECIMAL(10,2) DEFAULT 0.00, "
                        + "maks_kullanim INT DEFAULT 1, "
                        + "kullanim_sayisi INT DEFAULT 0, "
                        + "aktif BOOLEAN DEFAULT TRUE"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

                "CREATE TABLE IF NOT EXISTS kampanyalar ("
                        + "id VARCHAR(64) PRIMARY KEY, "
                        + "baslik VARCHAR(200) NOT NULL, "
                        + "indirim_yuzdesi INT DEFAULT 0, "
                        + "odul_urun_id INT, "
                        + "aktif BOOLEAN DEFAULT TRUE"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
        };

        try (Statement st = conn.createStatement()) {
            for (String sql : ddl) {
                st.executeUpdate(sql);
            }
        }
    }

    private void ensureLegacyColumns(Connection conn) throws SQLException {
        // Eski bir 'urunler' tablosu varsa eksik sutunlari guvenli bicimde ekler.
        addColumnIfMissing(conn, "urunler", "kategori", "VARCHAR(120)");
        addColumnIfMissing(conn, "urunler", "puan", "INT DEFAULT 0");
        addColumnIfMissing(conn, "urunler", "satis_sayisi", "INT DEFAULT 0");
        addColumnIfMissing(conn, "urunler", "rozet", "VARCHAR(100)");
        addColumnIfMissing(conn, "urunler", "aciklama", "TEXT");
    }

    private void addColumnIfMissing(Connection conn, String table, String column, String definition) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getColumns(conn.getCatalog(), null, table, column)) {
            if (rs.next()) {
                return;
            }
        }
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("ALTER TABLE `" + table + "` ADD COLUMN `" + column + "` " + definition);
        }
    }

    public synchronized boolean hasData() throws SQLException {
        try (Connection conn = openConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM uygulama_verisi")) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public synchronized String loadStateJson() throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        boolean first = true;
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT anahtar, deger FROM uygulama_verisi ORDER BY anahtar");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append(SimpleJson.quote(rs.getString(1)));
                sb.append(':');
                sb.append(SimpleJson.quote(rs.getString(2)));
            }
        }
        sb.append('}');
        return sb.toString();
    }

    public synchronized void saveStateJson(String rawJson) throws SQLException {
        Object parsed = SimpleJson.parse(rawJson);
        Map<String, Object> root = SimpleJson.asMap(parsed);
        if (root == null) {
            throw new SQLException("Beklenen JSON nesnesi bulunamadi.");
        }

        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                upsertAppData(conn, root);

                String marketStateRaw = SimpleJson.asString(root.get("dk_market_state_v3"));
                if (marketStateRaw != null && !marketStateRaw.trim().isEmpty()) {
                    Map<String, Object> marketState = SimpleJson.asMap(SimpleJson.parse(marketStateRaw));
                    if (marketState != null) {
                        syncRelationalTables(conn, marketState);
                    }
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }
                throw new SQLException("MySQL kayit hatasi: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void upsertAppData(Connection conn, Map<String, Object> root) throws SQLException {
        String sql = "INSERT INTO uygulama_verisi (anahtar, deger) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE deger = VALUES(deger)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Map.Entry<String, Object> entry : root.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    continue;
                }
                ps.setString(1, truncate(entry.getKey(), 100));
                ps.setString(2, String.valueOf(entry.getValue()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void syncRelationalTables(Connection conn, Map<String, Object> state) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM siparis_kalemleri");
            st.executeUpdate("DELETE FROM siparisler");
            st.executeUpdate("DELETE FROM urunler");
            st.executeUpdate("DELETE FROM kullanicilar");
            st.executeUpdate("DELETE FROM kuponlar");
            st.executeUpdate("DELETE FROM kampanyalar");
        }

        insertProducts(conn, SimpleJson.asList(state.get("products")));
        insertUsers(conn, SimpleJson.asList(state.get("users")));
        insertOrders(conn, SimpleJson.asList(state.get("orders")));
        insertCoupons(conn, SimpleJson.asList(state.get("coupons")));
        insertCampaigns(conn, SimpleJson.asList(state.get("campaigns")));
    }

    private void insertProducts(Connection conn, List<Object> products) throws SQLException {
        if (products == null || products.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO urunler (id, ad, kategori, fiyat, stok, puan, satis_sayisi, rozet, aciklama) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object item : products) {
                Map<String, Object> p = SimpleJson.asMap(item);
                if (p == null) {
                    continue;
                }
                Integer id = SimpleJson.asIntegerOrNull(p.get("id"));
                if (id == null) {
                    continue;
                }
                ps.setInt(1, id);
                ps.setString(2, truncate(nonNull(SimpleJson.asString(p.get("name")), "Urun #" + id), 200));
                ps.setString(3, truncate(SimpleJson.asString(p.get("category")), 120));
                ps.setBigDecimal(4, toMoney(p.get("price")));
                ps.setInt(5, SimpleJson.asInt(p.get("stock"), 0));
                ps.setInt(6, SimpleJson.asInt(p.get("points"), 0));
                ps.setInt(7, SimpleJson.asInt(p.get("salesCount"), 0));
                ps.setString(8, truncate(SimpleJson.asString(p.get("badge")), 100));
                ps.setString(9, SimpleJson.asString(p.get("description")));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertUsers(Connection conn, List<Object> users) throws SQLException {
        if (users == null || users.isEmpty()) {
            return;
        }
        // Guvenlik icin duz metin kullanici sifresi bu tabloya kaydedilmez.
        String sql = "INSERT INTO kullanicilar (id, ad_soyad, kullanici_adi, eposta, puan, cuzdan, telefon, adres) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object item : users) {
                Map<String, Object> u = SimpleJson.asMap(item);
                if (u == null) {
                    continue;
                }
                String id = SimpleJson.asString(u.get("id"));
                if (id == null || id.isEmpty()) {
                    continue;
                }
                ps.setString(1, truncate(id, 64));
                ps.setString(2, truncate(SimpleJson.asString(u.get("fullName")), 150));
                ps.setString(3, truncate(SimpleJson.asString(u.get("username")), 100));
                ps.setString(4, truncate(SimpleJson.asString(u.get("email")), 150));
                ps.setInt(5, SimpleJson.asInt(u.get("points"), 0));
                ps.setBigDecimal(6, toMoney(u.get("wallet")));
                ps.setString(7, truncate(SimpleJson.asString(u.get("phone")), 40));
                ps.setString(8, SimpleJson.asString(u.get("address")));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertOrders(Connection conn, List<Object> orders) throws SQLException {
        if (orders == null || orders.isEmpty()) {
            return;
        }
        String orderSql = "INSERT INTO siparisler "
                + "(id, musteri_id, musteri_adi, tarih, odeme_yontemi, ara_toplam, kupon_kodu, toplam, durum, teslimat_bilgisi) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO siparis_kalemleri (siparis_id, urun_id, urun_adi, adet, birim_fiyat) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement orderPs = conn.prepareStatement(orderSql);
             PreparedStatement itemPs = conn.prepareStatement(itemSql)) {
            for (Object item : orders) {
                Map<String, Object> o = SimpleJson.asMap(item);
                if (o == null) {
                    continue;
                }
                String orderId = SimpleJson.asString(o.get("id"));
                if (orderId == null || orderId.isEmpty()) {
                    continue;
                }
                orderId = truncate(orderId, 64);

                orderPs.setString(1, orderId);
                orderPs.setString(2, truncate(SimpleJson.asString(o.get("customerId")), 64));
                orderPs.setString(3, truncate(SimpleJson.asString(o.get("customerName")), 150));
                orderPs.setString(4, truncate(SimpleJson.asString(o.get("date")), 64));
                orderPs.setString(5, truncate(SimpleJson.asString(o.get("paymentMethod")), 100));
                orderPs.setBigDecimal(6, toMoney(o.get("subtotal")));
                orderPs.setString(7, truncate(SimpleJson.asString(o.get("couponCode")), 50));
                orderPs.setBigDecimal(8, toMoney(o.get("total")));
                orderPs.setString(9, truncate(SimpleJson.asString(o.get("status")), 50));
                orderPs.setString(10, SimpleJson.asString(o.get("deliveryLabel")));
                orderPs.addBatch();

                List<Object> items = SimpleJson.asList(o.get("items"));
                if (items != null) {
                    for (Object lineObj : items) {
                        Map<String, Object> line = SimpleJson.asMap(lineObj);
                        if (line == null) {
                            continue;
                        }
                        itemPs.setString(1, orderId);
                        Integer productId = SimpleJson.asIntegerOrNull(line.get("productId"));
                        if (productId == null) {
                            itemPs.setNull(2, Types.INTEGER);
                        } else {
                            itemPs.setInt(2, productId);
                        }
                        itemPs.setString(3, truncate(SimpleJson.asString(line.get("name")), 200));
                        itemPs.setInt(4, Math.max(1, SimpleJson.asInt(line.get("qty"), 1)));
                        itemPs.setBigDecimal(5, toMoney(line.get("price")));
                        itemPs.addBatch();
                    }
                }
            }
            orderPs.executeBatch();
            itemPs.executeBatch();
        }
    }

    private void insertCoupons(Connection conn, List<Object> coupons) throws SQLException {
        if (coupons == null || coupons.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO kuponlar (id, kod, tur, deger, min_sepet, maks_kullanim, kullanim_sayisi, aktif) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object item : coupons) {
                Map<String, Object> c = SimpleJson.asMap(item);
                if (c == null) {
                    continue;
                }
                String id = SimpleJson.asString(c.get("id"));
                if (id == null || id.isEmpty()) {
                    continue;
                }
                ps.setString(1, truncate(id, 64));
                ps.setString(2, truncate(nonNull(SimpleJson.asString(c.get("code")), id), 50));
                ps.setString(3, truncate(SimpleJson.asString(c.get("type")), 30));
                ps.setBigDecimal(4, toMoney(c.get("value")));
                ps.setBigDecimal(5, toMoney(c.get("minCart")));
                ps.setInt(6, SimpleJson.asInt(c.get("maxUses"), 1));
                ps.setInt(7, SimpleJson.asInt(c.get("usedCount"), 0));
                ps.setBoolean(8, SimpleJson.asBoolean(c.get("active"), true));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertCampaigns(Connection conn, List<Object> campaigns) throws SQLException {
        if (campaigns == null || campaigns.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO kampanyalar (id, baslik, indirim_yuzdesi, odul_urun_id, aktif) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object item : campaigns) {
                Map<String, Object> cmp = SimpleJson.asMap(item);
                if (cmp == null) {
                    continue;
                }
                String id = SimpleJson.asString(cmp.get("id"));
                if (id == null || id.isEmpty()) {
                    continue;
                }
                ps.setString(1, truncate(id, 64));
                ps.setString(2, truncate(nonNull(SimpleJson.asString(cmp.get("title")), id), 200));
                ps.setInt(3, SimpleJson.asInt(cmp.get("discountPercent"), 0));
                Integer rewardId = SimpleJson.asIntegerOrNull(cmp.get("rewardProductId"));
                if (rewardId == null) {
                    ps.setNull(4, Types.INTEGER);
                } else {
                    ps.setInt(4, rewardId);
                }
                ps.setBoolean(5, SimpleJson.asBoolean(cmp.get("active"), true));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public synchronized Map<String, Integer> getTableCounts() throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        try (Connection conn = openConnection();
             Statement st = conn.createStatement()) {
            for (String table : TABLES) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM `" + table + "`")) {
                    counts.put(table, rs.next() ? rs.getInt(1) : 0);
                }
            }
        }
        return counts;
    }

    private BigDecimal toMoney(Object value) {
        double d = SimpleJson.asDouble(value, 0.0);
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            d = 0.0;
        }
        return BigDecimal.valueOf(d).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private String truncate(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLen ? value.substring(0, maxLen) : value;
    }

    private String nonNull(String value, String fallback) {
        return value != null && !value.trim().isEmpty() ? value : fallback;
    }
}
