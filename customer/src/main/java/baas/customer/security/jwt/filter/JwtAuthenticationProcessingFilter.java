package baas.customer.security.jwt.filter;

import baas.customer.member.domain.Member;
import baas.customer.member.repository.MemberRepository;
import baas.customer.security.jwt.domain.RefreshToken;
import baas.customer.security.jwt.dto.CustomUserDetails;
import baas.customer.security.jwt.repository.RefreshTokenRepository;
import baas.customer.security.jwt.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.core.authority.mapping.NullAuthoritiesMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
@Component
public class JwtAuthenticationProcessingFilter extends OncePerRequestFilter {

    private static final String NO_CHECK_URL = "/login"; // "/login"으로 들어오는 요청은 Filter 작동 X

    private final JwtService jwtService;
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    private GrantedAuthoritiesMapper authoritiesMapper = new NullAuthoritiesMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1) 로그인 엔드포인트는 패스스루
        if (NO_CHECK_URL.equals(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2) RefreshToken이 헤더/쿠키에 있으면 재발급 로직
        Optional<String> maybeRt = jwtService.extractRefreshToken(request)
                .filter(jwtService::isValid);

        if (maybeRt.isPresent()) {
            reIssueAccessTokenWithRefresh(response, maybeRt.get());
            return;
        }

        // 3) 아니면 AccessToken으로 인증 처리
        authenticateByAccessToken(request);
        filterChain.doFilter(request, response);
    }

    private void reIssueAccessTokenWithRefresh(HttpServletResponse response, String refreshToken) {
        refreshTokenRepository.findById(refreshToken)
                .map(RefreshToken::getUserId)
                .flatMap(memberRepository::findByEmail)
                .ifPresent(member -> {
                    // 1) 새 토큰 생성 & Redis 업데이트
                    String newRt = reIssueRefreshToken(member.getEmail());
                    // 2) 새 AccessToken 생성
                    String newAt = jwtService.createAccessToken(member.getEmail());
                    // 3) 응답에 토큰 모두 담기
                    jwtService.sendTokens(response, newAt, newRt);
                });
    }

    private String reIssueRefreshToken(String email) {
        String newToken = jwtService.createRefreshToken();
        RefreshToken saved = refreshTokenRepository.findByUserId(email)
                .map(rt -> {
                    rt.update(newToken);
                    return rt;
                })
                .orElseGet(() -> RefreshToken.builder()
                        .refreshToken(newToken)
                        .userId(email)
                        .build());
        refreshTokenRepository.save(saved);
        return newToken;
    }

    private void authenticateByAccessToken(HttpServletRequest request) {
        jwtService.extractAccessToken(request)
                .filter(jwtService::isValid)
                .flatMap(jwtService::extractEmail)
                .flatMap(memberRepository::findByEmail)
                .ifPresent(member -> {
                    CustomUserDetails userDetails = CustomUserDetails.builder()
                            .id(member.getId())
                            .email(member.getEmail())
                            .accessToken(jwtService.extractAccessToken(request).orElse(null))
                            .authorities(
                                    Collections.singletonList(
                                            new SimpleGrantedAuthority(member.getLegalType().toString())
                                    )
                            )
                            .build();

                    Authentication auth = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            authoritiesMapper.mapAuthorities(userDetails.getAuthorities())
                    );
                    SecurityContextHolder.getContext().setAuthentication(auth);
                });
    }



}
