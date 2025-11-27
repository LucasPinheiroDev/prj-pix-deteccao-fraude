package com.uama3.pix_deteccao_fraude.controller;

import com.uama3.pix_deteccao_fraude.dto.AnaliseResultadoDTO;
import com.uama3.pix_deteccao_fraude.dto.TransferenciaRequestDTO;
import com.uama3.pix_deteccao_fraude.model.Transferencia;
import com.uama3.pix_deteccao_fraude.repository.TransferenciaRepository;
import com.uama3.pix_deteccao_fraude.service.FraudeAnaliseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/pix")
public class PixController {

    @Autowired
    private FraudeAnaliseService analiseService;

    @Autowired
    private TransferenciaRepository transferenciaRepository; 

    // ENDPOINT PRINCIPAL: ANÁLISE DE RISCO
    @PostMapping("/analisar")
    public ResponseEntity<AnaliseResultadoDTO> analisarTransferencia(@RequestBody TransferenciaRequestDTO request) {
        if (!"PIX".equalsIgnoreCase(request.getTipo())) {
            return ResponseEntity.badRequest().build(); 
        }
        AnaliseResultadoDTO result = analiseService.analise(request);
        return ResponseEntity.ok(result);
    }

    
    @GetMapping("/history")
    public List<Transferencia> getAllHistory() {
        return transferenciaRepository.findAll();
    }

    
    @DeleteMapping("/history/{id}")
    public ResponseEntity<Void> deleteHistory(@PathVariable Long id) {
        if (!transferenciaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        transferenciaRepository.deleteById(id);
        return ResponseEntity.noContent().build(); 
    }
}