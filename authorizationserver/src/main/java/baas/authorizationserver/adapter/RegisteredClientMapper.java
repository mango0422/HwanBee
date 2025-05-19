package baas.authorizationserver.adapter;

import baas.authorizationserver.entity.RegisteredClientEntity;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;

import java.util.stream.Collectors;

public class RegisteredClientMapper {

    public static RegisteredClientEntity toEntity(RegisteredClient rc) {
        return RegisteredClientEntity.builder()
                .id(rc.getId())
                .clientId(rc.getClientId())
                .clientSecret(rc.getClientSecret())
                .clientName(rc.getClientName())
                .redirectUris(rc.getRedirectUris())
                .scopes(rc.getScopes())
                .grantTypes(rc.getAuthorizationGrantTypes().stream()
                        .map(AuthorizationGrantType::getValue)
                        .collect(Collectors.toSet()))
                .authMethods(rc.getClientAuthenticationMethods().stream()
                        .map(ClientAuthenticationMethod::getValue)
                        .collect(Collectors.toSet()))
                .build();
    }

    public static RegisteredClient toModel(RegisteredClientEntity entity) {
        RegisteredClient.Builder builder = RegisteredClient.withId(entity.getId())
                .clientId(entity.getClientId())
                .clientSecret(entity.getClientSecret())
                .clientName(entity.getClientName());

        entity.getRedirectUris()
                .forEach(builder::redirectUri);

        entity.getScopes()
                .forEach(builder::scope);

        entity.getGrantTypes()
                .stream()
                .map(AuthorizationGrantType::new)
                .forEach(builder::authorizationGrantType);

        entity.getAuthMethods()
                .stream()
                .map(ClientAuthenticationMethod::new)
                .forEach(builder::clientAuthenticationMethod);

        builder.clientSettings(ClientSettings.builder()
                .requireAuthorizationConsent(true)
                .build());

        return builder.build();
    }
}
