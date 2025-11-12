package com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "configuracoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigMensalidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "valor_mensalidade", nullable = false)
    private BigDecimal valorMensalidade;

    @Column(name = "dia_vencimento", nullable = false)
    private Integer diaVencimento; // Ex: 10 (para dia 10 de cada mês)

    @Column
    private LocalDate ultimaAtualizacao;

}
