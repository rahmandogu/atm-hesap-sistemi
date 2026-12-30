package service;

import io.BankaDosyaYoneticisi;
import model.Hesap;
import model.IslemKaydi;
import model.IslemTuru;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AtmServisi {
    private static final BigDecimal BANKNOT_KATI = new BigDecimal("10.00");

    private final Path hesapDosyasi;
    private final Path islemDosyasi;
    private final Map<String, Hesap> hesaplar;

    public AtmServisi(Path hesapDosyasi, Path islemDosyasi) {
        this.hesapDosyasi = hesapDosyasi;
        this.islemDosyasi = islemDosyasi;
        this.hesaplar = BankaDosyaYoneticisi.hesaplariYukle(hesapDosyasi);
    }

    public Hesap girisYap(String hesapNo, String pin) {
        Hesap hesap = hesaplar.get(hesapNo);
        if (hesap == null) {
            throw new IllegalArgumentException("Hesap numarasi bulunamadi.");
        }
        if (hesap.isBlokeMi()) {
            throw new IllegalStateException("Bu hesap 3 hatali PIN denemesi nedeniyle bloke edilmistir.");
        }

        boolean dogru = hesap.pinDogrula(pin);
        BankaDosyaYoneticisi.hesaplariKaydet(hesapDosyasi, hesaplar);

        if (!dogru) {
            int kalanHak = Hesap.MAX_HATALI_GIRIS - hesap.getHataliGirisSayisi();
            if (hesap.isBlokeMi()) {
                throw new IllegalStateException("3 kez hatali PIN girildi. Hesap bloke edildi.");
            }
            throw new IllegalArgumentException("Hatali PIN. Kalan deneme hakki: " + kalanHak);
        }

        return hesap;
    }

    public void paraYatir(Hesap hesap, BigDecimal tutar) {
        BigDecimal netTutar = tutarDogrula(tutar);
        hesap.bakiyeArtir(netTutar);
        BankaDosyaYoneticisi.hesaplariKaydet(hesapDosyasi, hesaplar);

        IslemKaydi kayit = new IslemKaydi(
                LocalDateTime.now(),
                hesap.getHesapNo(),
                IslemTuru.PARA_YATIRMA,
                netTutar,
                hesap.getBakiye(),
                "ATM nakit yatirma"
        );
        BankaDosyaYoneticisi.islemKaydiEkle(islemDosyasi, kayit);
    }

    public void paraCek(Hesap hesap, BigDecimal tutar) {
        BigDecimal netTutar = tutarDogrula(tutar);

        // ATM'den yalnizca 10 TL ve katlari cekilebilir
        if (netTutar.remainder(BANKNOT_KATI).compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Para cekme tutari 10 TL ve katlari olmalidir.");
        }
        if (netTutar.compareTo(hesap.getBakiye()) > 0) {
            throw new IllegalArgumentException("Yetersiz bakiye.");
        }
        if (netTutar.compareTo(hesap.getKalanGunlukLimit()) > 0) {
            throw new IllegalArgumentException("Gunluk cekim limiti asildi. Kalan limit: "
                    + hesap.getKalanGunlukLimit().toPlainString() + " TL");
        }

        hesap.bakiyeAzalt(netTutar);
        hesap.gunlukCekimEkle(netTutar);
        BankaDosyaYoneticisi.hesaplariKaydet(hesapDosyasi, hesaplar);

        IslemKaydi kayit = new IslemKaydi(
                LocalDateTime.now(),
                hesap.getHesapNo(),
                IslemTuru.PARA_CEKME,
                netTutar,
                hesap.getBakiye(),
                "ATM nakit cekim"
        );
        BankaDosyaYoneticisi.islemKaydiEkle(islemDosyasi, kayit);
    }

    public void havaleYap(Hesap gonderen, String aliciHesapNo, BigDecimal tutar, String aciklama) {
        BigDecimal netTutar = tutarDogrula(tutar);

        if (gonderen.getHesapNo().equals(aliciHesapNo)) {
            throw new IllegalArgumentException("Kendi hesabiniza havale yapamazsiniz.");
        }
        Hesap alici = hesaplar.get(aliciHesapNo);
        if (alici == null) {
            throw new IllegalArgumentException("Alici hesap bulunamadi: " + aliciHesapNo);
        }
        if (alici.isBlokeMi()) {
            throw new IllegalStateException("Alici hesap bloke durumda oldugu icin islem yapilamadi.");
        }
        if (netTutar.compareTo(gonderen.getBakiye()) > 0) {
            throw new IllegalArgumentException("Yetersiz bakiye.");
        }

        gonderen.bakiyeAzalt(netTutar);
        alici.bakiyeArtir(netTutar);
        BankaDosyaYoneticisi.hesaplariKaydet(hesapDosyasi, hesaplar);

        String not = (aciklama == null || aciklama.isBlank()) ? "Havale" : aciklama.trim();
        LocalDateTime simdi = LocalDateTime.now();

        BankaDosyaYoneticisi.islemKaydiEkle(islemDosyasi, new IslemKaydi(
                simdi, gonderen.getHesapNo(), IslemTuru.HAVALE_GIDEN, netTutar, gonderen.getBakiye(),
                "Alici: " + alici.getHesapNo() + " (" + alici.getSahipAdi() + ") - " + not
        ));
        BankaDosyaYoneticisi.islemKaydiEkle(islemDosyasi, new IslemKaydi(
                simdi, alici.getHesapNo(), IslemTuru.HAVALE_GELEN, netTutar, alici.getBakiye(),
                "Gonderen: " + gonderen.getHesapNo() + " (" + gonderen.getSahipAdi() + ") - " + not
        ));
    }

    public void pinDegistir(Hesap hesap, String mevcutPin, String yeniPin) {
        if (!yeniPin.matches("[0-9]{4}")) {
            throw new IllegalArgumentException("Yeni PIN 4 haneli rakamlardan olusmalidir.");
        }
        if (mevcutPin.equals(yeniPin)) {
            throw new IllegalArgumentException("Yeni PIN mevcut PIN ile ayni olamaz.");
        }
        if (!hesap.pinDogrula(mevcutPin)) {
            BankaDosyaYoneticisi.hesaplariKaydet(hesapDosyasi, hesaplar);
            throw new IllegalArgumentException("Mevcut PIN hatali.");
        }

        hesap.pinGuncelle(yeniPin);
        BankaDosyaYoneticisi.hesaplariKaydet(hesapDosyasi, hesaplar);
    }

    public List<IslemKaydi> ekstreGetir(String hesapNo) {
        return BankaDosyaYoneticisi.hesapEkstresiOku(islemDosyasi, hesapNo);
    }

    private BigDecimal tutarDogrula(BigDecimal tutar) {
        if (tutar == null || tutar.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Tutar sifirdan buyuk olmalidir.");
        }
        return tutar.setScale(2, RoundingMode.HALF_UP);
    }
}
