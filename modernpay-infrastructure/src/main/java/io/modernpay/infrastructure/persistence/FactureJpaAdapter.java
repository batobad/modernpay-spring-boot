package io.modernpay.infrastructure.persistence;

import io.modernpay.domain.*;
import io.modernpay.vo.Devise;
import io.modernpay.vo.Montant;
import io.modernpay.vo.NumeroTelephone;
import io.modernpay.vo.ReferenceFacture;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.Optional;


@Repository
public class FactureJpaAdapter implements FactureRepositoryPort {
    private final SpringDataFactureRepository jpaRepository;

    public FactureJpaAdapter(SpringDataFactureRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Facture> trouverParReference(ReferenceFacture reference) {
        return jpaRepository.findById(reference.valeur())
                .map(this::versDomaine);
    }

    @Override
    public Facture sauvegarder(Facture facture) {
        FactureJpaEntity entity = versJpa(facture);
        FactureJpaEntity saved = jpaRepository.save(entity);
        return versDomaine(saved);
    }

    private FactureJpaEntity versJpa(Facture facture) {
        String ref = facture.reference().valeur();
        var montant = facture.montant().valeur();
        String devise = facture.montant().devise().name();

        // Déconstruction exhaustive de l'état métier vers les colonnes SQL
        return switch (facture.etat()) {
            case EtatFacture.Brouillon(var creeLe) ->
                    new FactureJpaEntity(ref, montant, devise, "BROUILLON", creeLe, null, null, null);
            case EtatFacture.Emise(var emiseLe) ->
                    new FactureJpaEntity(ref, montant, devise, "EMISE", emiseLe, null, null, null);
            case EtatFacture.Payee(var payeeLe, var frais, var moyen) ->
                    new FactureJpaEntity(ref, montant, devise, "PAYEE", payeeLe, frais.valeur(), serialiserMoyen(moyen), null);
            case EtatFacture.Echouee(var echoueeLe, var raison) ->
                    new FactureJpaEntity(ref, montant, devise, "ECHOUEE", echoueeLe, null, null, raison);
        };
    }

    private Facture versDomaine(FactureJpaEntity e) {
        ReferenceFacture ref = new ReferenceFacture(e.getReference());
        Devise devise = Devise.valueOf(e.getDevise());
        Montant montant = new Montant(e.getMontant(), devise);

        EtatFacture etat = switch (e.getStatut()) {
            case "BROUILLON" -> new EtatFacture.Brouillon(e.getDateEvenement());
            case "EMISE" -> new EtatFacture.Emise(e.getDateEvenement());
            case "PAYEE" -> new EtatFacture.Payee(
                    e.getDateEvenement(),
                    new Montant(e.getFraisAppliques(), devise),
                    deserialiserMoyen(e.getDetailsCanal())
            );
            case "ECHOUEE" -> new EtatFacture.Echouee(e.getDateEvenement(), e.getRaisonEchec());
            default -> throw new IllegalStateException("Statut inconnu en base : " + e.getStatut());
        };

        return new Facture(ref, montant, etat);
    }

    private String serialiserMoyen(MoyenPaiement moyen) {
        return switch (moyen) {
            case MoyenPaiement.MobileMoney(var op, var num) -> "MM:" + op.name() + ":" + num.valeur();
            case MoyenPaiement.CarteBancaire(var token, var exp) -> "CB:" + token + ":" + exp;
            case MoyenPaiement.Virement(var iban, var motif) -> "VIR:" + iban.valeur() + ":" + motif;
        };
    }

    private MoyenPaiement deserialiserMoyen(String raw) {
        String[] parts = raw.split(":", 3);
        return switch (parts[0]) {
            case "MM" -> new MoyenPaiement.MobileMoney(OperateurMobile.valueOf(parts[1]), new NumeroTelephone(parts[2]));
            case "CB" -> new MoyenPaiement.CarteBancaire(parts[1], YearMonth.parse(parts[2]));
            case "VIR" -> new MoyenPaiement.Virement(new Iban(parts[1]), parts[2]);
            default -> throw new IllegalStateException("Canal inconnu : " + raw);
        };
    }

}
