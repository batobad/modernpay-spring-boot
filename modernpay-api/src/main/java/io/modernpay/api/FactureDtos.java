package io.modernpay.api;

import io.modernpay.domain.Iban;
import io.modernpay.domain.MoyenPaiement;
import io.modernpay.domain.OperateurMobile;
import io.modernpay.vo.NumeroTelephone;

import java.math.BigDecimal;
import java.time.YearMonth;

public final class FactureDtos {

    public record CreerFactureRequest(
            String reference,
            BigDecimal montant,
            String devise
    ) {
    }

    public record PayerFactureRequest(
            String canal,          // "MOBILE_MONEY", "CARTE", "VIREMENT"
            String operateur,      // ex: "WAVE", "ORANGE_MONEY"
            String numeroTelephone,
            String tokenCarte,
            String expirationCarte, // format "YYYY-MM"
            String iban,
            String motif,
            BigDecimal soldeDisponible
    ) {
        // Traduction du DTO externe vers le type scellé du domaine
        public MoyenPaiement versMoyenPaiement() {
            return switch (canal.toUpperCase()) {
                case "MOBILE_MONEY" -> new MoyenPaiement.MobileMoney(
                        OperateurMobile.valueOf(operateur.toUpperCase()),
                        new NumeroTelephone(numeroTelephone)
                );
                case "CARTE" -> new MoyenPaiement.CarteBancaire(
                        tokenCarte,
                        YearMonth.parse(expirationCarte)
                );
                case "VIREMENT" -> new MoyenPaiement.Virement(
                        new Iban(iban),
                        motif
                );
                default -> throw new IllegalArgumentException("Canal de paiement inconnu : " + canal);
            };
        }
    }

    public record FactureResponse(
            String reference,
            BigDecimal montant,
            String devise,
            String statut,
            BigDecimal frais,
            BigDecimal totalDebite
    ) { }
}