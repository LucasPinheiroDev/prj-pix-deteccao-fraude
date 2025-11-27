package com.uama3.pix_deteccao_fraude.controller;

import com.uama3.pix_deteccao_fraude.dto.AuthenticationDTO;
import com.uama3.pix_deteccao_fraude.dto.LoginResponseDTO;
import com.uama3.pix_deteccao_fraude.dto.RegisterDTO;
import com.uama3.pix_deteccao_fraude.infra.security.TokenService;
import com.uama3.pix_deteccao_fraude.model.Usuario;
import com.uama3.pix_deteccao_fraude.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody @Valid AuthenticationDTO data){
        // Encapsula usuario e senha para o Spring Security validar
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.login(), data.password());
        
        // Autentica (se a senha estiver errada, lança exceção automaticamente)
        var auth = this.authenticationManager.authenticate(usernamePassword);

        // Gera o token para o usuário autenticado
        var token = tokenService.generateToken((Usuario) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @PostMapping("/register")
    public ResponseEntity register(@RequestBody @Valid RegisterDTO data){
        // Verifica se usuário já existe
        if(this.repository.findByLogin(data.login()) != null) return ResponseEntity.badRequest().build();

        // Criptografa a senha antes de salvar no banco
        String encryptedPassword = new BCryptPasswordEncoder().encode(data.password());
        
        // Cria o novo usuário
        Usuario newUser = new Usuario(data.login(), encryptedPassword, data.role());

        this.repository.save(newUser);

        return ResponseEntity.ok().build();
    }
}