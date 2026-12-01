package br.com.regulei.backend.security;
import br.com.regulei.backend.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService{
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.isBlank()){
            throw new UsernameNotFoundException("Credenciais inválidas");
        }
        String emailNormalizado = email.strip().toLowerCase(Locale.ROOT);
        return userRepository.findByEmail(emailNormalizado)
                .map(UserPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas"));
        }
    }

