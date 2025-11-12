package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity;

import com.alangodoy.studioApp.infrastructure.enums.prestacaoServicos.StatusPedido;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "pedido")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String numeroPedido;

    @Column(nullable = false)
    private BigDecimal valorTotal;

    @Column(nullable = false)
    private LocalDateTime dataPedido;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status;

    @Builder.Default
    private Boolean ativo = true;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Cliente cliente;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ItemPedido> itens = new ArrayList<>();

    private LocalDate dataEntrega;
    private LocalDate previsaoEntrega;

    private String observacao;

    // Validação para garantir que a data de entrega seja futura
    @PrePersist
    @PreUpdate
    private void validateDataEntrega() {
        if (dataEntrega != null && dataEntrega.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Data de entrega deve ser hoje ou no futuro");
        }
    }
    // Getters e Setters
}
