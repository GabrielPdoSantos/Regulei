package br.com.regulei.backend.security;
import org.springframework.security.core.userdetails.UserDetailsService;
public class CustomUserDetailsService {
    private final UserDetailsService userDetailsService;

    public CustomUserDetailsService(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }
}
