package com.iitbhilai.ta.service.auth;

import com.iitbhilai.ta.domain.faculty.Faculty;
import com.iitbhilai.ta.domain.ta.TA;
import com.iitbhilai.ta.dto.auth.*;
import com.iitbhilai.ta.exception.AppException;
import com.iitbhilai.ta.exception.UnauthorizedException;
import com.iitbhilai.ta.repository.FacultyRepository;
import com.iitbhilai.ta.repository.TARepository;
import com.iitbhilai.ta.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final TARepository taRepository;
    private final FacultyRepository facultyRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse registerTA(RegisterTARequest request) {
        if (taRepository.existsByIdNumber(request.idNumber())) {
            throw new AppException("TA with this ID already exists", HttpStatus.CONFLICT);
        }
        if (taRepository.existsByEmail(request.email())) {
            throw new AppException("Email already in use", HttpStatus.CONFLICT);
        }
        if (taRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new AppException("Phone number already in use", HttpStatus.CONFLICT);
        }

        TA ta = TA.builder()
                .idNumber(request.idNumber().toLowerCase())
                .name(request.name().toLowerCase())
                .email(request.email().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .gender(request.gender() != null ? request.gender().toLowerCase() : null)
                .bio(request.bio() != null ? request.bio().toLowerCase() : null)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        String accessToken = jwtService.generateAccessToken(ta.getIdNumber(), "TA");
        String refreshToken = jwtService.generateRefreshToken(ta.getIdNumber(), "TA");
        ta.setRefreshToken(refreshToken);
        taRepository.save(ta);

        log.info("TA registered: {}", ta.getIdNumber());
        return new AuthResponse(accessToken, refreshToken, "TA", ta.getIdNumber(), ta.getName(), ta.getEmail());
    }

    public AuthResponse registerFaculty(RegisterFacultyRequest request) {
        if (facultyRepository.existsByIdNumber(request.idNumber())) {
            throw new AppException("Faculty with this ID already exists", HttpStatus.CONFLICT);
        }
        if (facultyRepository.existsByEmail(request.email())) {
            throw new AppException("Email already in use", HttpStatus.CONFLICT);
        }

        Faculty faculty = Faculty.builder()
                .idNumber(request.idNumber().toLowerCase())
                .name(request.name())
                .email(request.email().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        String accessToken = jwtService.generateAccessToken(faculty.getIdNumber(), "FACULTY");
        String refreshToken = jwtService.generateRefreshToken(faculty.getIdNumber(), "FACULTY");
        faculty.setRefreshToken(refreshToken);
        facultyRepository.save(faculty);

        log.info("Faculty registered: {}", faculty.getIdNumber());
        return new AuthResponse(accessToken, refreshToken, "FACULTY", faculty.getIdNumber(), faculty.getName(), faculty.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        return switch (request.userType().toUpperCase()) {
            case "TA" -> loginTA(request.idNumber(), request.password());
            case "FACULTY" -> loginFaculty(request.idNumber(), request.password());
            default -> throw new AppException("Invalid user type. Must be TA or FACULTY", HttpStatus.BAD_REQUEST);
        };
    }

    private AuthResponse loginTA(String idNumber, String password) {
        TA ta = taRepository.findByIdNumber(idNumber.toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(password, ta.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        String accessToken = jwtService.generateAccessToken(ta.getIdNumber(), "TA");
        String refreshToken = jwtService.generateRefreshToken(ta.getIdNumber(), "TA");
        ta.setRefreshToken(refreshToken);
        taRepository.save(ta);

        return new AuthResponse(accessToken, refreshToken, "TA", ta.getIdNumber(), ta.getName(), ta.getEmail());
    }

    private AuthResponse loginFaculty(String idNumber, String password) {
        Faculty faculty = facultyRepository.findByIdNumber(idNumber.toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(password, faculty.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        String accessToken = jwtService.generateAccessToken(faculty.getIdNumber(), "FACULTY");
        String refreshToken = jwtService.generateRefreshToken(faculty.getIdNumber(), "FACULTY");
        faculty.setRefreshToken(refreshToken);
        facultyRepository.save(faculty);

        return new AuthResponse(accessToken, refreshToken, "FACULTY", faculty.getIdNumber(), faculty.getName(), faculty.getEmail());
    }

    public void logout(String idNumber, String userType) {
        if ("TA".equalsIgnoreCase(userType)) {
            taRepository.findByIdNumber(idNumber).ifPresent(ta -> {
                ta.setRefreshToken(null);
                taRepository.save(ta);
            });
        } else {
            facultyRepository.findByIdNumber(idNumber).ifPresent(f -> {
                f.setRefreshToken(null);
                facultyRepository.save(f);
            });
        }
    }

    public void changePassword(ChangePasswordRequest request) {
        if ("TA".equalsIgnoreCase(request.userType())) {
            TA ta = taRepository.findByIdNumber(request.idNumber())
                    .orElseThrow(() -> new UnauthorizedException("User not found"));
            if (!passwordEncoder.matches(request.oldPassword(), ta.getPassword())) {
                throw new UnauthorizedException("Old password is incorrect");
            }
            ta.setPassword(passwordEncoder.encode(request.newPassword()));
            ta.setUpdatedAt(Instant.now());
            taRepository.save(ta);
        } else {
            Faculty faculty = facultyRepository.findByIdNumber(request.idNumber())
                    .orElseThrow(() -> new UnauthorizedException("User not found"));
            if (!passwordEncoder.matches(request.oldPassword(), faculty.getPassword())) {
                throw new UnauthorizedException("Old password is incorrect");
            }
            faculty.setPassword(passwordEncoder.encode(request.newPassword()));
            faculty.setUpdatedAt(Instant.now());
            facultyRepository.save(faculty);
        }
    }
}
