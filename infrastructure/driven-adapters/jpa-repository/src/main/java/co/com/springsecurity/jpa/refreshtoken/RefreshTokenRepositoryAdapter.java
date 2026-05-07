package co.com.springsecurity.jpa.refreshtoken;

import co.com.springsecurity.jpa.usersecurity.UserSecurityEntity;
import co.com.springsecurity.model.refreshtoken.RefreshToken;
import co.com.springsecurity.model.refreshtoken.gateways.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Adaptador JPA que implementa el gateway RefreshTokenRepository del dominio.
 * Usa Schedulers.boundedElastic() para ejecutar operaciones bloqueantes de JPA
 * dentro del contexto reactivo de WebFlux sin bloquear el event loop.
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {
    private final RefreshTokenJPARepository jpaRepository;

    @Override
    public Mono<RefreshToken> save(RefreshToken refreshToken) {
        return Mono.fromCallable(() -> {
            RefreshTokenEntity entity = toEntity(refreshToken);
            RefreshTokenEntity saved = jpaRepository.save(entity);
            return toDomain(saved);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<RefreshToken> findById(String id) {
        return Mono.fromCallable(() -> jpaRepository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optionalEntity -> Mono.justOrEmpty(optionalEntity.map(this::toDomain)));
    }

    @Override
    public Mono<RefreshToken> findByTokenHash(String tokenHash) {
        return Mono.fromCallable(() -> jpaRepository.findByTokenHash(tokenHash))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optionalEntity -> Mono.justOrEmpty(optionalEntity.map(this::toDomain)));
    }

    @Override
    public Mono<Void> revokeAllByTokenFamily(String tokenFamily) {
        return Mono.fromRunnable(() -> jpaRepository.revokeAllByTokenFamily(tokenFamily))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    @Override
    public Mono<Void> revokeAllByUserId(String userId) {
        return Mono.fromRunnable(() -> jpaRepository.revokeAllByUserId(userId))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    private RefreshTokenEntity toEntity(RefreshToken domain) {
        UserSecurityEntity userReference = UserSecurityEntity.builder()
                .id(domain.getUserId())
                .build();

        return RefreshTokenEntity.builder()
                .id(domain.getId())
                .tokenHash(domain.getTokenHash())
                .user(userReference)
                .tokenFamily(domain.getTokenFamily())
                .expiresAt(domain.getExpiresAt())
                .absoluteSessionExpiry(domain.getAbsoluteSessionExpiry())
                .used(domain.isUsed())
                .revoked(domain.isRevoked())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    private RefreshToken toDomain(RefreshTokenEntity entity) {
        return RefreshToken.builder()
                .id(entity.getId())
                .tokenHash(entity.getTokenHash())
                .userId(entity.getUser().getId())
                .tokenFamily(entity.getTokenFamily())
                .expiresAt(entity.getExpiresAt())
                .absoluteSessionExpiry(entity.getAbsoluteSessionExpiry())
                .used(entity.isUsed())
                .revoked(entity.isRevoked())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}

