package com.alangodoy.studioApp.controller.escolaController;

import com.alangodoy.studioApp.business.escola.dto.in.instrumento.InstrumentoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.instrumento.InstrumentoResponseDTO;
import com.alangodoy.studioApp.business.escola.services.InstrumentoService;
import com.alangodoy.studioApp.infrastructure.enums.escola.InstrumentoTipo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;


@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/escola-musica/instrumentos")
public class InstrumentoController {

    private final InstrumentoService instrumentoService;



    @PostMapping
    public ResponseEntity<InstrumentoResponseDTO> cadastrarIsntrumentos(
            @RequestBody InstrumentoRequestDTO instrumentoDTO) {
        InstrumentoResponseDTO response = instrumentoService.criarOuReativarInstrumento(instrumentoDTO);
        return ResponseEntity
                .created(URI.create("/instrumentos/" + instrumentoDTO.getId()))
                .body(response);
    }
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<InstrumentoResponseDTO>> listarIsntrumentosPorCategoria(
            @PathVariable InstrumentoTipo categoria) {
        return ResponseEntity.ok(instrumentoService.listarPorTipo(categoria));
    }

    @GetMapping("/professorId/{id}")
    public ResponseEntity<List<InstrumentoResponseDTO>> listarIsntrumentosPorProfessorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(instrumentoService.byProfessorId(id));
    }


    @GetMapping
    public ResponseEntity<List<InstrumentoResponseDTO>> listarTodosInstrumentos() {
        return ResponseEntity.ok(instrumentoService.listarTodos());

    }

    @PatchMapping("/{id}/parcial")
    public ResponseEntity<InstrumentoResponseDTO> atualizarIsntrumentosParcialmente(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(instrumentoService.atualizarParcialmente(id, updates));

    }

    @DeleteMapping("/{id}/deletar")
    public void removerIsntrumento(@PathVariable Long id) {
        instrumentoService.deletarInstrumento(id);
    }



}
