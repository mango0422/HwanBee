package baas.authorizationserver.entity;

import baas.common.domain.BaseTimeEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Set;


@Entity
@Table(name = "oauth2_registered_client")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisteredClientEntity extends BaseTimeEntity {

    @Id
    private String id;  // UUID

    @NotBlank
    @Column(nullable = false, unique = true)
    private String clientId;

    @NotBlank
    @Column(nullable = false)
    private String clientSecret;

    private String clientName;

    @Convert(converter = StringSetConverter.class)
    @Column(length = 1000)
    private Set<String> redirectUris;

    @Convert(converter = StringSetConverter.class)
    @Column(length = 1000)
    private Set<String> scopes;

    @Convert(converter = StringSetConverter.class)
    @Column(length = 500)
    private Set<String> grantTypes;

    @Convert(converter = StringSetConverter.class)
    @Column(length = 500)
    private Set<String> authMethods;




}
