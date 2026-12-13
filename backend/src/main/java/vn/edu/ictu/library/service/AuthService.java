package vn.edu.ictu.library.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.edu.ictu.library.dto.Dtos.*;
import vn.edu.ictu.library.entity.Role;
import vn.edu.ictu.library.entity.User;
import vn.edu.ictu.library.exception.ApiException;
import vn.edu.ictu.library.repository.UserRepository;
import vn.edu.ictu.library.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    
    public UserDto register(RegisterRequest r) {
        if (users.existsByUsername(r.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "Tên đăng nhập đã tồn tại");
        }
        if (users.existsByEmail(r.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email đã được sử dụng");
        }
        User u = new User();
        u.setUsername(r.username());
        u.setPassword(encoder.encode(r.password()));
        u.setFullName(r.fullName());
        u.setEmail(r.email());
        u.setRole(Role.MEMBER);   // tự đăng ký luôn là MEMBER, không cho tự chọn quyền
        try {
            return UserService.toDto(users.save(u));
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "Tên đăng nhập hoặc email đã được sử dụng");
        }
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByUsername(r.username())
                .filter(x -> encoder.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu"));
        if (!u.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Tài khoản đã bị khóa");
        }
        return new AuthResponse(jwt.generate(u.getUsername(), u.getRole()), u.getUsername(), u.getRole());
    }
}