package baas.customer.security.customlogin.handler;

import baas.customer.member.domain.Member;
import baas.customer.member.repository.MemberRepository;
import baas.customer.security.jwt.domain.RefreshToken;
import baas.customer.security.jwt.repository.RefreshTokenRepository;
import baas.customer.security.jwt.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final MemberRepository memberRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {

        Member member = extractMember(authentication);

        String accessToken = jwtService.createAccessToken(member.getEmail());
        String refreshToken = jwtService.createRefreshToken();

        jwtService.sendTokens(response, accessToken, refreshToken);

        RefreshToken token = RefreshToken.builder()
                .refreshToken(refreshToken)
                .userId(member.getEmail())
                .build();
        refreshTokenRepository.save(token);



    }

    private Member extractMember(Authentication authentication) {
        UserDetails userDetails = (UserDetails)authentication.getPrincipal();
        return memberRepository.findByEmail(userDetails.getUsername()).orElseThrow();
    }

}
