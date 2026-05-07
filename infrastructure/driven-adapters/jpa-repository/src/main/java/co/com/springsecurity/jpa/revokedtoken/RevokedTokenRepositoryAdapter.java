package co.com.springsecurity.jpa.revokedtoken;

import co.com.springsecurity.model.revokedtoken.RevokedToken;
import co.com.springsecurity.model.revokedtoken.gateways.RevokedTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Adaptador JPA que implementa el gateway RevokedTokenRepository del dominio.
 * Maneja la blacklist de access tokens revocados en PostgreSQL.
 */
@Service
@RequiredArgsConstructor
public class RevokedTokenRepositoryAdapter implements RevokedTokenRepository {
    private final RevokedTokenJPARepository jpaRepository;

    @Override
    public Mono<RevokedToken> save(RevokedToken revokedToken) {
        return Mono.fromCallable(() -> {
            RevokedTokenEntity entity = toEntity(revokedToken);
            RevokedTokenEntity saved = jpaRepository.save(entity);
            return toDomain(saved);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Boolean> existsByJti(String jti) {
        return Mono.fromCallable(() -> jpaRepository.existsByJti(jti))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private RevokedTokenEntity toEntity(RevokedToken domain) {
        return RevokedTokenEntity.builder()
                .id(domain.getId())
                .jti(domain.getJti())
                .expiresAt(domain.getExpiresAt())
                .revokedAt(domain.getRevokedAt())
                .build();
    }

    private RevokedToken toDomain(RevokedTokenEntity entity) {
        return RevokedToken.builder()
                .id(entity.getId())
                .jti(entity.getJti())
                .expiresAt(entity.getExpiresAt())
                .revokedAt(entity.getRevokedAt())
                .build();
    }
}

