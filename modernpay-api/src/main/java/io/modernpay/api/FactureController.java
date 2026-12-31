package io.modernpay.api;

import io.modernpay.domain.EtatFacture;
import io.modernpay.domain.Facture;
import io.modernpay.processor.ErreurPaiement;
import io.modernpay.processor.Resultat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/factures")
public class FactureController {
    private final FactureApplicationService service;

    public FactureController(FactureApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<FactureDtos.FactureResponse> creer(@RequestBody FactureDtos.CreerFactureRequest request) {
        Facture facture = service.creerEtEmettreFacture(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(versResponse(facture));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<FactureDtos.FactureResponse> consulter(@PathVariable("reference") String reference) {
        return service.consulter(reference)
                .map(f -> ResponseEntity.ok(versResponse(f)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{reference}/paiements")
    public ResponseEntity<?> payer(@PathVariable String reference, @RequestBody FactureDtos.PayerFactureRequest request) {
        return service.payer(reference, request)
                .map(resultat -> switch (resultat) {
                    case Resultat.Succes(var tx) -> ResponseEntity.ok(new FactureDtos.FactureResponse(
                            tx.reference().valeur(),
                            tx.montantInitial().valeur(),
                            tx.montantInitial().devise().name(),
                            "PAYEE",
                            tx.frais().valeur(),
                            tx.totalDebite().valeur()
                    ));
                    case Resultat.Echec(ErreurPaiement.SoldeInsuffisant(var requis, var dispo)) ->
                            ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(Map.of(
                                    "erreur", "SOLDE_INSUFFISANT",
                                    "requis", requis.valeur(),
                                    "disponible", dispo.valeur()
                            ));
                    case Resultat.Echec(ErreurPaiement.CarteExpiree(var exp)) ->
                            ResponseEntity.unprocessableContent().body(Map.of(
                                    "erreur", "CARTE_EXPIREE",
                                    "expiration", exp.toString()
                            ));
                    case Resultat.Echec(ErreurPaiement.FactureNonPayable(var statut)) ->
                            ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                                    "erreur", "FACTURE_NON_PAYABLE",
                                    "statutActuel", statut
                            ));
                    case Resultat.Echec(ErreurPaiement.DeviseIncompatible(var attendu, var recu)) ->
                            ResponseEntity.badRequest().body(Map.of(
                                    "erreur", "DEVISE_INCOMPATIBLE",
                                    "attendu", attendu,
                                    "recu", recu
                            ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private FactureDtos.FactureResponse versResponse(Facture f) {
        BigDecimal frais = switch (f.etat()) {
            case EtatFacture.Payee(_, var fAppliques, _) -> fAppliques.valeur();
            default -> BigDecimal.ZERO;
        };
        return new FactureDtos.FactureResponse(
                f.reference().valeur(),
                f.montant().valeur(),
                f.montant().devise().name(),
                f.etat().getClass().getSimpleName().toUpperCase(),
                frais,
                f.montant().valeur().add(frais)
        );
    }
}
