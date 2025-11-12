package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.AgendaConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;

public interface ConfigAgendaRepository extends JpaRepository<AgendaConfig, Long> {
    default AgendaConfig findConfiguracao() {
        return findAll().stream().findFirst()
                .orElseGet(() -> {
                    AgendaConfig configPadrao = new AgendaConfig();
                    configPadrao.setHorarioInicio(LocalTime.of(9,0));
                    configPadrao.setHorarioFim(LocalTime.of(23,0));
                    configPadrao.setDuracaoAulaMinutos(60);
                    return configPadrao;
                });

    }
}
