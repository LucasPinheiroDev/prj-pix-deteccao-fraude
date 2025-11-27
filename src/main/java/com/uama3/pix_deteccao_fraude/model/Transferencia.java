package com.uama3.pix_deteccao_fraude.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data 
public class Transferencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String idRemetente;
    private String idDestinatario;
    private BigDecimal valor;
    private String tipo;
    private LocalDateTime dataHora = LocalDateTime.now(); // dataHora é o nome da propriedade para o JPA
    private int pontuacao;
    private String status;
    private String motivo;
}
