package vn.edu.ictu.library.security;

import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.util.Date;
import org.junit.jupiter.api.Test;
import vn.edu.ictu.library.entity.Role;

class JwtServiceTest {
    private static final String SECRET = "unit-test-secret-unit-test-secret-0123456789";
    private final JwtService jwt = new JwtService(SECRET, 3_600_000L);

    @Test
    void roundTrip_returnsSubjectAndRole() {
        Claims c = jwt.parse(jwt.generate("member1", Role.MEMBER));
        assertEquals("member1", c.getSubject());
        assertEquals("MEMBER", c.get("role", String.class));
    }

    @Test
    void tamperedSignature_throws() {
        String token = jwt.generate("member1", Role.MEMBER);
        String bad = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");
        assertThrows(JwtException.class, () -> jwt.parse(bad));
    }

    @Test
    void expiredToken_throws() {
        String old = jwt.generate("member1", Role.MEMBER, new Date(System.currentTimeMillis() - 2 * 3_600_000L));
        assertThrows(JwtException.class, () -> jwt.parse(old));
    }

    @Test
    void differentSecret_throws() {
        JwtService other = new JwtService("another-secret-another-secret-0123456789ab", 3_600_000L);
        String token = other.generate("member1", Role.MEMBER);
        assertThrows(JwtException.class, () -> jwt.parse(token));
    }

    @Test
    void garbage_throws() {
        assertThrows(JwtException.class, () -> jwt.parse("not.a.jwt"));
    }
}
