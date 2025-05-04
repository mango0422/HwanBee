package baas.customer.security.jwt.service;

import baas.common.error.BaseErrorException;
import baas.customer.member.domain.Member;
import baas.customer.member.exception.MemberErrorCode;
import baas.customer.member.repository.MemberRepository;
import baas.customer.security.config.JwtConfig;
import baas.customer.security.jwt.dto.MemberLoginSuccessRes;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {
    private final MemberRepository memberRepository;
    private final JwtConfig jwtConfig;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtTokenExtractor jwtTokenExtractor;
    private final JwtTokenSender jwtTokenSender;

    @Override
    public String createAccessToken(String email) {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new BaseErrorException(MemberErrorCode.MEMBER_NOT_FOUND));
        return jwtTokenProvider.generateAccessToken(email, member.getId());
    }

    @Override
    public String createRefreshToken() {
        return jwtTokenProvider.generateRefreshToken();
    }

    @Override
    public void sendTokens(HttpServletResponse res, String at, String rt) {
        // 응답 바디
        var body = MemberLoginSuccessRes.builder()
                .success(true)
                .message("로그인 성공")
                .accessToken(at)
                .refreshToken(rt)
                .build();
        jwtTokenSender.writeJsonResponse(res, body);

        // 쿠키
        jwtTokenSender.addCookie(res, jwtConfig.getAccessTokenName(), at, "/", jwtConfig.getAccessTokenExpirationPeriod(), false);
        jwtTokenSender.addCookie(res, jwtConfig.getRefreshTokenName(), rt, "/api/v1/refresh/token", jwtConfig.getRefreshTokenExpirationPeriod(), true);
    }

    @Override
    public Optional<String> extractAccessToken(HttpServletRequest req) {
        return jwtTokenExtractor.fromHeader(req, AUTHORIZATION)
                .or(() -> jwtTokenExtractor.fromCookie(req, jwtConfig.getAccessTokenName()));
    }

    @Override
    public Optional<String> extractRefreshToken(HttpServletRequest req) {
        return jwtTokenExtractor.fromCookie(req, jwtConfig.getRefreshTokenName());
    }

    @Override
    public Optional<String> extractEmail(String token) {
        try {
            DecodedJWT jwt = jwtTokenProvider.validateToken(token);
            return Optional.ofNullable(jwt.getClaim("email").asString());
        } catch (JWTVerificationException e) {
            return Optional.empty();
        }
    }


    @Override
    public boolean isValid(String token) {
        try {
            jwtTokenProvider.validateToken(token);
            return true;
        } catch (JWTVerificationException e) {
            return false;
        }
    }
}
