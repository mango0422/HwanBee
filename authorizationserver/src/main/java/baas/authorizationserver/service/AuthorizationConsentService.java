package baas.authorizationserver.service;

import baas.authorizationserver.entity.OAuth2AuthorizationConsentEntity;
import baas.authorizationserver.repository.OAuth2AuthorizationConsentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;

@Service
@RequiredArgsConstructor
public class AuthorizationConsentService implements OAuth2AuthorizationConsentService {

    private final OAuth2AuthorizationConsentRepository repo;

    @Override
    public void save(OAuth2AuthorizationConsent consent) {

        OAuth2AuthorizationConsentEntity entity = OAuth2AuthorizationConsentEntity.builder()
                .registeredClientId(consent.getRegisteredClientId())
                .principalName(consent.getPrincipalName())
                .scopes(consent.getScopes())
                .build();


        repo.findByRegisteredClientIdAndPrincipalName(
                consent.getRegisteredClientId(),
                consent.getPrincipalName()
        ).ifPresent(existing -> entity.setId(existing.getId()));

        repo.save(entity);
    }

    @Override
    public void remove(OAuth2AuthorizationConsent consent) {
        repo.deleteByRegisteredClientIdAndPrincipalName(
                consent.getRegisteredClientId(),
                consent.getPrincipalName());
    }

    @Override
    public OAuth2AuthorizationConsent findById(String registeredClientId, String principalName) {
        return repo.findByRegisteredClientIdAndPrincipalName(registeredClientId, principalName)
                .map(e -> {
                    // OAuth2AuthorizationConsent 빌더에 scope를 하나씩 추가
                    OAuth2AuthorizationConsent.Builder builder =
                            OAuth2AuthorizationConsent.withId(registeredClientId, principalName);
                    for (String scope : e.getScopes()) {
                        builder.scope(scope);
                    }
                    return builder.build();
                })
                .orElse(null);
    }
}
