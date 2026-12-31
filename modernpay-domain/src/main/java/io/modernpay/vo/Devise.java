package io.modernpay.vo;

public enum Devise {
    XOF(0), // Pas de centimes en pratique pour le Franc CFA
    EUR(2),
    USD(2);

    private final int decimales;

    Devise(int decimales) {
        this.decimales = decimales;
    }

    public int decimales() {
        return decimales;
    }
}
