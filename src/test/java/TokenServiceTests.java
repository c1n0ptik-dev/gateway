import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.darii.gateway.config.property.JwtProperties;
import com.darii.gateway.exception.InvalidTokenException;
import com.darii.gateway.model.AuthenticatedUser;
import com.darii.gateway.model.User;
import com.darii.gateway.model.Enum.Role;
import com.darii.gateway.service.TokenService;

public class TokenServiceTests {

    private static final String MOCK_SECRET = "nNp+P94iHWrtk6xQsNy21ERHCAHcNm7RPqqKfppdERs=";
    private static final JwtProperties props = new JwtProperties(MOCK_SECRET, "test-issuer",
            Duration.ofHours(1));

    @Test
    public void generate_parse_returnsIdCorrectly() {
        User user = User.builder().id(1L).roles(Set.of(Role.USER)).build();

        Clock now = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
        TokenService issuer = new TokenService(props, now);

        Clock later = Clock.offset(now, props.expiration());
        TokenService validator = new TokenService(props, later);

        String token = issuer.generate(user);
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) validator.parse(token);

        assertEquals(user.getId().toString(), authenticatedUser.sub());
        assertEquals(user.getRoles(), authenticatedUser.roles());
    }

    @Test
    public void generate_parse_expiredToken() {
        User user = User.builder().id(1L).roles(Set.of(Role.USER)).build();

        Clock now = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
        TokenService issuer = new TokenService(props, now);

        Clock later = Clock.offset(now, props.expiration().plusMinutes(1));
        TokenService validator = new TokenService(props, later);

        String token = issuer.generate(user);

        assertThrows(InvalidTokenException.class, () -> validator.parse(token));
    }

    @Test
    public void generate_parse_invalidIssuer() {
        User user = User.builder().id(1L).roles(Set.of(Role.USER)).build();

        Clock now = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
        TokenService issuer = new TokenService(props, now);

        Clock later = Clock.offset(now, props.expiration());
        TokenService validator = new TokenService(new JwtProperties(MOCK_SECRET, "hacked", props.expiration()), later);

        String token = issuer.generate(user);

        assertThrows(InvalidTokenException.class, () -> validator.parse(token));
    }

    @Test
    public void generate_parse_charChanged() {
        Encoder encoder = Base64.getEncoder().withoutPadding();
        Decoder decoder = Base64.getUrlDecoder();

        User user = User.builder().id(1L).roles(Set.of(Role.ADMIN)).build();

        Clock now = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
        TokenService issuer = new TokenService(props, now);

        Clock later = Clock.offset(now, Duration.ofMinutes(30));
        TokenService validator = new TokenService(props, later);

        String token = issuer.generate(user);

        String[] tokenParts = token.split("\\.");
        String payloadEncoded = tokenParts[1];
        byte[] payloadBytes = decoder.decode(payloadEncoded);
        String payloadString = new String(payloadBytes, StandardCharsets.UTF_8);
        byte[] replacedBytes = payloadString.replace("\"sub\":\"1\"", "\"sub\":\"2\"").getBytes(StandardCharsets.UTF_8);
        String replacedPayload = new String(encoder.encode(replacedBytes), StandardCharsets.UTF_8);

        String newToken = tokenParts[0] + "." + replacedPayload + "." + tokenParts[2];

        assertNotEquals(token, newToken);
        assertThrows(InvalidTokenException.class, () -> validator.parse(newToken));
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) validator.parse(token);
        assertEquals("1", authenticatedUser.sub());
        assertEquals(user.getRoles(), authenticatedUser.roles());
    }

}
