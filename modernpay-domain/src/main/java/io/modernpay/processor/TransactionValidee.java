package io.modernpay.processor;

import io.modernpay.domain.EtatFacture;
import io.modernpay.vo.Montant;
import io.modernpay.vo.ReferenceFacture;

public record TransactionValidee(
        ReferenceFacture reference,
        Montant montantInitial,
        Montant frais,
        Montant totalDebite,
        EtatFacture.Payee nouvelEtat
) { }
