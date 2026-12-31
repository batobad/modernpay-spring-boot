package io.modernpay.domain;

import io.modernpay.vo.Montant;

import java.time.Instant;
import java.util.Objects;

public sealed interface EtatFacture
        permits EtatFacture.Brouillon, EtatFacture.Emise, EtatFacture.Payee, EtatFacture.Echouee {
    record Brouillon(Instant creeLe) implements EtatFacture {
        public Brouillon {
            Objects.requireNonNull(creeLe, "La date de création est obligatoire");
        }
    }

    record Emise(Instant emiseLe) implements EtatFacture {
        public Emise {
            Objects.requireNonNull(emiseLe, "La date d'émission est obligatoire");
        }
    }

    record Payee(Instant payeeLe, Montant fraisAppliques, MoyenPaiement moyenUtilise) implements EtatFacture {
        public Payee {
            Objects.requireNonNull(payeeLe, "La date de paiement est obligatoire");
            Objects.requireNonNull(fraisAppliques, "Les frais appliqués sont obligatoire");
            Objects.requireNonNull(moyenUtilise, "Le moyen de paiement utilisé est obligatoire");
        }
    }

    record Echouee(Instant echoueeLe, String raison) implements EtatFacture {
        public Echouee {
            Objects.requireNonNull(echoueeLe, "La date d'échec est obligatoire");
            if (raison == null || raison.isBlank()) {
                throw new IllegalArgumentException("La raison d'échec est obligatoire");
            }
        }
    }

}
