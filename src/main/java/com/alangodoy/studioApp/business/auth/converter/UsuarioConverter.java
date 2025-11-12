package com.alangodoy.studioApp.business.auth.converter;




import com.alangodoy.studioApp.business.auth.dto.in.EnderecoRequestDTO;
import com.alangodoy.studioApp.business.auth.dto.in.UsuarioRequestDTO;
import com.alangodoy.studioApp.business.auth.dto.out.EnderecoResponseDTO;
import com.alangodoy.studioApp.business.auth.dto.out.UsuarioResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraAuth.entity.Endereco;
import com.alangodoy.studioApp.infrastructure.infraAuth.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioConverter {

    //CONVERTE DE DTO PARA ENTITY
    public Usuario paraUsuario(UsuarioRequestDTO usuarioDTO){
        return Usuario.builder()
                .nome(usuarioDTO.getNome())
                .email(usuarioDTO.getEmail())
                .senha(usuarioDTO.getSenha())
                .role(usuarioDTO.getRole())
                .endereco(usuarioDTO.getEndereco() != null ?
                        paraEndereco(usuarioDTO.getEndereco()) : null)
                .telefone(usuarioDTO.getTelefone())
                .build();
    }



    public Endereco paraEndereco(EnderecoRequestDTO enderecoDTO){
        if (enderecoDTO == null) {
            return null; // ou lance uma exceção mais específica
        }
        return Endereco.builder()
                .rua(enderecoDTO.getRua())
                .numero(enderecoDTO.getNumero())
                .bairro(enderecoDTO.getBairro())
                .cidade(enderecoDTO.getCidade())
                .complemento(enderecoDTO.getComplemento())
                .cep(enderecoDTO.getCep())
                .estado(enderecoDTO.getEstado())
                .build();
    }


    //CONVERTE DE ENTITY PARA DTO
    public UsuarioResponseDTO paraUsuarioDTO(Usuario usuarioDTO){

        return UsuarioResponseDTO
                .builder()
                .id(usuarioDTO.getId())
                .nome(usuarioDTO.getNome())
                .email(usuarioDTO.getEmail())
                .senha(usuarioDTO.getSenha())
                .role(usuarioDTO.getRole())
                .endereco(paraEnderecoDTO(usuarioDTO.getEndereco()))
                .telefone(usuarioDTO.getTelefone())
                .build();
    }


    public EnderecoResponseDTO paraEnderecoDTO(Endereco endereco){
        if (endereco == null) {
            return null; // ou crie um DTO vazio
        }
        return EnderecoResponseDTO.builder()
                .rua(endereco.getRua())
                .bairro(endereco.getBairro())
                .numero(endereco.getNumero())
                .cidade(endereco.getCidade())
                .complemento(endereco.getComplemento())
                .cep(endereco.getCep())
                .estado(endereco.getEstado())
                .build();
    }





    public Usuario updatedUsuario(UsuarioRequestDTO usuarioDTO, Usuario entity) {
        return Usuario.builder()
                .nome(usuarioDTO.getNome() != null ? usuarioDTO.getNome() : entity.getNome())
                .id(entity.getId())
                .senha(usuarioDTO.getSenha() != null ? usuarioDTO.getSenha() : entity.getSenha())
                .email(usuarioDTO.getEmail() != null ? usuarioDTO.getEmail() : entity.getEmail())
                .role(usuarioDTO.getRole() != null ? usuarioDTO.getRole() : entity.getRole())
                .endereco(usuarioDTO.getEndereco() != null ? paraEndereco(usuarioDTO.getEndereco()) : entity.getEndereco())
                .telefone(usuarioDTO.getTelefone() != null ?  usuarioDTO.getTelefone() : entity.getTelefone())
                .build();
    }

    public Endereco updatedEndereco(EnderecoRequestDTO dto, Endereco entity){
        return Endereco.builder()
                .id(entity.getId())
                .rua(dto.getRua() != null ? dto.getRua() : entity.getRua())
                .numero(dto.getNumero() != null ? dto.getNumero() : entity.getNumero())
                .complemento(dto.getComplemento() != null ? dto.getComplemento() : entity.getComplemento())
                .cidade(dto.getCidade() != null ? dto.getCidade() : entity.getCidade())
                .estado(dto.getEstado() != null ? dto.getEstado() : entity.getEstado())
                .cep(dto.getCep() != null ? dto.getCep() : entity.getCep())
                .build();
    }


    public Endereco paraEnderecoEntity(EnderecoRequestDTO dto){
        return Endereco.builder()
                .rua(dto.getRua())
                .cidade(dto.getCidade())
                .cep(dto.getCep())
                .complemento(dto.getComplemento())
                .estado(dto.getEstado())
                .numero(dto.getNumero())
                .build();
    }




}
