package com.alangodoy.studioApp.controller.escolaController;

import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoInstrumentoMatriculaRequestDTO;
import com.alangodoy.studioApp.business.escola.services.AlunoService;
import com.alangodoy.studioApp.business.escola.services.MatriculaService;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.AlunoInstrumento;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/escola-musica/")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final AlunoService alunoService;

    @PatchMapping("/alunos/{alunoId}/matriculas/{matriculaId}")
    public ResponseEntity<?> atualizarMatricula(
            @PathVariable Long alunoId,
            @PathVariable Long matriculaId,
            @RequestBody AlunoInstrumentoMatriculaRequestDTO dto
    ) {
        //matriculaService.atualizarOuCriarMatricula(alunoId, matriculaId, dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/alunos/matricula/{id}")
    public ResponseEntity<Void> deletarMatricula(@PathVariable Long id){
        matriculaService.deletarMatricula(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/alunos/matricula")
    public ResponseEntity<AlunoInstrumento> matricula(  @RequestBody AlunoInstrumentoMatriculaRequestDTO dto){
        alunoService.matricularAluno(dto);
        return ResponseEntity.noContent().build();
    }



}
