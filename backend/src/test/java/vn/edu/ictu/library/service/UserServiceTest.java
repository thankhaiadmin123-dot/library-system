package vn.edu.ictu.library.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static vn.edu.ictu.library.service.TestData.user;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import vn.edu.ictu.library.entity.Role;
import vn.edu.ictu.library.entity.User;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository users;
    @InjectMocks UserService service;

    @Test
    void setRole_self_throws400() {
        when(users.findById(1L)).thenReturn(Optional.of(user(1L, "admin", Role.ADMIN)));
        ApiException ex = assertThrows(ApiException.class, () -> service.setRole("admin", 1L, Role.MEMBER));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void setRole_other_updates() {
        User target = user(2L, "member1", Role.MEMBER);
        when(users.findById(2L)).thenReturn(Optional.of(target));
        when(users.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals(Role.LIBRARIAN, service.setRole("admin", 2L, Role.LIBRARIAN).role());
    }

    @Test
    void setActive_self_throws400() {
        when(users.findById(1L)).thenReturn(Optional.of(user(1L, "admin", Role.ADMIN)));
        ApiException ex = assertThrows(ApiException.class, () -> service.setActive("admin", 1L, false));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void setActive_other_updates() {
        User target = user(2L, "member1", Role.MEMBER);
        when(users.findById(2L)).thenReturn(Optional.of(target));
        when(users.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
        assertFalse(service.setActive("admin", 2L, false).active());
    }

    @Test
    void setRole_unknown_throws404() {
        when(users.findById(9L)).thenReturn(Optional.empty());
        ApiException ex = assertThrows(ApiException.class, () -> service.setRole("admin", 9L, Role.ADMIN));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
