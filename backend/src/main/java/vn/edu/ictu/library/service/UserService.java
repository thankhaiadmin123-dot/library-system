package vn.edu.ictu.library.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ictu.library.dto.Dtos.UserDto;
import vn.edu.ictu.library.entity.Role;
import vn.edu.ictu.library.entity.User;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;

    public static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole(), u.isActive());
    }

    public UserDto me(String username) {
        return toDto(users.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Chưa đăng nhập")));
    }

    public List<UserDto> list() {
        return users.findAll().stream().map(UserService::toDto).toList();
    }

    @Transactional
    public UserDto setRole(String actor, Long id, Role role) {
        User u = find(id);
        if (u.getUsername().equals(actor)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể tự đổi quyền của chính mình");
        }
        u.setRole(role);
        return toDto(users.save(u));
    }

    @Transactional
    public UserDto setActive(String actor, Long id, boolean active) {
        User u = find(id);
        if (u.getUsername().equals(actor)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể tự khóa tài khoản của chính mình");
        }
        u.setActive(active);
        return toDto(users.save(u));
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));
    }
}
