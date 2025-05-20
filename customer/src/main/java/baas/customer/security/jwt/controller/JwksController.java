package baas.customer.security.jwt.controller;


import baas.customer.security.config.JwtConfig;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.interfaces.RSAPublicKey;
import java.util.Map;

@RestController
public class JwksController {

    private final RSAPublicKey publicKey;
    private final String keyId;

    public JwksController(JwtConfig jwtConfig) {
        this.publicKey = jwtConfig.getPublicKey();
        this.keyId     = jwtConfig.getKeyId();
    }

    @GetMapping("/.well-known/jwks.json")
    public ResponseEntity<Map<String,Object>> keys() {
        RSAKey jwk = new RSAKey.Builder(publicKey)
                .keyID(keyId)
                .build();
        return ResponseEntity.ok(new JWKSet(jwk).toJSONObject());
    }
}