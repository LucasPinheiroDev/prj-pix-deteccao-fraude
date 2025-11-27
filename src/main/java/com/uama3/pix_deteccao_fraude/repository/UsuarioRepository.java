package com.uama3.pix_deteccao_fraude.repository;

import com.uama3.pix_deteccao_fraude.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
    
    // Método utilizado pelo SecurityFilter e pelo Service de Autenticação
    // para encontrar o usuário pelo login (email ou username).
    UserDetails findByLogin(String login);
}