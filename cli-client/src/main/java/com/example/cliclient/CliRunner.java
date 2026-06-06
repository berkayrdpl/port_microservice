package com.example.cliclient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class CliRunner implements CommandLineRunner {

    private final WebClient client;

    // Keep base URL for display (WebClient doesn't provide a baseUrl() getter).
    private final String baseUrl;

    private String currentUser = null;

    public CliRunner(@Value("${cli.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public void run(String... args) {
        System.out.println("\n=== Port Microservices CLI ===");
        System.out.println("Gateway: " + baseUrl);

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                printMenu();
                System.out.print("> ");
                String choice = sc.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> register(sc);
                        case "2" -> login(sc);
                        case "3" -> listBerths();
                        case "4" -> createBerth(sc);
                        case "5" -> reserveAndPay(sc);
                        case "6" -> showMyData();
                        case "7" -> healthCheckAll();
                        case "0" -> {
                            System.out.println("Bye 👋");
                            return;
                        }
                        default -> System.out.println("Geçersiz seçim.");
                    }
                } catch (WebClientResponseException e) {
                    System.out.println("HTTP Hatası: " + e.getRawStatusCode() + " " + e.getStatusText());
                    if (e.getResponseBodyAsString() != null && !e.getResponseBodyAsString().isBlank()) {
                        System.out.println("Detay: " + e.getResponseBodyAsString());
                    }
                } catch (Exception e) {
                    System.out.println("Hata: " + e.getMessage());
                }

                System.out.println();
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- Menü ---");
        System.out.println("1) Kullanıcı Kaydı (Register)");
        System.out.println("2) Giriş (Login)");
        System.out.println("3) Rıhtım Listele (List berths)");
        System.out.println("4) Rıhtım Ekle (Create berth)");
        System.out.println("5) Rezervasyon + Ödeme (Full flow)");
        System.out.println("6) Benim Rezervasyonlarım / Ödemelerim");
        System.out.println("7) Servis Health Check (gateway üzerinden)");
        System.out.println("0) Çıkış");
        System.out.println("Aktif kullanıcı: " + (currentUser == null ? "(yok)" : currentUser));
    }

    // ---------- Auth ----------

    private void register(Scanner sc) {
        System.out.print("Kullanıcı adı: ");
        String username = sc.nextLine().trim();
        System.out.print("Şifre: ");
        String password = sc.nextLine().trim();

        UserDto req = new UserDto(null, username, password);
        UserDto created = client.post()
                .uri("/auth/users")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(UserDto.class)
                .block();

        System.out.println("✅ Kayıt oluşturuldu. id=" + created.id());
        currentUser = created.username();
        safeLog("INFO", "user registered: " + created.username());
    }

    private void login(Scanner sc) {
        System.out.print("Kullanıcı adı: ");
        String username = sc.nextLine().trim();
        System.out.print("Şifre: ");
        String password = sc.nextLine().trim();

        LoginRequest req = new LoginRequest(username, password);
        String resp = client.post()
                .uri("/auth/auth/login")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        System.out.println("✅ " + resp);
        currentUser = username;
        safeLog("INFO", "login ok: " + username);
    }

    // ---------- Berth ----------

    private void listBerths() {
        List<BerthDto> berths = Arrays.asList(
                Objects.requireNonNull(client.get()
                        .uri("/berth/berths")
                        .retrieve()
                        .bodyToMono(BerthDto[].class)
                        .block())
        );

        if (berths.isEmpty()) {
            System.out.println("(Hiç rıhtım yok. 4 ile ekleyebilirsin.)");
            return;
        }

        System.out.println("\n--- Rıhtımlar ---");
        for (BerthDto b : berths) {
            System.out.println("- " + b.code() + " | " + b.description());
        }
    }

    private void createBerth(Scanner sc) {
        System.out.print("Rıhtım kodu (ör: B-01): ");
        String code = sc.nextLine().trim();
        System.out.print("Açıklama: ");
        String desc = sc.nextLine().trim();

        BerthDto created = client.post()
                .uri("/berth/berths")
                .bodyValue(new BerthDto(null, code, desc))
                .retrieve()
                .bodyToMono(BerthDto.class)
                .block();

        System.out.println("✅ Rıhtım eklendi: " + created.code());
        safeLog("INFO", "berth created: " + created.code());
    }

    // ---------- Full flow ----------

    private void reserveAndPay(Scanner sc) {
        ensureLoggedIn(sc);

        // Make sure there is at least one berth
        List<BerthDto> berths = Arrays.asList(
                Objects.requireNonNull(client.get()
                        .uri("/berth/berths")
                        .retrieve()
                        .bodyToMono(BerthDto[].class)
                        .block())
        );
        if (berths.isEmpty()) {
            System.out.println("⚠️ Önce en az 1 rıhtım eklemelisin (menü 4). ");
            return;
        }

        System.out.print("Gemi adı: ");
        String shipName = sc.nextLine().trim();

        System.out.print("Gemi uzunluğu (metre, ör: 180): ");
        double length = parseDouble(sc.nextLine().trim(), 100);

        System.out.print("Kaç gün yanaşacak? (ör: 3): ");
        int days = (int) parseDouble(sc.nextLine().trim(), 1);
        if (days <= 0) days = 1;

        System.out.println("\nRıhtım seç: ");
        for (int i = 0; i < berths.size(); i++) {
            System.out.println((i + 1) + ") " + berths.get(i).code() + " | " + berths.get(i).description());
        }
        System.out.print("Seçim (1-" + berths.size() + "): ");
        int idx = (int) parseDouble(sc.nextLine().trim(), 1) - 1;
        if (idx < 0 || idx >= berths.size()) idx = 0;

        BerthDto chosen = berths.get(idx);

        // 0) Availability check (dolu/boş geri bildirimi)
        AvailabilityDto availability = client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/reservation/reservations/availability")
                        .queryParam("berthCode", chosen.code())
                        .build())
                .retrieve()
                .bodyToMono(AvailabilityDto.class)
                .block();

        boolean isAvailable = availability != null && availability.available();
        if (!isAvailable) {
            System.out.println("\n❌ Seçtiğin rıhtım DOLU: " + chosen.code());
            System.out.println("Başka bir rıhtım seçip tekrar dene. (Rezervasyon yapılmadı)");
            safeLog("WARN", "reservation blocked (berth full) berth=" + chosen.code());
            return;
        }
        System.out.println("\n✅ Seçtiğin rıhtım BOŞ: " + chosen.code());

        // 1) Create reservation
        ReservationDto reservation = client.post()
                .uri("/reservation/reservations")
                .bodyValue(new ReservationDto(null, currentUser, chosen.code(), shipName, days))
                .retrieve()
                .bodyToMono(ReservationDto.class)
                .block();

        // 2) Compute price
        double amount = Pricing.calculate(chosen.code(), length, days);

        // 3) Create payment
        String reference = "RES-" + reservation.id()
                + "|USER-" + currentUser
                + "|SHIP-" + safeToken(shipName)
                + "|DAYS-" + days;

        PaymentDto payment = client.post()
                .uri("/payment/payments")
                .bodyValue(new PaymentDto(null, reference, amount))
                .retrieve()
                .bodyToMono(PaymentDto.class)
                .block();

        // 4) Notify + log (best-effort)
        safeLog("INFO", "reservation created id=" + reservation.id() + " berth=" + chosen.code());
        safeLog("INFO", "payment created id=" + payment.id() + " amount=" + payment.amount());
        safeNotify(currentUser, "Rezervasyon alındı. RezId=" + reservation.id() + ", Ödeme=" + payment.amount());

        System.out.println("\n✅ Rezervasyon tamam!" );
        System.out.println("- Rezervasyon ID: " + reservation.id());
        System.out.println("- Rıhtım: " + reservation.berthCode());
        System.out.println("- Gemi: " + reservation.shipName());
        System.out.println("- Gün: " + reservation.days());
        System.out.println("- Ödeme ID: " + payment.id());
        System.out.println("- Tutar: " + payment.amount());
        System.out.println("\nNot: Bu demo projede 'gemi limana yanaştı' gibi gerçek zamanlı durum yok;\nrezervasyon kaydı + ödeme kaydı üzerinden teyit ediyoruz.");
    }

    private void showMyData() {
        if (currentUser == null) {
            System.out.println("Önce login ol (menü 2). ");
            return;
        }

        ReservationDto[] reservations = client.get()
                .uri("/reservation/reservations")
                .retrieve()
                .bodyToMono(ReservationDto[].class)
                .block();

        PaymentDto[] payments = client.get()
                .uri("/payment/payments")
                .retrieve()
                .bodyToMono(PaymentDto[].class)
                .block();

        System.out.println("\n--- Rezervasyonlar (filter: customer=" + currentUser + ") ---");
        if (reservations != null) {
            Arrays.stream(reservations)
                    .filter(r -> currentUser.equals(r.customer()))
                    .forEach(r -> System.out.println("- id=" + r.id() + " berth=" + r.berthCode() + " ship=" + r.shipName() + " days=" + r.days()));
        }

        System.out.println("\n--- Ödemeler (reference içinde USER-" + currentUser + ") ---");
        if (payments != null) {
            Arrays.stream(payments)
                    .filter(p -> p.reference() != null && p.reference().contains("USER-" + currentUser))
                    .forEach(p -> System.out.println("- id=" + p.id() + " amount=" + p.amount() + " ref=" + p.reference()));
        }
    }

    private void healthCheckAll() {
        System.out.println("\n--- Health ---");
        System.out.println("gateway: " + getSilently("/health"));
        System.out.println("auth: " + getSilently("/auth/actuator/health"));
        System.out.println("berth: " + getSilently("/berth/actuator/health"));
        System.out.println("payment: " + getSilently("/payment/actuator/health"));
        System.out.println("reservation: " + getSilently("/reservation/actuator/health"));
        System.out.println("reporting: " + getSilently("/reporting/actuator/health"));
        System.out.println("notification: " + getSilently("/notification/actuator/health"));
        System.out.println("logging: " + getSilently("/logging/actuator/health"));
        System.out.println("monitoring: " + getSilently("/monitoring/actuator/health"));
        System.out.println("config: " + getSilently("/config/actuator/health"));
    }

    private String getSilently(String path) {
        try {
            return client.get().uri(path).retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return "DOWN (" + e.getClass().getSimpleName() + ")";
        }
    }

    // ---------- Helpers ----------

    private void ensureLoggedIn(Scanner sc) {
        if (currentUser != null) return;
        System.out.println("Önce login olman lazım.");
        login(sc);
    }

    private void safeNotify(String to, String message) {
        try {
            client.post()
                    .uri("/notification/notify")
                    .bodyValue(new NotificationRequest(to, message))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception ignored) {
        }
    }

    private void safeLog(String level, String message) {
        try {
            client.post()
                    .uri("/logging/logs")
                    .bodyValue(new LogRequest(level, LocalDateTime.now() + " " + message))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception ignored) {
        }
    }

    private static double parseDouble(String raw, double fallback) {
        try {
            return Double.parseDouble(raw);
        } catch (Exception e) {
            return fallback;
        }
    }

    private static String safeToken(String s) {
        return s == null ? "" : s.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    // ---------- DTOs ----------

    public record UserDto(Long id, String username, String password) {}

    public record LoginRequest(String username, String password) {}

    public record BerthDto(Long id, String code, String description) {}

    public record ReservationDto(Long id, String customer, String berthCode, String shipName, int days) {}

    public record AvailabilityDto(String berthCode, boolean available) {}

    public record PaymentDto(Long id, String reference, double amount) {}

    public record NotificationRequest(String to, String message) {}

    public record LogRequest(String level, String message) {}

    // ---------- Pricing ----------

    static class Pricing {
        /**
         * Basit ve "gerçekçi" görünen fiyatlama:
         * - baseRate: berth code'a göre (B-01 gibi) 100-250 arası
         * - lengthFactor: 0.8 - 1.8
         * - days ile çarp
         */
        static double calculate(String berthCode, double lengthMeters, int days) {
            double baseRate = switch (extractLastDigit(berthCode)) {
                case 1, 2 -> 120;
                case 3, 4 -> 150;
                case 5, 6 -> 180;
                case 7, 8 -> 210;
                case 9, 0 -> 240;
                default -> 160;
            };

            double lengthFactor;
            if (lengthMeters < 80) lengthFactor = 0.8;
            else if (lengthMeters < 140) lengthFactor = 1.0;
            else if (lengthMeters < 200) lengthFactor = 1.2;
            else if (lengthMeters < 260) lengthFactor = 1.4;
            else lengthFactor = 1.7;

            double raw = baseRate * lengthFactor * Math.max(1, days);
            return Math.round(raw * 100.0) / 100.0;
        }

        private static int extractLastDigit(String s) {
            if (s == null) return -1;
            for (int i = s.length() - 1; i >= 0; i--) {
                char c = s.charAt(i);
                if (Character.isDigit(c)) return Character.getNumericValue(c);
            }
            return -1;
        }
    }
}
