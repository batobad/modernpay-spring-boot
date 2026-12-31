package io.modernpay.vo;

import java.util.Objects;
import java.util.regex.Pattern;

public record ReferenceFacture(String valeur) {

    private static final Pattern FORMAT_VALIDE = Pattern.compile("^FAC-\\d{4}-\\d{3,}$");

    public ReferenceFacture {
        Objects.requireNonNull(valeur, "La référence est obligatoire");
        valeur = valeur.trim().toUpperCase();
        if (!FORMAT_VALIDE.matcher(valeur).matches()) {
            throw new IllegalArgumentException(
                    "Format de référence invalide (attendu FAC-AAAA-NNN) : " + valeur
            );
        }
    }
}
