package model;

public enum IslemTuru {
    PARA_YATIRMA("Para Yatirma"),
    PARA_CEKME("Para Cekme"),
    HAVALE_GIDEN("Havale (Giden)"),
    HAVALE_GELEN("Havale (Gelen)");

    private final String etiket;

    IslemTuru(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }
}
