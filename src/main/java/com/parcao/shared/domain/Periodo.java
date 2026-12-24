package com.parcao.shared.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Intervalo de dias, com as duas pontas incluídas. */
public record Periodo(LocalDate de, LocalDate ate) {

    public Periodo {
        if (de == null || ate == null) {
            throw new DadoInvalidoException("Informe as duas datas do período");
        }
        if (ate.isBefore(de)) {
            throw new DadoInvalidoException("A data final é anterior à inicial");
        }
    }

    public LocalDateTime inicio() {
        return de.atStartOfDay();
    }

    public LocalDateTime fimExclusivo() {
        return ate.plusDays(1).atStartOfDay();
    }
}
