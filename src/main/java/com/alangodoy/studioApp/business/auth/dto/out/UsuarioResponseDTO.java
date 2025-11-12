package com.alangodoy.studioApp.business.auth.dto.out;


import com.alangodoy.studioApp.infrastructure.enums.auth.Role;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private String senha;
    private EnderecoResponseDTO endereco;
    private String telefone;
    private Role role;
}
