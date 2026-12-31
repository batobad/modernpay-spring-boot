package io.modernpay.api;

import io.modernpay.domain.EtatFacture;
import io.modernpay.domain.Facture;
import io.modernpay.domain.FactureRepositoryPort;
import io.modernpay.processor.ErreurPaiement;
import io.modernpay.processor.ProcesseurPaiementModerne;
import io.modernpay.processor.Resultat;
import io.modernpay.processor.TransactionValidee;
import io.modernpay.vo.Devise;
import io.modernpay.vo.Montant;
import io.modernpay.vo.ReferenceFacture;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.YearMonth;
import java.util.Optional;

@Service
public class FactureApplicationService {
    private final FactureRepositoryPort repository;
    private final ProcesseurPaiementModerne processeur;

    public FactureApplicationService(FactureRepositoryPort repository, ProcesseurPaiementModerne processeur) {
        this.repository = repository;
        this.processeur = processeur;
    }

    @Transactional
    public Facture creerEtEmettreFacture(FactureDtos.CreerFactureRequest req) {
        var ref = new ReferenceFacture(req.reference());
        var montant = new Montant(req.montant(), Devise.valueOf(req.devise().toUpperCase()));
        var facture = new Facture(ref, montant, new EtatFacture.Emise(Instant.now()));
        return repository.sauvegarder(facture);
    }

    public Optional<Facture> consulter(String reference) {
        return repository.trouverParReference(new ReferenceFacture(reference));
    }

    @Transactional
    public Optional<Resultat<TransactionValidee, ErreurPaiement>> payer(String reference, FactureDtos.PayerFactureRequest req) {
        var ref = new ReferenceFacture(reference);
        return repository.trouverParReference(ref).map(facture -> {
            var moyen = req.versMoyenPaiement();
            var solde = new Montant(req.soldeDisponible(), facture.montant().devise());

            var resultat = processeur.executerPaiement(
                    facture.reference(),
                    facture.montant(),
                    facture.etat(),
                    moyen,
                    solde,
                    YearMonth.now()
            );

            // Mise à jour de l'état en base selon le résultat métier
            switch (resultat) {
                case Resultat.Succes(var tx) ->
                        repository.sauvegarder(facture.avecNouvelEtat(tx.nouvelEtat()));
                case Resultat.Echec(var err) ->
                        repository.sauvegarder(facture.avecNouvelEtat(
                                new EtatFacture.Echouee(Instant.now(), err.toString())
                        ));
            }
            return resultat;
        });
    }
}
