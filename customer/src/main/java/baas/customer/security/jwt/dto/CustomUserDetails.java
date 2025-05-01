package baas.customer.security.jwt.dto;

import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Builder
@Getter
public class CustomUserDetails implements UserDetails {

    private Long id;
    private String email;
    private String password;
    private String accessToken;
    private Collection<? extends GrantedAuthority> authorities;

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 혹은 실제 계정 상태에 따라 변경
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // 혹은 실제 계정 상태에 따라 변경
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 혹은 실제 자격 증명 상태에 따라 변경
    }

    @Override
    public boolean isEnabled() {
        return true; // 혹은 실제 계정 활성화 상태에 따라 변경
    }
}
