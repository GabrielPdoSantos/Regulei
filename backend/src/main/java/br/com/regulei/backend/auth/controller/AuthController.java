package br.com.regulei.backend.auth.controller;

import br.com.regulei.backend.auth.dto.LoginRequestDTO;
import br.com.regulei.backend.auth.dto.RegisterRequestDTO;
import br.com.regulei.backend.auth.dto.UserResponseDTO;
import br.com.regulei.backend.auth.service.AuthService;
import br.com.regulei.backend.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register (@Valid @RequestBody RegisterRequestDTO dto) {
        UserResponseDTO resposta = authService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> login (@Valid @RequestBody LoginRequestDTO dto, HttpServletRequest request, HttpServletResponse response){
        UserResponseDTO resposta = authService.login(dto, request, response);
        return ResponseEntity.ok(resposta);
    }
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> me(@AuthenticationPrincipal UserPrincipal principal){
        UserResponseDTO resposta = authService.getCurrentUser(principal);
        return ResponseEntity.ok(resposta);
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf (CsrfToken token){
        token.getToken();
        return ResponseEntity.noContent().build();
    }
}

