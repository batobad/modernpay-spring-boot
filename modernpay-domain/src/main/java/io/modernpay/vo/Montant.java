package io.modernpay.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Montant(BigDecimal valeur, Devise devise) {

    // Constructeur compact : verrouille les invariants dès l'instanciation
    public Montant {
        Objects.requireNonNull(valeur, "La valeur du montant est obligatoire");
        Objects.requireNonNull(devise, "La devise est obligatoire");
        if (valeur.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Un montant ne peut pas être négatif : " + valeur);
        }
        // Normalisation automatique selon la devise (ex: 10000.4 XOF -> 10000 XOF)
        valeur = valeur.setScale(devise.decimales(), RoundingMode.HALF_UP);
    }

    public static Montant of(String valeur, Devise devise) {
        return new Montant(new BigDecimal(valeur), devise);
    }

    public static Montant zero(Devise devise) {
        return new Montant(BigDecimal.ZERO, devise);
    }

    public Montant ajouter(Montant autre) {
        verifierMemeDevise(autre);
        return new Montant(this.valeur.add(autre.valeur), this.devise);
    }

    public Montant appliquerTaux(BigDecimal taux) {
        Objects.requireNonNull(taux, "Le taux est obligatoire");
        if (taux.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le taux ne peut pas être négatif");
        }
        return new Montant(this.valeur.multiply(taux), this.devise);
    }

    public boolean estSuperieurOuEgalA(Montant autre) {
        verifierMemeDevise(autre);
        return this.valeur.compareTo(autre.valeur) >= 0;
    }

    private void verifierMemeDevise(Montant autre) {
        Objects.requireNonNull(autre, "Le montant à comparer est obligatoire");
        if (this.devise != autre.devise) {
            throw new IllegalArgumentException(
                    "Incompatibilité de devises : %s vs %s".formatted(this.devise, autre.devise)
            );
        }
    }
}

