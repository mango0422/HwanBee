package baas.customer.security.customlogin.service;


import baas.common.error.BaseErrorException;
import baas.customer.member.domain.Member;
import baas.customer.member.exception.MemberErrorCode;
import baas.customer.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomLoginMemberService implements UserDetailsService {


    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new BaseErrorException(MemberErrorCode.MEMBER_NOT_FOUND));

        return User.builder()
                .username(member.getEmail())
                .password(member.getPassword())
                .build();
    }

}
