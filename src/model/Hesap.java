package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Hesap {
    public static final int MAX_HATALI_GIRIS = 3;
    public static final BigDecimal GUNLUK_CEKIM_LIMITI = new BigDecimal("15000.00");

    private final String hesapNo;
    private final String sahipAdi;
    private String pinHash;
    private BigDecimal bakiye;
    private BigDecimal gunlukCekilen;
    private boolean blokeMi;
    private int hataliGirisSayisi;

    public Hesap(String hesapNo, String sahipAdi, String pinHash, BigDecimal bakiye,
                 BigDecimal gunlukCekilen, boolean blokeMi, int hataliGirisSayisi) {
        this.hesapNo = hesapNo;
        this.sahipAdi = sahipAdi;
        this.pinHash = pinHash;
        this.bakiye = bakiye.setScale(2, RoundingMode.HALF_UP);
        this.gunlukCekilen = gunlukCekilen.setScale(2, RoundingMode.HALF_UP);
        this.blokeMi = blokeMi;
        this.hataliGirisSayisi = hataliGirisSayisi;
    }

    // PIN degeri dosyada acik metin yerine SHA-256 ozeti olarak tutulur
    public static String pinHashle(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] ozet = md.digest(pin.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : ozet) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algoritmasi bulunamadi.", e);
        }
    }

    public String getHesapNo() {
        return hesapNo;
    }

    public String getSahipAdi() {
        return sahipAdi;
    }

    public BigDecimal getBakiye() {
        return bakiye;
    }

    public BigDecimal getGunlukCekilen() {
        return gunlukCekilen;
    }

    public BigDecimal getKalanGunlukLimit() {
        return GUNLUK_CEKIM_LIMITI.subtract(gunlukCekilen).max(BigDecimal.ZERO);
    }

    public boolean isBlokeMi() {
        return blokeMi;
    }

    public int getHataliGirisSayisi() {
        return hataliGirisSayisi;
    }

    public boolean pinDogrula(String girilenPin) {
        if (blokeMi) {
            return false;
        }
        if (pinHash.equals(pinHashle(girilenPin))) {
            hataliGirisSayisi = 0;
            return true;
        }
        hataliGirisSayisi++;
        if (hataliGirisSayisi >= MAX_HATALI_GIRIS) {
            blokeMi = true;
        }
        return false;
    }

    public void pinGuncelle(String yeniPin) {
        this.pinHash = pinHashle(yeniPin);
    }

    public void bakiyeArtir(BigDecimal tutar) {
        this.bakiye = this.bakiye.add(tutar).setScale(2, RoundingMode.HALF_UP);
    }

    public void bakiyeAzalt(BigDecimal tutar) {
        this.bakiye = this.bakiye.subtract(tutar).setScale(2, RoundingMode.HALF_UP);
    }

    public void gunlukCekimEkle(BigDecimal tutar) {
        this.gunlukCekilen = this.gunlukCekilen.add(tutar).setScale(2, RoundingMode.HALF_UP);
    }

    public String toCsvSatiri() {
        return hesapNo + "," + sahipAdi + "," + pinHash + "," + bakiye.toPlainString()
                + "," + gunlukCekilen.toPlainString() + "," + blokeMi + "," + hataliGirisSayisi;
    }

    public static Hesap csvdenOku(String satir) {
        String[] p = satir.split(",");
        if (p.length < 7) {
            return null;
        }
        return new Hesap(
                p[0].trim(),
                p[1].trim(),
                p[2].trim(),
                new BigDecimal(p[3].trim()),
                new BigDecimal(p[4].trim()),
                Boolean.parseBoolean(p[5].trim()),
                Integer.parseInt(p[6].trim())
        );
    }
}
