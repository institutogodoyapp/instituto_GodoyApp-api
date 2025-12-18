package com.alangodoy.studioApp.controller.escolaController;

import com.alangodoy.studioApp.business.escola.dto.in.aluno.ProfessorRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.ProfessorResponseDTO;
import com.alangodoy.studioApp.business.escola.services.ProfessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/escola-musica/professores")
@RequiredArgsConstructor
public class ProfessorController {

    private final ProfessorService professorService;



    @PostMapping
    public ResponseEntity<ProfessorResponseDTO> cadastrarProfessor(
            @Valid @RequestBody ProfessorRequestDTO professorDTO) {

        ProfessorResponseDTO professorSalvo = professorService.cadastrarProfessor(professorDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(professorSalvo);
    }

    @DeleteMapping("/{id}/deletar")
    public void deletarProfessor( @PathVariable Long id) {
        professorService.deletarProfessor(id);
    }

    @GetMapping
    public ResponseEntity<List<ProfessorResponseDTO>> listarTodosProfessores() {
        return ResponseEntity.ok(professorService.listarTodos());
    }

 @GetMapping("/{id}/professor")
 public ResponseEntity<ProfessorResponseDTO> buscarProfessorPorId(@PathVariable Long id) {
        return ResponseEntity.ok(professorService.getById(id));
 }
    @GetMapping("/{id}/alunoId")
    public ResponseEntity<ProfessorResponseDTO> buscarProfessorPorAlunoId(@PathVariable Long id) {
        return ResponseEntity.ok(professorService.getByAlunoId(id));
    }


    @PatchMapping("/{id}/parcial")
    public ResponseEntity<ProfessorResponseDTO> atualizarProfessorParcialmente(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(professorService.atualizarParcialmente(id, updates));
    }




    @PutMapping("/{id}/update")
    public ResponseEntity<Void> atualizarProfessorPorId(@PathVariable Long id,
                                                      @RequestBody ProfessorRequestDTO dto){
        professorService.atualizarProfessorPorId(id, dto);
        return ResponseEntity.ok().build();
    }
}



