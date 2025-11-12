package com.alangodoy.studioApp.controller.escolaController;

import com.alangodoy.studioApp.business.escola.dto.out.AgendaConfigDTO;
import com.alangodoy.studioApp.business.escola.services.ConfigAgendaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/escola-musica/config-agenda")
public class ConfigAgendaController {


    private final ConfigAgendaService configAgendaService;

    @GetMapping()
    public ResponseEntity<AgendaConfigDTO> getConfig() {
        AgendaConfigDTO config = configAgendaService.buscarConfiguracao();
        return ResponseEntity.ok(config);
    }

    @PutMapping()
    public ResponseEntity<AgendaConfigDTO> updateOrCreateConfig(@RequestBody AgendaConfigDTO configDTO) {
        AgendaConfigDTO updatedConfig = configAgendaService.criarOuAtualizarConfiguracao(configDTO);
        return ResponseEntity.ok(updatedConfig);
    }
}