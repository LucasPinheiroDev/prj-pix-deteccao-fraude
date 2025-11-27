package com.uama3.pix_deteccao_fraude.repository;

import com.uama3.pix_deteccao_fraude.model.Transferencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {

    
    List<Transferencia> findByIdRemetenteAndDataHoraAfter(String idRemetente, LocalDateTime dataHoraCorte);

    
    List<Transferencia> findTop1ByIdRemetenteOrderByDataHoraAsc(String idRemetente);
}