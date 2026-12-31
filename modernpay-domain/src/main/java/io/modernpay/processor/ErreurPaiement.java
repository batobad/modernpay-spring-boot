package io.modernpay.processor;

import io.modernpay.vo.Montant;

import java.time.YearMonth;

public sealed interface ErreurPaiement
    permits ErreurPaiement.FactureNonPayable,
    ErreurPaiement.CarteExpiree,
    ErreurPaiement.SoldeInsuffisant,
            ErreurPaiement.DeviseIncompatible {

        record FactureNonPayable(String statutActuel) implements ErreurPaiement {}
        record CarteExpiree(YearMonth expiration) implements ErreurPaiement {}
        record SoldeInsuffisant(Montant requis, Montant disponible) implements ErreurPaiement {}
        record DeviseIncompatible(String attendu, String recu) implements ErreurPaiement {}
}
