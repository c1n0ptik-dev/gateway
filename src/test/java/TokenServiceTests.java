import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;

import org.junit.jupiter.api.Test;

import com.darii.gateway.config.property.JwtProperties;
import com.darii.gateway.exception.InvalidTokenException;
import com.darii.gateway.model.User;
import com.darii.gateway.service.TokenService;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.Encoders;

public class TokenServiceTests {

    private static final String MOCK_SECRET = "nNp+P94iHWrtk6xQsNy21ERHCAHcNm7RPqqKfppdERs=";
    private static final JwtProperties props = new JwtProperties(MOCK_SECRET, "test-issuer",
            Duration.ofHours(1));

    @Test
    public void generate_parse_ReturnsIdCorrectly() {
        User user = User.builder().id(1L).build();

        Clock now = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
        TokenService issuer = new TokenService(props, now);

        Clock later = Clock.offset(now, props.expiration());
        TokenService validator = new TokenService(props, later);

        String token = issuer.generate(user);
        String id = validator.parse(token);

        assertEquals(user.getId().toString(), id);
    }

    @Test
    public void generate_parse_ExpiredToken() {
        User user = User.builder().id(1L).build();

        Clock now = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
        TokenService issuer = new TokenService(props, now);

        Clock later = Clock.offset(now, props.expiration().plusMinutes(1));
        TokenService validator = new TokenService(props, later);

        String token = issuer.generate(user);

        assertThrows(InvalidTokenException.class, () -> validator.parse(token));
    }

    @Test
    public void generate_parse_InvalidIssuer() {
        User user = User.builder().id(1L).build();

        Clock now = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
        TokenService issuer = new TokenService(props, now);

        Clock later = Clock.offset(now, props.expiration());
        TokenService validator = new TokenService(new JwtProperties(MOCK_SECRET, "hacked", props.expiration()), later);

        String token = issuer.generate(user);

        assertThrows(InvalidTokenException.class, () -> validator.parse(token));
    }

    @Test
    public void generate_parse_CharChanged() {
        Encoder encoder = Base64.getEncoder().withoutPadding();
        Decoder decoder = Base64.getUrlDecoder();

        User user = User.builder().id(1L).build();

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
        assertEquals("1", validator.parse(token));
    }

}
