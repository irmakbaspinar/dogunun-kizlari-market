package com.dogununkizlari;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Map;

/**
 * Dogunun Kizlari Market - Java + MySQL baslaticisi.
 * index.html arayuzunu 127.0.0.1 uzerinde yayinlar, verileri MySQL veritabanina
 * (ve yerel yedek dosyasina) kaydeder.
 */
public class Main {
    private static final int PORT = 8766;
    private static final String HOST = "127.0.0.1:" + PORT;
    private static final String ADRES = "http://" + HOST + "/";
    private static final Path KLASOR = Paths.get(System.getProperty("user.home"), "DogununKizlariMarket");
    private static final Path VERI = KLASOR.resolve("veri.json");
    private static final Path YEDEK = KLASOR.resolve("veri.yedek.json");

    // Sayfanin localStorage cagrilarini Java sunucusuna (/veri) baglar.
    private static final String KOPRU =
          "<script>(function(){\n"
        + "var veri=__VERI__;\n"
        + "var P=Storage.prototype,al=P.getItem,yaz=P.setItem,sil=P.removeItem;\n"
        + "var depo=window.localStorage,BEKLEYEN='dk_bekleyen',zamanlayici=null;\n"
        + "function gonder(){var govde=JSON.stringify(veri);\n"
        + "try{var x=new XMLHttpRequest();x.open('POST','/veri',false);x.setRequestHeader('X-Market','1');\n"
        + "x.send(govde);if(x.status!==204)throw 0;\n"
        + "sil.call(depo,BEKLEYEN);clearInterval(zamanlayici);zamanlayici=null;\n"
        + "}catch(e){try{yaz.call(depo,BEKLEYEN,govde);}catch(f){}\n"
        + "if(!zamanlayici)zamanlayici=setInterval(gonder,3000);}}\n"
        + "try{var b=al.call(depo,BEKLEYEN);if(b){veri=JSON.parse(b);gonder();}}catch(e){}\n"
        + "P.getItem=function(k){if(this!==depo)return al.call(this,k);\n"
        + "return Object.prototype.hasOwnProperty.call(veri,k)?veri[k]:null;};\n"
        + "P.setItem=function(k,v){if(this!==depo)return yaz.call(this,k,v);veri[k]=String(v);gonder();};\n"
        + "P.removeItem=function(k){if(this!==depo)return sil.call(this,k);delete veri[k];gonder();};\n"
        + "})();</script>\n";

