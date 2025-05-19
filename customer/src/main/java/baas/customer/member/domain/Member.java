package baas.customer.member.domain;

import baas.common.domain.BaseTimeEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;


@Table(name = "member")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class Member extends BaseTimeEntity implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "이름은 필수 입력값입니다.")
    @Size(max = 45, message = "이름은 최대 45자까지 가능합니다.")
    @Column(nullable = false, length = 45)
    private String name;

    @NotBlank(message = "이메일은 필수 입력값입니다.")
    @Email(message = "유효한 이메일 형식이어야 합니다.")
    @Size(max = 45, message = "이메일은 최대 45자까지 가능합니다.")
    @Column(nullable = false, unique = true, length = 45)
    private String email;

    @NotBlank(message = "전화번호는 필수 입력값입니다.")
    @Pattern(
            regexp = "^\\+?[0-9]{1,3}?[- .]?[0-9]{1,14}$",
            message = "유효한 전화번호 형식이어야 합니다."
    )
    @Column(nullable = false, length = 15)
    private String phoneNumber;

    @NotBlank(message = "주소는 필수 입력값입니다.")
    @Size(max = 100, message = "주소는 최대 100자까지 가능합니다.")
    @Column(nullable = false, length = 100)
    private String address;

    @Column(nullable = false, length = 100)
    private String password;

    @PositiveOrZero(message = "리스크 점수는 0 이상이어야 합니다.")
    private Long riskScore;

    @NotNull(message = "법인 구분은 필수 입력값입니다.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LegalType legalType;

    @NotNull(message = "KYC 상태는 필수 입력값입니다.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KycStatus kycStatus;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }
    @Override public String getUsername() { return email; }
    @Override public String getPassword() { return password; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked()  { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() {
        return this.kycStatus == KycStatus.PENDING;
    }


}
