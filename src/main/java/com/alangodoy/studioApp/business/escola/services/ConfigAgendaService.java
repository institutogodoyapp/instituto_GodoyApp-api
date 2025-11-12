package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.dto.out.AgendaConfigDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.ConfigResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.AgendaConfig;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.ConfigMensalidade;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.ConfigAgendaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConfigAgendaService {


    private final ConfigAgendaRepository configAgendaRepository;


    @Transactional
    public AgendaConfigDTO criarOuAtualizarConfiguracao(AgendaConfigDTO configDTO) {

        AgendaConfig config = configAgendaRepository.findConfiguracao();
        if (config == null) {
            config = new AgendaConfig();
        }
        config.setId(config.getId());
        config.setHorarioInicio(configDTO.getHoraInicio());
        config.setHorarioFim(configDTO.getHoraFim());
        config.setDuracaoAulaMinutos(configDTO.getDuracaoAulaMinutos());

        return mapToDTO(configAgendaRepository.save(config));
    }

    public AgendaConfigDTO buscarConfiguracao() {
        return mapToDTO(configAgendaRepository.findConfiguracao());
    }


    private AgendaConfigDTO mapToDTO(AgendaConfig config) {
        AgendaConfigDTO dto = new AgendaConfigDTO();
        dto.setId(config.getId());
        dto.setHoraInicio(config.getHorarioInicio());
        dto.setHoraFim(config.getHorarioFim());
        dto.setDuracaoAulaMinutos(config.getDuracaoAulaMinutos());
        return dto;

    }
}
