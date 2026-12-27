package com.example.library.security;

import com.example.library.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Zamienia zweryfikowany token na uzytkownika z bazy. */
@AllArgsConstructor
@Component
public class JwtUserConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final UserRepository userRepository;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        UserPrincipal user = userRepository.findById(UUID.fromString(jwt.getSubject()))
                .map(UserPrincipal::new)
                .orElseThrow(() -> new InvalidBearerTokenException("User no longer exists"));

        return UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
    }
}
