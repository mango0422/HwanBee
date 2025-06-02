package baas.authorizationserver.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "oauth2_authorization_consent")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OAuth2AuthorizationConsentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String registeredClientId;
    @Column(nullable = false)
    private String principalName;
    @Convert(converter = StringSetConverter.class)
    @Column(nullable = false, length = 1000)
    private Set<String> scopes;

    @Builder
    public OAuth2AuthorizationConsentEntity(String registeredClientId, String principalName, Set<String> scopes) {
        this.registeredClientId = registeredClientId;
        this.principalName = principalName;
        this.scopes = scopes;

    }


}
