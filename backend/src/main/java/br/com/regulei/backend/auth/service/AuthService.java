package br.com.regulei.backend.auth.service;

import br.com.regulei.backend.auth.dto.LoginRequestDTO;
import br.com.regulei.backend.auth.dto.RegisterRequestDTO;
import br.com.regulei.backend.auth.dto.UserResponseDTO;
import br.com.regulei.backend.security.UserPrincipal;
import br.com.regulei.backend.user.entity.User;
import br.com.regulei.backend.user.repository.UserRepository;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthService(UserRepository userRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    public UserResponseDTO register(RegisterRequestDTO dto){
        String emailNormalizado = dto.getEmail().toLowerCase().replace(" ", "");
        //Exceção de conflito
        if (userRepository.existsByEmail(emailNormalizado)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este email já está cadastrado");
        }
        String senhaHash = passwordEncoder.encode(dto.getSenha());



        User user = modelMapper.map(dto, User.class);
        user.setEmail(emailNormalizado);
        user.setPasswordHash(senhaHash);

        User userSaved = userRepository.saveAndFlush(user);

        return modelMapper.map(userSaved, UserResponseDTO.class);
    }

public UserResponseDTO login(LoginRequestDTO dto, HttpServletRequest request, HttpServletResponse response){
        String emailNormalizado = dto.getEmail().strip().toLowerCase(Locale.ROOT);


    // 1. Valida e-mai e senha usando CustomUserDetailsService + BCrypt
    Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(emailNormalizado, dto.getSenha())
    );

    //2. Cria o contexto de segurança e salva na sessão HTTP (gera o JSESSIONID)
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(authentication);
    SecurityContextHolder.setContext(context);
    securityContextRepository.saveContext(context, request, response);

    //3. Extrai o UserPrincipal autenticado e devolve o DTO
    UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
    return modelMapper.map(principal.getUser(), UserResponseDTO.class);
}
    public UserResponseDTO getCurrentUser(UserPrincipal principal){
        return modelMapper.map(principal.getUser(), UserResponseDTO.class);
    }


}
