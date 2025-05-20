package baas.customer.security.config;

import com.auth0.jwt.algorithms.Algorithm;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
@Getter
public class JwtConfig {

    private final String keyId;
    private final RSAPrivateKey privateKey;
    private final RSAPublicKey publicKey;
    private final int accessTokenExpirationPeriod;
    private final int refreshTokenExpirationPeriod;
    private final String accessTokenName;
    private final String refreshTokenName;
    private final String frontendUrl;
    private final Algorithm algorithm;

    public static final String ACCESS_TOKEN_SUBJECT = "AccessToken";
    public static final String REFRESH_TOKEN_SUBJECT = "RefreshToken";




    public JwtConfig(
            @Value("${jwt.key-id}")            String keyId,
            @Value("${jwt.private-key-path}") String privateKeyPath,
            @Value("${jwt.public-key-path}")  String publicKeyPath,
            @Value("${jwt.access.expiration}") int accessTokenExpirationPeriod,
            @Value("${jwt.refresh.expiration}") int refreshTokenExpirationPeriod,
            @Value("${jwt.access.cookie}") String accessTokenName,
            @Value("${jwt.refresh.cookie}") String refreshTokenName,
            @Value("${jwt.redirect-uri}") String frontendUrl
    ) throws Exception {
        this.keyId      = keyId;
        this.privateKey = loadPrivateKey(privateKeyPath);
        this.publicKey  = loadPublicKey(publicKeyPath);
        this.accessTokenExpirationPeriod = accessTokenExpirationPeriod;
        this.refreshTokenExpirationPeriod = refreshTokenExpirationPeriod;
        this.accessTokenName = accessTokenName;
        this.refreshTokenName = refreshTokenName;
        this.frontendUrl = frontendUrl;
        this.algorithm  = Algorithm.RSA256(publicKey, privateKey);
    }

    private RSAPrivateKey loadPrivateKey(String path) throws Exception {
        String pem = new String(Files.readAllBytes(Paths.get(path)))
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(pem);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(der);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return (RSAPrivateKey) kf.generatePrivate(spec);
    }

    private RSAPublicKey loadPublicKey(String path) throws Exception {
        String pem = new String(Files.readAllBytes(Paths.get(path)))
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(pem);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return (RSAPublicKey) kf.generatePublic(spec);
    }
}
