package io.modernpay.domain;

import io.modernpay.vo.ReferenceFacture;

import java.util.Optional;

public interface FactureRepositoryPort {
    Optional<Facture> trouverParReference(ReferenceFacture reference);
    Facture sauvegarder(Facture facture);
}
