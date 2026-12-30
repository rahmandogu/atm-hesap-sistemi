package io;

import model.Hesap;
import model.IslemKaydi;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BankaDosyaYoneticisi {
    private static final String HESAP_BASLIK = "hesapNo,sahipAdi,pinHash,bakiye,gunlukCekilen,blokeMi,hataliGirisSayisi";
    private static final String ISLEM_BASLIK = "tarih,hesapNo,tur,tutar,kalanBakiye,aciklama";

    public static Map<String, Hesap> hesaplariYukle(Path dosyaYolu) {
        Map<String, Hesap> hesaplar = new LinkedHashMap<>();

        if (!Files.exists(dosyaYolu)) {
            hesaplar.put("1001", new Hesap("1001", "Ahmet Yilmaz", Hesap.pinHashle("1234"),
                    new BigDecimal("18500.00"), BigDecimal.ZERO, false, 0));
            hesaplar.put("1002", new Hesap("1002", "Ayse Demir", Hesap.pinHashle("2468"),
                    new BigDecimal("24000.00"), BigDecimal.ZERO, false, 0));
            hesaplar.put("1003", new Hesap("1003", "Mehmet Kaya", Hesap.pinHashle("1357"),
                    new BigDecimal("9250.00"), BigDecimal.ZERO, false, 0));
            hesaplariKaydet(dosyaYolu, hesaplar);
            return hesaplar;
        }

        try (BufferedReader br = Files.newBufferedReader(dosyaYolu, StandardCharsets.UTF_8)) {
            String satir;
            boolean ilk = true;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                if (ilk && satir.startsWith("hesapNo,")) {
                    ilk = false;
                    continue;
                }
                ilk = false;
                try {
                    Hesap h = Hesap.csvdenOku(satir);
                    if (h != null) {
                        hesaplar.put(h.getHesapNo(), h);
                    }
                } catch (RuntimeException e) {
                    System.err.println("Bozuk hesap satiri atlandi: " + satir);
                }
            }
        } catch (IOException e) {
            System.err.println("Hesap dosyasi okunamadi: " + e.getMessage());
        }

        return hesaplar;
    }

    public static void hesaplariKaydet(Path dosyaYolu, Map<String, Hesap> hesaplar) {
        try (BufferedWriter bw = Files.newBufferedWriter(dosyaYolu, StandardCharsets.UTF_8)) {
            bw.write(HESAP_BASLIK);
            bw.newLine();
            for (Hesap h : hesaplar.values()) {
                bw.write(h.toCsvSatiri());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Hesaplar kaydedilemedi: " + e.getMessage());
        }
    }

    public static void islemKaydiEkle(Path dosyaYolu, IslemKaydi kayit) {
        try {
            boolean yeni = !Files.exists(dosyaYolu) || Files.size(dosyaYolu) == 0;
            StringBuilder sb = new StringBuilder();
            if (yeni) {
                sb.append(ISLEM_BASLIK).append(System.lineSeparator());
            }
            sb.append(kayit.toCsvSatiri()).append(System.lineSeparator());

            Files.writeString(
                    dosyaYolu,
                    sb.toString(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Islem kaydi yazilamadi: " + e.getMessage());
        }
    }

    public static List<IslemKaydi> hesapEkstresiOku(Path dosyaYolu, String hesapNo) {
        List<IslemKaydi> sonuc = new ArrayList<>();
        if (!Files.exists(dosyaYolu)) {
            return sonuc;
        }

        try (BufferedReader br = Files.newBufferedReader(dosyaYolu, StandardCharsets.UTF_8)) {
            String satir;
            boolean ilk = true;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                if (ilk && satir.startsWith("tarih,")) {
                    ilk = false;
                    continue;
                }
                ilk = false;
                try {
                    IslemKaydi k = IslemKaydi.csvdenOku(satir);
                    if (k != null && k.getHesapNo().equals(hesapNo)) {
                        sonuc.add(k);
                    }
                } catch (RuntimeException e) {
                    // Hatali log satirini atla
                }
            }
        } catch (IOException e) {
            System.err.println("Ekstre okunamadi: " + e.getMessage());
        }
        return sonuc;
    }
}
