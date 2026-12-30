import model.Hesap;
import model.IslemKaydi;
import service.AtmServisi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Path HESAP_DOSYASI = Path.of("hesaplar.csv");
    private static final Path ISLEM_DOSYASI = Path.of("islemler.csv");

    public static void main(String[] args) {
        AtmServisi servis = new AtmServisi(HESAP_DOSYASI, ISLEM_DOSYASI);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== ATM ve Hesap Yonetim Sistemi ===");
        System.out.println("Demo hesaplar -> 1001 (PIN: 1234) | 1002 (PIN: 2468) | 1003 (PIN: 1357)");

        while (true) {
            System.out.print("\nHesap No (cikis icin 'q'): ");
            String hesapNo = scanner.nextLine().trim();
            if (hesapNo.equalsIgnoreCase("q")) {
                System.out.println("ATM kapatildi.");
                break;
            }

            System.out.print("PIN: ");
            String pin = scanner.nextLine().trim();

            try {
                Hesap aktifHesap = servis.girisYap(hesapNo, pin);
                System.out.println("\nHos geldiniz, " + aktifHesap.getSahipAdi() + ".");
                oturumMenusu(servis, aktifHesap, scanner);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Giris basarisiz: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void oturumMenusu(AtmServisi servis, Hesap hesap, Scanner scanner) {
        boolean oturumAcik = true;

        while (oturumAcik) {
            System.out.println("\n--- Hesap: " + hesap.getHesapNo() + " (" + hesap.getSahipAdi() + ") ---");
            System.out.println("1. Bakiye ve Limit Sorgula");
            System.out.println("2. Para Yatir");
            System.out.println("3. Para Cek");
            System.out.println("4. Havale Yap");
            System.out.println("5. Hesap Ekstresi (Islem Gecmisi)");
            System.out.println("6. PIN Degistir");
            System.out.println("0. Oturumu Kapat");
            System.out.print("Seciminiz: ");

            String secim = scanner.nextLine().trim();

            try {
                switch (secim) {
                    case "1":
                        System.out.println("Guncel Bakiye        : " + hesap.getBakiye() + " TL");
                        System.out.println("Kalan Gunluk Limit   : " + hesap.getKalanGunlukLimit() + " TL");
                        break;
                    case "2":
                        BigDecimal yatirilacak = tutarAl(scanner, "Yatirilacak tutar (TL): ");
                        servis.paraYatir(hesap, yatirilacak);
                        System.out.println("Islem basarili. Guncel bakiye: " + hesap.getBakiye() + " TL");
                        break;
                    case "3":
                        BigDecimal cekilecek = tutarAl(scanner, "Cekilecek tutar (10 TL katlari): ");
                        servis.paraCek(hesap, cekilecek);
                        System.out.println("Islem basarili. Guncel bakiye: " + hesap.getBakiye() + " TL");
                        break;
                    case "4":
                        System.out.print("Alici Hesap No: ");
                        String aliciNo = scanner.nextLine().trim();
                        BigDecimal havaleTutari = tutarAl(scanner, "Havale tutari (TL): ");
                        System.out.print("Aciklama (istege bagli): ");
                        String aciklama = scanner.nextLine().trim();
                        servis.havaleYap(hesap, aliciNo, havaleTutari, aciklama);
                        System.out.println("Havale tamamlandi. Guncel bakiye: " + hesap.getBakiye() + " TL");
                        break;
                    case "5":
                        List<IslemKaydi> ekstre = servis.ekstreGetir(hesap.getHesapNo());
                        if (ekstre.isEmpty()) {
                            System.out.println("Henuz islem kaydi bulunmuyor.");
                        } else {
                            System.out.println("\n--- Hesap Ekstresi ---");
                            for (IslemKaydi k : ekstre) {
                                System.out.println(k);
                            }
                        }
                        break;
                    case "6":
                        System.out.print("Mevcut PIN: ");
                        String mevcut = scanner.nextLine().trim();
                        System.out.print("Yeni PIN (4 haneli): ");
                        String yeni = scanner.nextLine().trim();
                        servis.pinDegistir(hesap, mevcut, yeni);
                        System.out.println("PIN basariyla guncellendi.");
                        break;
                    case "0":
                        oturumAcik = false;
                        System.out.println("Oturum kapatildi.");
                        break;
                    default:
                        System.out.println("Gecersiz secim.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        }
    }

    private static BigDecimal tutarAl(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine().trim().replace(",", ".");
            try {
                return new BigDecimal(girdi).setScale(2, RoundingMode.HALF_UP);
            } catch (NumberFormatException e) {
                System.out.println("Lutfen gecerli bir tutar giriniz.");
            }
        }
    }
}
