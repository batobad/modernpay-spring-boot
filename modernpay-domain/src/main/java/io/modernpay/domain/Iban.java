package io.modernpay.domain;

import java.util.Objects;

public record Iban(String valeur) {
    public Iban {
        Objects.requireNonNull(valeur, "L'IBAN est obligatoire");
        valeur = valeur.replaceAll("\\s+", "").toUpperCase();
        if (valeur.length() < 14 || valeur.length() > 34) {
            throw new IllegalArgumentException("Longueur d'IBAN invalide : " + valeur);
        }
    }
}
