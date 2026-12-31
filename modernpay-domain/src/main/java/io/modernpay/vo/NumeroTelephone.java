package io.modernpay.vo;

import java.util.Objects;
import java.util.regex.Pattern;

public record NumeroTelephone(String valeur) {

    private static final Pattern E164 = Pattern.compile("^\\+[1-9]\\d{7,14}$");

    public NumeroTelephone {
        Objects.requireNonNull(valeur, "Le numéro de téléphone est obligatoire");
        valeur = valeur.replaceAll("\\s+", "");
        if (!E164.matcher(valeur).matches()) {
            throw new IllegalArgumentException("Numéro invalide (format E.164 attendu) : " + valeur);
        }
    }
}