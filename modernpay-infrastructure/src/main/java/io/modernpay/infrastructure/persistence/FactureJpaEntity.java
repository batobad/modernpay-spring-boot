package io.modernpay.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "factures")
public class FactureJpaEntity {
    @Id
    @Column(nullable = false, unique = true)
    private String reference;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 3)
    private String devise;

    @Column(nullable = false)
    private String statut; // BROUILLON, EMISE, PAYEE, ECHOUEE

    @Column(nullable = false)
    private Instant dateEvenement;

    @Column(precision = 19, scale = 2)
    private BigDecimal fraisAppliques;

    private String detailsCanal;
    private String raisonEchec;

    protected FactureJpaEntity() {}

    public FactureJpaEntity(
            String reference,
            BigDecimal montant,
            String devise,
            String statut,
            Instant dateEvenement,
            BigDecimal fraisAppliques,
            String detailsCanal,
            String raisonEchec
    ) {
        this.reference = reference;
        this.montant = montant;
        this.devise = devise;
        this.statut = statut;
        this.dateEvenement = dateEvenement;
        this.fraisAppliques = fraisAppliques;
        this.detailsCanal = detailsCanal;
        this.raisonEchec = raisonEchec;
    }

    public String getReference() { return reference; }
    public BigDecimal getMontant() { return montant; }
    public String getDevise() { return devise; }
    public String getStatut() { return statut; }
    public Instant getDateEvenement() { return dateEvenement; }
    public BigDecimal getFraisAppliques() { return fraisAppliques; }
    public String getDetailsCanal() { return detailsCanal; }
    public String getRaisonEchec() { return raisonEchec; }
}
