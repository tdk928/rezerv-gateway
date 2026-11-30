package bg.rezerv.gateway.security;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import bg.rezerv.gateway.config.JwtProperties;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Пример за interview: таблица с отказани token-и.
 * Всеки ред е един реален отказ, с очаквания текст на грешката.
 */
@DisplayName("Gateway rejects a token that is not ours")
class JwtRejectionExamplesTest {

    private static final String SECRET = "dev-secret-change-me-0123456789abcdef0123456789abcdef";
    private static final String OTHER_SECRET = "another-secret-x-0123456789abcdef0123456789abcdefff";

    private final JwtValidator validator = new JwtValidator(new JwtProperties(SECRET));

    @ParameterizedTest(name = "{0}")
    @MethodSource("rejected")
    void rejects(Rejection rejection) {
        assertThatThrownBy(() -> validator.validate(rejection.token()))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining(rejection.messagePart());
    }

    static Stream<Rejection> rejected() throws Exception {
        return Stream.of(
                new Rejection("blank text is not a JWT", "not-a-jwt", "Malformed"),
                new Rejection("a token signed with another secret", signed(OTHER_SECRET, subjectAndExpiry()), "signature"),
                new Rejection("an expired token", signed(SECRET, subjectAndExpiry().expirationTime(Date.from(Instant.now().minusSeconds(60)))), "expired"),
                new Rejection("a token without sub", signed(SECRET, new JWTClaimsSet.Builder().expirationTime(Date.from(Instant.now().plusSeconds(900)))), "sub"));
    }

    private static JWTClaimsSet.Builder subjectAndExpiry() {
        return new JWTClaimsSet.Builder()
                .subject("15")
                .expirationTime(Date.from(Instant.now().plusSeconds(900)));
    }

    private static String signed(String secret, JWTClaimsSet.Builder claims) throws Exception {
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims.build());
        jwt.sign(new MACSigner(secret.getBytes()));
        return jwt.serialize();
    }

    record Rejection(String name, String token, String messagePart) {
        @Override
        public String toString() {
            return name;
        }
    }
}
