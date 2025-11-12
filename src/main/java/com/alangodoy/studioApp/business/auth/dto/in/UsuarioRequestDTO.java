package com.alangodoy.studioApp.business.auth.dto.in;



import com.alangodoy.studioApp.infrastructure.enums.auth.Role;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioRequestDTO {
    private Long id;
    private String nome;
    private String email;
    private String senha;
    private EnderecoRequestDTO endereco;
    private String telefone;
    private Role role;
}