    private static DatabaseManager dbManager;

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("kapat")) {
            eskisiniKapat();
            return;
        }
        Files.createDirectories(KLASOR);
        byte[] html = sayfayiOku();

        veritabaniniHazirla();

        // Onceki calistirma hala aciksa kapatilir, boylece her zaman guncel sayfa gelir.
        eskisiniKapat();
        HttpServer sunucu = null;
        for (int deneme = 1; sunucu == null; deneme++) {
            try {
                sunucu = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), PORT), 0);
            } catch (BindException e) {
                if (deneme == 20) {
                    hata(PORT + " numarali baglanti noktasini baska bir program kullaniyor.");
                    return;
                }
                Thread.sleep(250);
            }
        }

        sunucu.createContext("/", istek -> {
            try {
                karsila(istek, html);
            } catch (Exception e) {
                e.printStackTrace();
                cevapla(istek, 500, "text/plain; charset=utf-8", new byte[0]);
            } finally {
                istek.close();
            }
        });
        sunucu.start();

        System.out.println("==========================================");
        System.out.println("Dogunun Kizlari Market calisiyor!");
        System.out.println("Adres : " + ADRES);
        if (dbManager != null && dbManager.isConnected()) {
            System.out.println("Depo  : MySQL (" + dbManager.getConfig().getSource() + ")");
        } else {
            System.out.println("Depo  : Yerel JSON (" + VERI + ")");
        }
        System.out.println("Kapat : KAPAT.bat veya Ctrl+C");
        System.out.println("==========================================");

        if (!Boolean.getBoolean("market.sessiz")) {
            tarayiciAc();
        }
    }

    private static void veritabaniniHazirla() {
        DatabaseConfig config = DatabaseConfig.load();
        if (config == null) {
            System.out.println("Bilgi: MySQL ayari bulunamadi. Yerel JSON yedek modu kullanilacak.");
            System.out.println("MySQL baglantisi icin config.properties.example dosyasini config.properties");
            System.out.println("olarak kopyalayip kendi sifrenizi girebilir veya DB_PASSWORD ortam degiskenini ayarlayabilirsiniz.");
            return;
        }
        DatabaseManager manager = new DatabaseManager(config);
        if (!manager.connectAndInit()) {
            System.out.println("Uyari: MySQL baglantisi basarisiz oldu. Yerel JSON yedek modu kullanilacak.");
            return;
        }
        dbManager = manager;
        System.out.println("MySQL baglantisi basarili: " + config.getUrl());

        // MySQL bos ise ve diskte eski veri.json varsa ilk acilista otomatik aktar.
        try {
            if (!dbManager.hasData() && Files.exists(VERI)) {
                String eskiJson = Files.readString(VERI, StandardCharsets.UTF_8);
                if (eskiJson != null && eskiJson.trim().startsWith("{")) {
                    dbManager.saveStateJson(eskiJson);
                    System.out.println("Mevcut yerel veriler (" + VERI + ") MySQL veritabanina aktarildi.");
                }
            }
        } catch (Exception e) {
            System.err.println("Yerel veri aktarimi sirasinda hata: " + e.getMessage());
        }
    }

    private static void karsila(HttpExchange istek, byte[] html) throws IOException {
        // Yalnizca bu bilgisayardaki market sayfasindan gelen istekler kabul edilir.
        if (!HOST.equals(istek.getRequestHeaders().getFirst("Host"))) {
            cevapla(istek, 403, "text/plain; charset=utf-8", new byte[0]);
            return;
        }
        String yol = istek.getRequestURI().getPath();
        String yontem = istek.getRequestMethod();

        if (yontem.equals("GET") && (yol.equals("/") || yol.equals("/index.html"))) {
            cevapla(istek, 200, "text/html; charset=utf-8", sayfaHazirla(html));
        } else if (yontem.equals("GET") && yol.equals("/api/health")) {
            cevapla(istek, 200, "application/json; charset=utf-8", healthJson().getBytes(StandardCharsets.UTF_8));
        } else if (yontem.equals("POST") && yol.equals("/kapat")
                && "1".equals(istek.getRequestHeaders().getFirst("X-Market"))) {
            cevapla(istek, 204, "text/plain", new byte[0]);
            istek.close();
            System.exit(0);
        } else if (yontem.equals("POST") && yol.equals("/veri")
                && "1".equals(istek.getRequestHeaders().getFirst("X-Market"))) {
            try (InputStream in = istek.getRequestBody()) {
                kaydet(in.readAllBytes());
            }
            cevapla(istek, 204, "text/plain", new byte[0]);
        } else {
            cevapla(istek, 404, "text/plain; charset=utf-8", new byte[0]);
        }
    }

    private static String healthJson() {
        boolean mysqlActive = dbManager != null && dbManager.isConnected();
        StringBuilder sb = new StringBuilder();
        sb.append("{\"status\":\"ok\",\"storage\":")
          .append(SimpleJson.quote(mysqlActive ? "mysql" : "local-json"));
        if (mysqlActive) {
            try {
                Map<String, Integer> counts = dbManager.getTableCounts();
                sb.append(",\"counts\":{");
                boolean first = true;
                for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                    if (!first) {
                        sb.append(',');
                    }
                    first = false;
                    sb.append(SimpleJson.quote(entry.getKey())).append(':').append(entry.getValue());
                }
                sb.append('}');
            } catch (SQLException e) {
                sb.append(",\"error\":").append(SimpleJson.quote(e.getMessage()));
            }
        }
        sb.append('}');
        return sb.toString();
    }

    private static synchronized byte[] sayfaHazirla(byte[] html) throws IOException {
        String veri = "{}";
        if (dbManager != null && dbManager.isConnected()) {
            try {
                veri = dbManager.loadStateJson();
            } catch (SQLException e) {
                System.err.println("MySQL okuma hatasi, yerel dosyaya donuluyor: " + e.getMessage());
                if (Files.exists(VERI)) {
                    veri = Files.readString(VERI, StandardCharsets.UTF_8);
                }
            }
        } else if (Files.exists(VERI)) {
            veri = Files.readString(VERI, StandardCharsets.UTF_8);
        }

        // "</script>" iceren metinlerin ve satir ayiricilarin sayfayi bozmasini onler.
        String guvenliVeri = veri.replace("<", "\\u003c")
                                 .replace("\u2028", "\\u2028")
                                 .replace("\u2029", "\\u2029");
        String kopru = KOPRU.replace("__VERI__", guvenliVeri);
        String sayfa = new String(html, StandardCharsets.UTF_8);
        int yer = sayfa.indexOf("<head>") + "<head>".length();
        return (sayfa.substring(0, yer) + "\n" + kopru + sayfa.substring(yer)).getBytes(StandardCharsets.UTF_8);
    }

    private static synchronized void kaydet(byte[] icerik) throws IOException {
        if (icerik.length < 2 || icerik[0] != '{' || icerik[icerik.length - 1] != '}') {
            throw new IOException("Eksik veri, kaydedilmedi.");
        }
        if (dbManager != null && dbManager.isConnected()) {
            try {
                dbManager.saveStateJson(new String(icerik, StandardCharsets.UTF_8));
            } catch (SQLException e) {
                System.err.println("MySQL yazma hatasi (yerel yedek yine kaydedilecek): " + e.getMessage());
            }
        }

        Path gecici = KLASOR.resolve("veri.tmp");
        Files.write(gecici, icerik);
        if (Files.exists(VERI)) {
            try {
                Files.copy(VERI, YEDEK, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        for (int deneme = 1; ; deneme++) {
            try {
                Files.move(gecici, VERI, StandardCopyOption.REPLACE_EXISTING);
                return;
            } catch (IOException e) {
                if (deneme == 10) {
                    Files.write(VERI, icerik);
                    return;
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException kesildi) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    private static void cevapla(HttpExchange istek, int kod, String tur, byte[] govde) throws IOException {
        istek.getResponseHeaders().set("Content-Type", tur);
        istek.getResponseHeaders().set("Cache-Control", "no-store");
        istek.sendResponseHeaders(kod, govde.length == 0 ? -1 : govde.length);
        if (govde.length > 0) {
            try (OutputStream out = istek.getResponseBody()) {
                out.write(govde);
            }
        }
    }

    private static byte[] sayfayiOku() throws IOException {
        try (InputStream in = Main.class.getResourceAsStream("/index.html")) {
            if (in != null) {
                return in.readAllBytes();
            }
        }
        for (String aday : new String[] {"src/main/resources/index.html", "src/index.html", "index.html"}) {
            if (Files.exists(Paths.get(aday))) {
                return Files.readAllBytes(Paths.get(aday));
            }
        }
        throw new IOException("index.html bulunamadi.");
    }

    private static void eskisiniKapat() {
        try {
            HttpURLConnection b = (HttpURLConnection) URI.create(ADRES + "kapat").toURL().openConnection(Proxy.NO_PROXY);
            b.setConnectTimeout(1000);
            b.setReadTimeout(2000);
            b.setRequestMethod("POST");
            b.setRequestProperty("X-Market", "1");
            b.getResponseCode();
        } catch (IOException e) {
            // Calisan bir kopya yok.
        }
    }

    private static void tarayiciAc() {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(ADRES));
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Tarayicinizda su adresi acin: " + ADRES);
    }

    private static void hata(String mesaj) {
        System.err.println(mesaj);
        if (!GraphicsEnvironment.isHeadless()) {
            javax.swing.JOptionPane.showMessageDialog(null, mesaj);
        }
    }
}
