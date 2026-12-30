package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class IslemKaydi {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LocalDateTime tarih;
    private final String hesapNo;
    private final IslemTuru tur;
    private final BigDecimal tutar;
    private final BigDecimal kalanBakiye;
    private final String aciklama;

    public IslemKaydi(LocalDateTime tarih, String hesapNo, IslemTuru tur,
                      BigDecimal tutar, BigDecimal kalanBakiye, String aciklama) {
        this.tarih = tarih;
        this.hesapNo = hesapNo;
        this.tur = tur;
        this.tutar = tutar;
        this.kalanBakiye = kalanBakiye;
        this.aciklama = aciklama;
    }

    public String getHesapNo() {
        return hesapNo;
    }

    public String toCsvSatiri() {
        String temizAciklama = aciklama.replace(",", ";");
        return tarih.format(FORMAT) + "," + hesapNo + "," + tur.name() + ","
                + tutar.toPlainString() + "," + kalanBakiye.toPlainString() + "," + temizAciklama;
    }

    public static IslemKaydi csvdenOku(String satir) {
        String[] p = satir.split(",", 6);
        if (p.length < 6) {
            return null;
        }
        return new IslemKaydi(
                LocalDateTime.parse(p[0].trim(), FORMAT),
                p[1].trim(),
                IslemTuru.valueOf(p[2].trim()),
                new BigDecimal(p[3].trim()),
                new BigDecimal(p[4].trim()),
                p[5].trim()
        );
    }

    @Override
    public String toString() {
        return String.format("[%s] %-15s | Tutar: %10s TL | Bakiye: %10s TL | %s",
                tarih.format(FORMAT),
                tur.getEtiket(),
                tutar.toPlainString(),
                kalanBakiye.toPlainString(),
                aciklama);
    }
}
