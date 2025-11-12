package com.alangodoy.studioApp.business.prestacoesServicos.converters;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.ClienteResquestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ClienteResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.services.PedidoService;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.Cliente;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClienteConverter {

    private final PedidoService pedidoService;
  private final ClienteRepository clienteRepository;


    public ClienteResponseDTO toDTO(Cliente cliente) {
        ClienteResponseDTO dto = new ClienteResponseDTO();
        dto.setId(cliente.getId());
        dto.setNome(cliente.getNome());
        dto.setEmail(cliente.getEmail());
        dto.setTelefone(cliente.getTelefone());
        dto.setAtivo(cliente.getAtivo());
        dto.setTotalGasto(dto.getTotalGasto() != null ? dto.getTotalGasto() : 0.0);
        dto.setDataCadastro(cliente.getDataCadastro());
        dto.setPedidosRealizados(pedidoService.getPedidosRealizados(cliente.getId()));
        dto.setObservacao(cliente.getObservacao());
        return dto;
    }

    public Cliente toEntity(ClienteResquestDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setNome(dto.getNome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());
        cliente.setAtivo(dto.getAtivo());
        cliente.setObservacao(dto.getObservacao());
        cliente.setDataCadastro(LocalDate.now());
        return cliente;
    }



}
