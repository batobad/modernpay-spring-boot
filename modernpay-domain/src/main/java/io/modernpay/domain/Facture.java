package io.modernpay.domain;

import io.modernpay.vo.Montant;
import io.modernpay.vo.ReferenceFacture;

import java.util.Objects;

public record Facture(
        ReferenceFacture reference,
        Montant montant,
        EtatFacture etat
) {
    public Facture {
        Objects.requireNonNull(reference, "La référence est obligatoire");
        Objects.requireNonNull(montant, "Le montant est obligatoire");
        Objects.requireNonNull(etat, "L'état est obligatoire");
    }

    // Transition immuable : retourne une nouvelle instance avec l'état mis à jour
    public Facture avecNouvelEtat(EtatFacture nouvelEtat) {
        return new Facture(this.reference, this.montant, nouvelEtat);
    }
}