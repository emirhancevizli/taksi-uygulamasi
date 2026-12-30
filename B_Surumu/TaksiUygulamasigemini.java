import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

public class TaksiUygulamasigemini {

    public enum Vakit {
        SABAH("1", "Sabah", 1.00),
        AKSAM("2", "Aksam", 1.10);

        private final String kod;
        private final String etiket;
        private final double carpan;

        Vakit(String kod, String etiket, double carpan) {
            this.kod = kod;
            this.etiket = etiket;
            this.carpan = carpan;
        }

        public static Vakit koddanBul(String girdi) {
            String temiz = girdi.trim();
            return Arrays.stream(values())
                .filter(v -> v.kod.equals(temiz))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Gecersiz vakit kodu: " + girdi));
        }
    }

    public record YolculukKaydi(
        int kayitNo,
        String yolcuAdSoyad,
        double mesafeKm,
        Vakit vakit,
        DayOfWeek gun,
        double ucretTl
    ) {
        public String ozetSatiri() {
            return String.format(
                Locale.US,
                "%d. %s | %.1f km | %s (%s) | %.2f TL",
                kayitNo, yolcuAdSoyad, mesafeKm, vakit.etiket, gun, ucretTl
            );
        }
    }

    @FunctionalInterface
    private interface UcretKurali {
        double uygula(double mevcutUcret, double km, Vakit vakit, DayOfWeek gun);
    }

    private static final class TarifeMotoru {
        private static final double ACILIS_UCRETI = 200.0;
        private static final double KM_UCRETI = 10.0;
        private static final double MIN_MESAFE = 0.0;
        private static final double MAX_MESAFE = 500.0;

        private final List<UcretKurali> kurallar = List.of(
            (u, km, v, g) -> u * v.carpan,
            (u, km, v, g) -> g == DayOfWeek.FRIDAY ? u * 0.75 : u,
            (u, km, v, g) -> km >= 10.0 ? u * 0.85 : u
        );

        public double hesapla(double km, Vakit vakit, DayOfWeek gun) {
            if (Double.isNaN(km) || Double.isInfinite(km) || km <= MIN_MESAFE || km > MAX_MESAFE) {
                throw new IllegalArgumentException("Mesafe 0 ile 500 km arasinda olmalidir.");
            }
            double tutar = ACILIS_UCRETI + (km * KM_UCRETI);
            for (UcretKurali kural : kurallar) {
                tutar = kural.uygula(tutar, km, vakit, gun);
            }
            return Math.round(tutar * 100.0) / 100.0;
        }
    }

    private static final class KayitDefteri {
        private final int kapasite;
        private final List<YolculukKaydi> kayitlar = new ArrayList<>();

        public KayitDefteri(int kapasite) {
            if (kapasite <= 0) {
                throw new IllegalArgumentException("Kapasite pozitif olmalidir.");
            }
            this.kapasite = kapasite;
        }

        public boolean doluMu() {
            return kayitlar.size() >= kapasite;
        }

        public boolean bosMu() {
            return kayitlar.isEmpty();
        }

        public int boyut() {
            return kayitlar.size();
        }

        public YolculukKaydi ekle(String ad, String soyad, double km, Vakit vakit, DayOfWeek gun, TarifeMotoru motor) {
            if (doluMu()) {
                throw new IllegalStateException("Kapasite dolu!");
            }
            String temizAd = zorunluMetin(ad, "Ad");
            String temizSoyad = zorunluMetin(soyad, "Soyad");
            double ucret = motor.hesapla(km, vakit, gun);

            YolculukKaydi yeni = new YolculukKaydi(
                kayitlar.size() + 1,
                temizAd + " " + temizSoyad,
                km,
                vakit,
                gun,
                ucret
            );
            kayitlar.add(yeni);
            return yeni;
        }

        public List<YolculukKaydi> siraliListe(Comparator<YolculukKaydi> comparator) {
            return kayitlar.stream()
                .sorted(Objects.requireNonNull(comparator))
                .toList();
        }

        public List<YolculukKaydi> adaGoreAra(String aranan) {
            String hedef = zorunluMetin(aranan, "Arama metni").toLowerCase(Locale.ROOT);
            return kayitlar.stream()
                .filter(k -> k.yolcuAdSoyad().toLowerCase(Locale.ROOT).contains(hedef))
                .toList();
        }

        public double toplamCiro() {
            return kayitlar.stream().mapToDouble(YolculukKaydi::ucretTl).sum();
        }

        public double ortalamaUcret() {
            return kayitlar.stream().mapToDouble(YolculukKaydi::ucretTl).average().orElse(0.0);
        }

        private static String zorunluMetin(String deger, String alanAdi) {
            if (deger == null || deger.trim().isEmpty()) {
                throw new IllegalArgumentException(alanAdi + " bos birakilamaz.");
            }
            return deger.trim();
        }
    }

