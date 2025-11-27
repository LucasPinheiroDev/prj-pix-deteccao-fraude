package com.uama3.pix_deteccao_fraude.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AnaliseResultadoDTO {
    private Long tranferenciaId; 
    private int pontuacao;
    private String status; // BLOQUEADO ou APROVADO
    private String motivo;
}