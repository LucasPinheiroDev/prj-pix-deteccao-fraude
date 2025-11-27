package com.uama3.pix_deteccao_fraude.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class TransferenciaRequestDTO {
    private String idRemetente;
    private String idDestinatario;
    private BigDecimal valor;
    private String tipo; 
}
