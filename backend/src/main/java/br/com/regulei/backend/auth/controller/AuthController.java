package br.com.regulei.backend.auth.controller;

import br.com.regulei.backend.auth.dto.LoginRequestDTO;
import br.com.regulei.backend.auth.dto.RegisterRequestDTO;
import br.com.regulei.backend.auth.dto.UserResponseDTO;
import br.com.regulei.backend.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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



}