    public static void main(String[] args) {
        KayitDefteri defter = new KayitDefteri(50);
        TarifeMotoru motor = new TarifeMotoru();

        try (Scanner girdi = new Scanner(System.in, "UTF-8")) {
            int secim = -1;
            while (secim != 0) {
                menuyuYazdir();
                secim = tamSayiOku(girdi, "Secim: ");

                switch (secim) {
                    case 1 -> kayitEkleAkisi(girdi, defter, motor);
                    case 2 -> listeleAkisi(girdi, defter);
                    case 3 -> aramaAkisi(girdi, defter);
                    case 4 -> ozetAkisi(defter);
                    case 0 -> System.out.println("Cikis yapiliyor.");
                    default -> System.out.println("Hatali secim!");
                }
            }
        }
    }

    private static void menuyuYazdir() {
        System.out.println("1 - Kayit Ekle");
        System.out.println("2 - Kayitlari Listele (Siralamali)");
        System.out.println("3 - Ada Gore Ara");
        System.out.println("4 - Ciro ve Ozet");
        System.out.println("0 - Cikis");
    }

    private static void kayitEkleAkisi(Scanner girdi, KayitDefteri defter, TarifeMotoru motor) {
        if (defter.doluMu()) {
            System.out.println("Kapasite dolu!");
            return;
        }
        try {
            String ad = metinOku(girdi, "Adinizi giriniz: ");
            String soyad = metinOku(girdi, "Soyadinizi giriniz: ");
            double km = ondalikliSayiOku(girdi, "Mesafeyi giriniz: ");
            Vakit vakit = vakitOku(girdi);
            DayOfWeek gun = LocalDate.now().getDayOfWeek();

            YolculukKaydi kayit = defter.ekle(ad, soyad, km, vakit, gun, motor);
            System.out.println("Kayit eklendi -> " + kayit.ozetSatiri());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Hata: " + ex.getMessage());
        }
    }

    private static void listeleAkisi(Scanner girdi, KayitDefteri defter) {
        if (defter.bosMu()) {
            System.out.println("Henuz kayit yok.");
            return;
        }
        System.out.print("Siralama (1: Kayit No, 2: Ucret Azalan, 3: Mesafe Artan): ");
        int tip = tamSayiOku(girdi, "Tercih: ");

        Comparator<YolculukKaydi> siralama = switch (tip) {
            case 2 -> Comparator.comparingDouble(YolculukKaydi::ucretTl).reversed();
            case 3 -> Comparator.comparingDouble(YolculukKaydi::mesafeKm);
            default -> Comparator.comparingInt(YolculukKaydi::kayitNo);
        };

        for (YolculukKaydi kayit : defter.siraliListe(siralama)) {
            System.out.println(kayit.ozetSatiri());
        }
    }

    private static void aramaAkisi(Scanner girdi, KayitDefteri defter) {
        if (defter.bosMu()) {
            System.out.println("Henuz kayit yok.");
            return;
        }
        try {
            String aranan = metinOku(girdi, "Aranacak ad/soyad: ");
            List<YolculukKaydi> bulunanlar = defter.adaGoreAra(aranan);
            if (bulunanlar.isEmpty()) {
                System.out.println("Kayit bulunamadi.");
                return;
            }
            bulunanlar.forEach(k -> System.out.println(k.ozetSatiri()));
        } catch (IllegalArgumentException ex) {
            System.out.println("Hata: " + ex.getMessage());
        }
    }

    private static void ozetAkisi(KayitDefteri defter) {
        if (defter.bosMu()) {
            System.out.println("Henuz kayit yok.");
            return;
        }
        System.out.printf(
            Locale.US,
            "Kayit: %d | Toplam Ciro: %.2f TL | Ortalama: %.2f TL%n",
            defter.boyut(),
            defter.toplamCiro(),
            defter. ortalamaUcret()
        );
    }

    private static String metinOku(Scanner girdi, String mesaj) {
        System.out.print(mesaj);
        return girdi.nextLine();
    }

    private static Vakit vakitOku(Scanner girdi) {
        while (true) {
            System.out.print("Sabah(1)/Aksam(2) seciniz: ");
            try {
                return Vakit.koddanBul(girdi.nextLine());
            } catch (IllegalArgumentException ex) {
                System.out.println("Hatali giris yaptiniz, tekrar deneyin.");
            }
        }
    }

    private static int tamSayiOku(Scanner girdi, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            if (girdi.hasNextInt()) {
                int deger = girdi.nextInt();
                girdi.nextLine();
                return deger;
            }
            System.out.println("Hatali giris! Lutfen tam sayi giriniz.");
            girdi.nextLine();
        }
    }

    private static double ondalikliSayiOku(Scanner girdi, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            if (girdi.hasNextDouble()) {
                double deger = girdi.nextDouble();
                girdi.nextLine();
                return deger;
            }
            System.out.println("Hatali giris! Lutfen sayisal deger giriniz.");
            girdi.nextLine();
        }
    }
}
