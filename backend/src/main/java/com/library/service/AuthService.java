package com.library.service;

import com.library.dto.AuthRequest;
import com.library.dto.AuthResponse;
import com.library.entity.Role;
import com.library.entity.Student;
import com.library.entity.User;
import com.library.exception.LibraryOperationException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.StudentRepository;
import com.library.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder,
                       AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public AuthResponse authenticate(AuthRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new LibraryOperationException("Invalid username or password");
        }

        if (!user.isEnabled()) {
            throw new LibraryOperationException("Account is disabled. Contact system administrator.");
        }

        String rollNumber = null;
        if (user.getRole() == Role.ROLE_STUDENT) {
            rollNumber = studentRepository.findByUser(user)
                .map(Student::getRollNumber)
                .orElse(null);
        }

        // Mock/standard JWT token generator format for backend demonstration
        String mockJwt = "jwt_token_" + user.getUsername() + "_" + System.currentTimeMillis();

        auditLogService.log("USER_LOGIN", "User", user.getId(), user.getUsername(), "Successful login from " + user.getRole());

        return new AuthResponse(
            mockJwt,
            user.getId(),
            user.getUsername(),
            user.getFullName(),
            user.getRole().name(),
            rollNumber
        );
    }
}
