package io.modernpay.processor;

import java.util.Objects;
import java.util.function.Function;

public sealed interface Resultat<S, E> permits Resultat.Succes, Resultat.Echec {
    record Succes<S, E>(S valeur) implements Resultat<S, E> {
        public Succes { Objects.requireNonNull(valeur); }
    }

    record Echec<S, E>(E erreur) implements Resultat<S, E> {
        public Echec { Objects.requireNonNull(erreur); }
    }

    static <S, E> Resultat<S, E> succes(S valeur) {
        return new Succes<>(valeur);
    }

    static <S, E> Resultat<S, E> echec(E erreur) {
        return new Echec<>(erreur);
    }

    default <T> Resultat<T, E> map(Function<? super S, ? extends T> mapper) {
        return switch (this) {
            case Succes<S, E>(var valeur) -> succes(mapper.apply(valeur));
            case Echec<S, E>(var erreur) -> echec(erreur);
        };
    }
}
