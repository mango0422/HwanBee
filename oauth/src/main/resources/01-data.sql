-- 예제 사용자 (비밀번호: password)
-- BCrypt로 암호화된 'password' -> $2a$10$N0o.hM9uL3OZDECB048E... (실제 값으로 대체 필요)
-- 직접 BCryptPasswordEncoder를 사용하여 생성 후 입력하세요.
-- 예: new BCryptPasswordEncoder().encode("password") 로 생성된 해시값 사용
INSERT IGNORE INTO users (username, password, email, full_name, enabled, roles)
VALUES
    ('user', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'user@example.com', 'Test User', TRUE, 'ROLE_USER'),
    ('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'admin@example.com', 'Admin User', TRUE, 'ROLE_ADMIN,ROLE_USER');

-- 예제 OAuth2 클라이언트
-- client_secret: 'secret' (BCrypt로 암호화된 값 사용 권장, 또는 {noop}secret 형식도 개발용으로는 가능)
-- 여기서는 Spring Authorization Server가 내부적으로 처리할 때 일반 텍스트를 기대하지만, DB 저장 시에는 해싱하는 것이 좋습니다.
-- RegisteredClientRepository를 커스터마이징하여 비밀번호를 해시할 수 있습니다.
-- 기본 JdbcRegisteredClientRepository는 client_secret을 그대로 저장합니다.
-- TokenSettings: JWT access token 유효시간 1시간, refresh token 유효시간 24시간
-- BFF (Resource Server @ localhost:8080)를 위한 클라이언트 정보
INSERT IGNORE INTO oauth2_registered_client (
    id, client_id, client_id_issued_at, client_secret, client_name,
    client_authentication_methods, authorization_grant_types,
    redirect_uris, post_logout_redirect_uris, scopes,
    client_settings, token_settings
) VALUES (
             'bff-client-id-1',                         -- 고유 ID
             'bff-client',                              -- BFF를 위한 새 Client ID
             CURRENT_TIMESTAMP,
             'bff-client-secret',                 -- BFF의 Client Secret (운영에서는 BCrypt 등으로 해싱)
             'BFF Client (Resource Server)',
             'client_secret_basic',                     -- 클라이언트 인증 방식
             'authorization_code,refresh_token',        -- Grant Types
             'http://localhost:8080/login/oauth2/code/bff-client', -- BFF의 콜백 URI (registrationId가 bff-client일 경우)
             'http://localhost:8080/',                  -- BFF에서 로그아웃 후 리디렉션 될 수 있는 URI
             'openid,profile,email,read_scope,write_scope', -- BFF가 요청할 스코프
             -- PKCE는 Confidential 클라이언트에는 필수는 아니지만, 보안 강화 가능 (여기서는 false로 시작)
             '{"@class":"java.util.Collections$UnmodifiableMap","settings.client.require-proof-key":false,"settings.client.require-authorization-consent":true}',
             '{"@class":"java.util.Collections$UnmodifiableMap",
               "settings.token.access-token-format":{"@class":"org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat","value":"self-contained"},
               "settings.token.authorization-code-time-to-live":["java.time.Duration",300.000000000],
               "settings.token.access-token-time-to-live":["java.time.Duration",3600.000000000],
               "settings.token.refresh-token-time-to-live":["java.time.Duration",86400.000000000],
               "settings.token.reuse-refresh-tokens":true,
               "settings.token.id-token-signature-algorithm":"RS256"}'
         );