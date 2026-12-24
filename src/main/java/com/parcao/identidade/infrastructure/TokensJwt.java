package com.parcao.identidade.infrastructure;

import com.parcao.identidade.domain.Tokens;
import com.parcao.identidade.domain.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Component
class TokensJwt implements Tokens {

    private static final int BYTES_MINIMOS_HS512 = 64;

    private final SecretKey chave;
    private final Duration validade;

    TokensJwt(@Value("${parcao.app.jwtSecret}") String segredo, @Value("${parcao.app.jwtExpirationMs}") long validadeMs) {
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < BYTES_MINIMOS_HS512) {
            throw new IllegalStateException("PARCAO_APP_JWT_SECRET precisa de ao menos " + BYTES_MINIMOS_HS512 + " bytes");
        }
        this.chave = Keys.hmacShaKeyFor(bytes);
        this.validade = Duration.ofMillis(validadeMs);
    }

    @Override
    public String emitir(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(usuario.id().toString())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plus(validade)))
                .signWith(chave, Jwts.SIG.HS512)
                .compact();
    }

    @Override
    public Optional<Long> ler(String token) {
        try {
            return Optional.of(Long.valueOf(Jwts.parser().verifyWith(chave).build()
                    .parseSignedClaims(token).getPayload().getSubject()));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
