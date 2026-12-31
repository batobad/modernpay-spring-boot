package io.modernpay.domain;

import io.modernpay.vo.NumeroTelephone;

import java.time.YearMonth;
import java.util.Objects;

public sealed interface MoyenPaiement
        permits MoyenPaiement.MobileMoney, MoyenPaiement.CarteBancaire, MoyenPaiement.Virement {

    record MobileMoney(OperateurMobile operateur, NumeroTelephone numero) implements MoyenPaiement {
        public MobileMoney {
            Objects.requireNonNull(operateur, "L'opérateur est obligatoire");
            Objects.requireNonNull(numero, "Le numéro de téléphone est obligatoire");
        }
    }

    record CarteBancaire(String token, YearMonth expiration) implements MoyenPaiement {
        public CarteBancaire {
            if (token == null || token.isBlank()) {
                throw new IllegalArgumentException("Le token de carte est obligatoire");
            }
            Objects.requireNonNull(expiration, "La date d'expiration est obligatoire");
        }

        public boolean estExpireeA(YearMonth dateReference) {
            return expiration.isBefore(dateReference);
        }
    }

    record Virement(Iban iban, String motif) implements MoyenPaiement {
        public Virement {
            Objects.requireNonNull(iban, "L'IBAN est obligatoire");
            motif = (motif == null || motif.isBlank()) ? "SANS_MOTIF" : motif.trim();
        }
    }
}
