package vn.edu.ictu.library.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static vn.edu.ictu.library.service.TestData.user;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.edu.ictu.library.dto.Dtos.*;
import vn.edu.ictu.library.entity.Role;
import vn.edu.ictu.library.entity.User;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.UserRepository;
import vn.edu.ictu.library.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;
    @InjectMocks AuthService service;

    private final RegisterRequest reg = new RegisterRequest("newuser", "secret1", "Người Dùng", "new@test.vn");

    @Test
    void register_duplicateUsername_throws409() {
        when(users.existsByUsername("newuser")).thenReturn(true);
        ApiException ex = assertThrows(ApiException.class, () -> service.register(reg));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void register_duplicateEmail_throws409() {
        when(users.existsByUsername("newuser")).thenReturn(false);
        when(users.existsByEmail("new@test.vn")).thenReturn(true);
        ApiException ex = assertThrows(ApiException.class, () -> service.register(reg));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void register_success_encodesPasswordAndSetsMember() {
        when(encoder.encode("secret1")).thenReturn("ENC");
        when(users.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            u.setId(1L);
            return u;
        });
        UserDto dto = service.register(reg);
        ArgumentCaptor<User> cap = ArgumentCaptor.forClass(User.class);
        verify(users).save(cap.capture());
        assertEquals("ENC", cap.getValue().getPassword());
        assertEquals(Role.MEMBER, dto.role());
    }

    @Test
    void login_wrongPassword_throws401() {
        User u = user(1L, "member1", Role.MEMBER);
        when(users.findByUsername("member1")).thenReturn(Optional.of(u));
        when(encoder.matches("bad", "hash")).thenReturn(false);
        ApiException ex = assertThrows(ApiException.class, () -> service.login(new LoginRequest("member1", "bad")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void login_unknownUser_throws401() {
        when(users.findByUsername("ghost")).thenReturn(Optional.empty());
        ApiException ex = assertThrows(ApiException.class, () -> service.login(new LoginRequest("ghost", "x")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void login_lockedAccount_throws403() {
        User u = user(1L, "member1", Role.MEMBER);
        u.setActive(false);
        when(users.findByUsername("member1")).thenReturn(Optional.of(u));
        when(encoder.matches("pw", "hash")).thenReturn(true);
        ApiException ex = assertThrows(ApiException.class, () -> service.login(new LoginRequest("member1", "pw")));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }

    @Test
    void login_success_returnsToken() {
        User u = user(1L, "member1", Role.MEMBER);
        when(users.findByUsername("member1")).thenReturn(Optional.of(u));
        when(encoder.matches("pw", "hash")).thenReturn(true);
        when(jwt.generate("member1", Role.MEMBER)).thenReturn("TOKEN");
        AuthResponse res = service.login(new LoginRequest("member1", "pw"));
        assertEquals("TOKEN", res.token());
        assertEquals(Role.MEMBER, res.role());
    }
}
