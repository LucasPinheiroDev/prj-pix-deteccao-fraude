package com.uama3.pix_deteccao_fraude.service;
import com.uama3.pix_deteccao_fraude.dto.AnaliseResultadoDTO;
import com.uama3.pix_deteccao_fraude.dto.TransferenciaRequestDTO;
import com.uama3.pix_deteccao_fraude.model.Transferencia;
import com.uama3.pix_deteccao_fraude.repository.TransferenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FraudeAnaliseService {

    @Autowired
    private TransferenciaRepository transferenciaRepository;

    private static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("2500.00");
    private static final int RISK_THRESHOLD = 50; 

    public AnaliseResultadoDTO analise(TransferenciaRequestDTO request) {
        int pontuacao = 0;
        StringBuilder motivo = new StringBuilder();

        // Regra 1: Alto Valor
        if (request.getValor().compareTo(HIGH_VALUE_THRESHOLD) > 0) {
            pontuacao += 30;
            motivo.append("Alto Valor (30); ");
        }

        // Regra 2: Primeira Transação
        List<Transferencia> previous = transferenciaRepository.findTop1ByIdRemetenteOrderByDataHoraAsc(request.getIdRemetente());
        if (previous.isEmpty()) {
            pontuacao += 25;
            motivo.append("Primeira Transação (25); ");
        }

        // Regra 3: Frequência Incomum (Mais de 3 transações em 5 min)
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(5);
        List<Transferencia> recentTransactions = transferenciaRepository.findByIdRemetenteAndDataHoraAfter(request.getIdRemetente(), cutoff);
        
        if (recentTransactions.size() >= 3) {
            pontuacao += 20 * (recentTransactions.size() - 2); 
            motivo.append("Alta Frequência (").append(20 * (recentTransactions.size() - 2)).append("); ");
        }

        // Decisão
        String status = (pontuacao >= RISK_THRESHOLD) ? "BLOCKED" : "APPROVED";
        String decisao = motivo.length() == 0 ? "Risco Baixo." : motivo.toString().trim();

        // Salva histórico (CRUD)
        Transferencia transferencia = new Transferencia();
        transferencia.setIdRemetente(request.getIdRemetente());
        transferencia.setIdDestinatario(request.getIdDestinatario());
        transferencia.setValor(request.getValor());
        transferencia.setTipo(request.getTipo());
        transferencia.setPontuacao(pontuacao);
        transferencia.setStatus(status);
        transferencia.setMotivo(decisao);
        transferenciaRepository.save(transferencia);
        
        return AnaliseResultadoDTO.builder()
                .tranferenciaId(transferencia.getId())
                .pontuacao(pontuacao)
                .status(status)
                .motivo(decisao)
                .build();
    }
}