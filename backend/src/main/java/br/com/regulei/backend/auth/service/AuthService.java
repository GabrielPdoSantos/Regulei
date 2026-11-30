package br.com.regulei.backend.auth.service;

import br.com.regulei.backend.auth.dto.RegisterRequestDTO;
import br.com.regulei.backend.auth.dto.UserResponseDTO;
import br.com.regulei.backend.user.entity.User;
import br.com.regulei.backend.user.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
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





}
