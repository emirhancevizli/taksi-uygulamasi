import java.util.Scanner;
import java.time.DayOfWeek;
import java.time.LocalDate;

public class TaksiuygulamasiA {
    public static void main(String[] args) {
        Scanner girdi = new Scanner(System.in, "UTF-8");

        int kapasite = 50;
        String[] yolcular = new String[kapasite];
        double[] mesafeler = new double[kapasite];
        double[] ucretler = new double[kapasite];
        int kayitSayisi = 0;

        String secim = "";
        while (!secim.equals("0")) {
            System.out.println("1 - Kayit Ekle");
            System.out.println("2 - Kayitlari Listele");
            System.out.println("3 - Kayit No ile Ara");
            System.out.println("0 - Cikis");
            System.out.print("Secim: ");
            secim = girdi.nextLine();

            switch (secim) {
                case "1":
                    if (kayitSayisi >= kapasite) {
                        System.out.println("Kapasite dolu!");
                        break;
                    }

                    String ad = "";
                    while (ad.equals("")) {
                        System.out.print("Adinizi giriniz: ");
                        ad = girdi.nextLine();
                        if (ad.equals("")) {
                            System.out.println("Ad bos olamaz, tekrar deneyin.");
                        }
                    }

                    String soyad = "";
                    while (soyad.equals("")) {
                        System.out.print("Soyadinizi giriniz: ");
                        soyad = girdi.nextLine();
                        if (soyad.equals("")) {
                            System.out.println("Soyad bos olamaz, tekrar deneyin.");
                        }
                    }

                    DayOfWeek gun = LocalDate.now().getDayOfWeek();

                    double km = -1;
                    while (km <= 0 || km > 500) {
                        System.out.print("Mesafeyi giriniz (0-500 km): ");
                        String kmMetin = girdi.nextLine().replace(",", ".");
                        if (kmMetin.equals("")) {
                            System.out.println("Hatali mesafe! 0 ile 500 km arasinda olmali.");
                            continue;
                        }
                        boolean gecerliSayi = true;
                        int noktaSayisi = 0;
                        for (int i = 0; i < kmMetin.length(); i++) {
                            char c = kmMetin.charAt(i);
                            if (c == '.') {
                                noktaSayisi++;
                                if (noktaSayisi > 1) {
                                    gecerliSayi = false;
                                    break;
                                }
                            } else if (c < '0' || c > '9') {
                                gecerliSayi = false;
                                break;
                            }
                        }
                        if (!gecerliSayi || kmMetin.equals(".")) {
                            System.out.println("Hatali giris! Sayi giriniz.");
                            continue;
                        }
                        km = Double.parseDouble(kmMetin);
                        if (km <= 0 || km > 500) {
                            System.out.println("Hatali mesafe! 0 ile 500 km arasinda olmali.");
                        }
                    }

                    String vakit = "";
                    while (!vakit.equals("1") && !vakit.equals("2")) {
                        System.out.print("Sabah(1)/Aksam(2) seciniz: ");
                        vakit = girdi.nextLine();
                        if (!vakit.equals("1") && !vakit.equals("2")) {
                            System.out.println("Hatali giris yaptiniz, sadece 1 veya 2 secin.");
                        }
                    }

                    double ucret = 200 + (km * 10);

                    if (vakit.equals("2")) {
                        ucret *= 1.10;
                    }

                    if (gun == DayOfWeek.FRIDAY) {
                        ucret *= 0.75;
                    }

                    if (km >= 10) {
                        ucret *= 0.85;
                    }

                    yolcular[kayitSayisi] = ad + " " + soyad;
                    mesafeler[kayitSayisi] = km;
                    ucretler[kayitSayisi] = ucret;
                    kayitSayisi++;
                    System.out.println("Kayit eklendi. Toplam kayit: " + kayitSayisi);
                    break;

                case "2":
                    if (kayitSayisi == 0) {
                        System.out.println("Henuz kayit yok.");
                    } else {
                        for (int i = 0; i < kayitSayisi; i++) {
                            System.out.println((i + 1) + ". " + yolcular[i] + " | " + mesafeler[i] + " km | " + ucretler[i] + " TL");
                        }
                    }
                    break;

                case "3":
                    if (kayitSayisi == 0) {
                        System.out.println("Henuz kayit yok.");
                    } else {
                        System.out.print("Kayit no: ");
                        String noMetin = girdi.nextLine();
                        boolean sadeceRakam = !noMetin.equals("");
                        for (int i = 0; i < noMetin.length(); i++) {
                            char c = noMetin.charAt(i);
                            if (c < '0' || c > '9') {
                                sadeceRakam = false;
                                break;
                            }
                        }
                        if (!sadeceRakam) {
                            System.out.println("Kayit bulunamadi.");
                        } else {
                            int no = Integer.parseInt(noMetin);
                            if (no >= 1 && no <= kayitSayisi) {
                                System.out.println(no + ". " + yolcular[no - 1] + " | " + mesafeler[no - 1] + " km | " + ucretler[no - 1] + " TL");
                            } else {
                                System.out.println("Kayit bulunamadi.");
                            }
                        }
                    }
                    break;

                case "0":
                    System.out.println("Cikis yapiliyor.");
                    break;

                default:
                    System.out.println("Hatali secim!");
                    break;
            }
        }
    }
}
