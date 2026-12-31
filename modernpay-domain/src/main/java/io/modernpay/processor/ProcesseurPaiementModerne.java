package io.modernpay.processor;

import io.modernpay.domain.EtatFacture;
import io.modernpay.domain.MoyenPaiement;
import io.modernpay.domain.OperateurMobile;
import io.modernpay.vo.Montant;
import io.modernpay.vo.ReferenceFacture;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.Objects;

public class ProcesseurPaiementModerne {
    public Resultat<TransactionValidee, ErreurPaiement> executerPaiement(
            ReferenceFacture reference,
            Montant montantFacture,
            EtatFacture etatActuel,
            MoyenPaiement moyen,
            Montant soldeDisponible,
            YearMonth moisCourant
    ) {
        Objects.requireNonNull(reference);
        Objects.requireNonNull(montantFacture);
        Objects.requireNonNull(etatActuel);
        Objects.requireNonNull(moyen);
        Objects.requireNonNull(soldeDisponible);
        Objects.requireNonNull(moisCourant);

        // 1. Vérifier que la facture est bien à l'état Emise
        if (!(etatActuel instanceof EtatFacture.Emise)) {
            return Resultat.echec(new ErreurPaiement.FactureNonPayable(etatActuel.getClass().getSimpleName()));
        }

        // 2. Vérifier la compatibilité des devises
        if (montantFacture.devise() != soldeDisponible.devise()) {
            return Resultat.echec(new ErreurPaiement.DeviseIncompatible(
                    montantFacture.devise().name(),
                    soldeDisponible.devise().name()
            ));
        }

        // 3. Calculer les frais ou retourner une erreur métier CarteExpiree sans exception
        Resultat<Montant, ErreurPaiement> resultatFrais = switch (moyen) {
            case MoyenPaiement.MobileMoney(var op, _) when op == OperateurMobile.WAVE ->
                    Resultat.succes(montantFacture.appliquerTaux(new BigDecimal("0.01")));
            case MoyenPaiement.MobileMoney(_, _) ->
                    Resultat.succes(montantFacture.appliquerTaux(new BigDecimal("0.015")));
            case MoyenPaiement.CarteBancaire(_, var exp) when exp.isBefore(moisCourant) ->
                    Resultat.echec(new ErreurPaiement.CarteExpiree(exp));
            case MoyenPaiement.CarteBancaire(_, _) ->
                    Resultat.succes(montantFacture.appliquerTaux(new BigDecimal("0.025")));
            case MoyenPaiement.Virement(_, _) ->
                    Resultat.succes(Montant.zero(montantFacture.devise()));
        };

        // 4. Vérifier le solde et finaliser la transaction
        return switch (resultatFrais) {
            case Resultat.Echec(var err) -> Resultat.echec(err);
            case Resultat.Succes(var frais) -> {
                Montant total = montantFacture.ajouter(frais);
                if (!soldeDisponible.estSuperieurOuEgalA(total)) {
                    yield Resultat.echec(new ErreurPaiement.SoldeInsuffisant(total, soldeDisponible));
                }
                var nouvelEtat = new EtatFacture.Payee(Instant.now(), frais, moyen);
                yield Resultat.succes(new TransactionValidee(reference, montantFacture, frais, total, nouvelEtat));
            }
        };
    }
}
