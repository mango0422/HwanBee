package baas.auth.config;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

import java.io.InputStream;
import java.security.*;
import java.security.interfaces.*;
import java.util.Objects;

@Configuration
public class JwkConfig {

    @Value("${auth.key.location:auth-private.pem}")
    private String keyLocation;

    @Value("${auth.key.kid:auth-key}")
    private String keyId;

    // ────────────────
    // 1) 프로덕션용 RSA PEM 로드
    // ────────────────
//    @Bean
//    public JWKSource<SecurityContext> jwkSource() throws Exception {
//        String pem;
//        try (InputStream is = getClass().getClassLoader()
//                .getResourceAsStream(keyLocation)) {
//            pem = new String(Objects.requireNonNull(is).readAllBytes());
//        }
//        JWK jwk = RSAKey.parseFromPEMEncodedObjects(pem);
//        if (!(jwk instanceof RSAKey rsaKey)) {
//            throw new JOSEException("JWK is not RSAKey");
//        }
//        RSAKey fullKey = new RSAKey.Builder((RSAPublicKey) rsaKey.toRSAPublicKey())
//                .privateKey((RSAPrivateKey) rsaKey.toRSAPrivateKey())
//                .keyID(keyId)
//                .build();
//        return new ImmutableJWKSet<>(new JWKSet(fullKey));
//    }

    // ────────────────
    // 2) 테스트용 키 자동 생성 (RSA 또는 Ed25519)
    // ────────────────
    @Bean
    public JWKSource<SecurityContext> jwkSource() throws Exception {
        // RSAKey 예시
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        KeyPair rsaKeyPair = gen.generateKeyPair();
        RSAKey rsaJwk = new RSAKey.Builder((RSAPublicKey) rsaKeyPair.getPublic())
                .privateKey((RSAPrivateKey) rsaKeyPair.getPrivate())
                .keyID(keyId)
                .build();

        // 만약 ED25519 쓰려면 아래처럼 EdECKey 사용
        /*
        KeyPairGenerator edGen = KeyPairGenerator.getInstance("Ed25519");
        KeyPair edKeyPair = edGen.generateKeyPair();
        EdECKey edJwk = new EdECKey.Builder(Curve.Ed25519, (PublicKey) edKeyPair.getPublic())
                .privateKey((PrivateKey) edKeyPair.getPrivate())
                .keyID(keyId)
                .build();
        return new ImmutableJWKSet<>(new JWKSet(edJwk));
        */

        return new ImmutableJWKSet<>(new JWKSet(rsaJwk));
    }
}
