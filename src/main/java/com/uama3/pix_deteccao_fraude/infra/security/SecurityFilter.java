package com.uama3.pix_deteccao_fraude.infra.security;

import com.uama3.pix_deteccao_fraude.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    TokenService tokenService;
    @Autowired
    UsuarioRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var token = this.recoverToken(request);
        
        if(token != null){
            var login = tokenService.validateToken(token);
            System.out.println("DEBUG - Token recebido. Login extraído: " + login); // LOG 1

            if(!login.isEmpty()) {
                UserDetails user = userRepository.findByLogin(login);

                if(user != null){
                    System.out.println("DEBUG - Usuário encontrado no Banco: " + user.getUsername() + " com permissões: " + user.getAuthorities()); // LOG 2
                    var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    System.out.println("DEBUG - ERRO: Token válido, mas usuário não encontrado no banco (DB limpou?)"); // LOG ERRO
                }
            }
        } else {
            System.out.println("DEBUG - Nenhum token encontrado no cabeçalho");
        }
        
        filterChain.doFilter(request, response);
    }

    private String recoverToken(HttpServletRequest request){
        var authHeader = request.getHeader("Authorization");
        if(authHeader == null) return null;
        return authHeader.replace("Bearer ", "");
    }
}