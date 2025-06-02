package baas.authorizationserver.repository;

import baas.authorizationserver.adapter.RegisteredClientMapper;
import baas.authorizationserver.entity.RegisteredClientEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JpaRegisteredClientRepository implements RegisteredClientRepository {

    private final RegisteredClientEntityRepository clientRepo;
    private final PasswordEncoder passwordEncoder;


    @Override
    public void save(RegisteredClient registeredClient) {
        RegisteredClientEntity entity = RegisteredClientMapper.toEntity(registeredClient);
        entity.setClientSecret(passwordEncoder.encode(registeredClient.getClientSecret()));
        clientRepo.save(entity);
    }


    @Override
    public RegisteredClient findById(String id) {
        return clientRepo.findByClientId(id)
                .map(RegisteredClientMapper::toModel)
                .orElse(null);
    }


    @Override
    public RegisteredClient findByClientId(String clientId) {
        return clientRepo.findByClientId(clientId)
                .map(RegisteredClientMapper::toModel)
                .orElse(null);
    }
}
