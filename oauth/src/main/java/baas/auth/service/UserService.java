package baas.auth.service;

import baas.auth.dto.UserCreateRequest;
import baas.auth.dto.UserResponse;
import baas.auth.entity.Role;
import baas.auth.entity.User;
import baas.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(UserCreateRequest req) {
        User user = User.builder()
                .username(req.username())
                .password(passwordEncoder.encode(req.password()))
                .email(req.email())
                .fullName(req.fullName())
                .roles(Set.of(Role.ROLE_USER))
                .build();

        User saved = userRepository.save(user);

        return new UserResponse(
                saved.getId(),
                saved.getUsername(),
                saved.getEmail(),
                saved.getFullName(),
                saved.getRoles().stream()
                        .map(Enum::name)
                        .collect(Collectors.toSet()),
                saved.isEnabled(),
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );
    }

    public UserResponse getByUsername(String username) {
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("사용자 없음"));
        return new UserResponse(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getFullName(),
                u.getRoles().stream()
                        .map(Enum::name)
                        .collect(Collectors.toSet()),
                u.isEnabled(),
                u.getCreatedAt(),
                u.getUpdatedAt()
        );
    }
}
