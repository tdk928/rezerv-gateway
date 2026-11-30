package bg.rezerv.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import bg.rezerv.gateway.config.AuthProperties;
import bg.rezerv.gateway.config.HeaderNames;
import bg.rezerv.gateway.config.JwtProperties;
import bg.rezerv.gateway.security.JwtValidator;
import reactor.core.publisher.Mono;

/**
 * Заключва JSON-а, който gateway връща преди заявката да стигне до сервиз.
 */
class GatewayErrorContractCharacterizationTest {

    private static final String SECRET = "dev-secret-change-me-0123456789abcdef0123456789abcdef";

    private final ObjectMapper json = new ObjectMapper();
    private AuthenticationGlobalFilter filter;

    @BeforeEach
    void setUp() {
        filter = new AuthenticationGlobalFilter(
                new JwtValidator(new JwtProperties(SECRET)),
                new AuthProperties(List.of(
                        "/api/auth/login",
                        "/api/business/public/**",
                        "/api/bookings/public/**")),
                json);
    }

    @Test
    void missingTokenHasTheExactErrorContract() throws Exception {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/bookings/schedule")
                        .header(HeaderNames.X_CORRELATION_ID, "corr-fixed")
                        .build());
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        JsonNode body = json.readTree(exchange.getResponse().getBodyAsString().block());
        assertThat(body.get("status").asInt()).isEqualTo(401);
        assertThat(body.get("code").asText()).isEqualTo("UNAUTHORIZED");
        assertThat(body.get("message").asText()).isEqualTo("Missing Authorization header");
        assertThat(body.get("correlationId").asText()).isEqualTo("corr-fixed");
        assertThat(body.get("timestamp").asText()).isNotBlank();
        assertThat(body.size()).isEqualTo(5);
    }

    @Test
    void validTokenDoesNotChangeTheDownstreamStatus() throws Exception {
        String token = token();
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/bookings/schedule")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header(HeaderNames.X_USER_ID, "spoofed")
                        .build());
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenAnswer(invocation -> {
            var forwarded = invocation.getArgument(0, org.springframework.web.server.ServerWebExchange.class);
            assertThat(forwarded.getRequest().getHeaders().getFirst(HeaderNames.X_USER_ID)).isEqualTo("15");
            assertThat(forwarded.getRequest().getHeaders().getFirst(HeaderNames.X_USER_ROLES))
                    .isEqualTo("CLIENT");
            assertThat(forwarded.getRequest().getHeaders().getFirst(HeaderNames.X_USER_ID)).isNotEqualTo("spoofed");
            return Mono.empty();
        });

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isNull();
    }

    private static String token() throws Exception {
        var claims = new JWTClaimsSet.Builder()
                .subject("15")
                .claim("email", "client@example.bg")
                .claim("roles", List.of("CLIENT"))
                .expirationTime(Date.from(Instant.now().plusSeconds(600)))
                .build();
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(SECRET.getBytes()));
        return jwt.serialize();
    }
}
