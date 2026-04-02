package com.cinehub.backend.service.impl;

import com.cinehub.backend.dto.ApiMessageResponse;
import com.cinehub.backend.dto.auth.AuthResponse;
import com.cinehub.backend.dto.auth.LoginRequest;
import com.cinehub.backend.dto.auth.OtpVerificationRequest;
import com.cinehub.backend.dto.auth.RegisterRequest;
import com.cinehub.backend.dto.auth.ResendOtpRequest;
import com.cinehub.backend.exception.ConflictException;
import com.cinehub.backend.exception.ResourceNotFoundException;
import com.cinehub.backend.exception.UnauthorizedException;
import com.cinehub.backend.model.OtpToken;
import com.cinehub.backend.model.User;
import com.cinehub.backend.model.enums.OtpPurpose;
import com.cinehub.backend.model.enums.Role;
import com.cinehub.backend.repository.OtpTokenRepository;
import com.cinehub.backend.repository.UserRepository;
import com.cinehub.backend.security.JwtService;
import com.cinehub.backend.service.AuthService;
import com.cinehub.backend.service.EmailService;
import com.cinehub.backend.util.BookingCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final OtpTokenRepository otpTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;

    @Value("${app.auth.demo-login.enabled:false}")
    private boolean demoLoginEnabled;

    @Value("${app.auth.demo-login.email:}")
    private String demoLoginEmail;

    @Value("${app.auth.demo-login.password:}")
    private String demoLoginPassword;

    @Value("${app.auth.demo-login.first-name:Demo}")
    private String demoLoginFirstName;

    @Value("${app.auth.demo-login.last-name:Admin}")
    private String demoLoginLastName;

    @Override
    @Transactional
    public ApiMessageResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);

        if (user != null && user.isEmailVerified()) {
            throw new ConflictException("An account with this email already exists");
        }

        if (user == null) {
            user = User.builder()
                    .firstName(request.firstName().trim())
                    .lastName(blankToNull(request.lastName()))
                    .email(email)
                    .password(passwordEncoder.encode(request.password()))
                    .role(Role.ROLE_USER)
                    .enabled(false)
                    .emailVerified(false)
                    .build();
        } else {
            user.setFirstName(request.firstName().trim());
            user.setLastName(blankToNull(request.lastName()));
            user.setPassword(passwordEncoder.encode(request.password()));
            user.setRole(Role.ROLE_USER);
            user.setEnabled(false);
            user.setEmailVerified(false);
        }

        User savedUser = userRepository.save(user);
        issueFreshOtp(savedUser);
        return new ApiMessageResponse("Registration successful. Verify the OTP sent to your email.");
    }

    @Override
    @Transactional
    public AuthResponse verifyOtp(OtpVerificationRequest request) {
        User user = getUserByEmail(request.email());
        OtpToken otpToken = otpTokenRepository.findTopByUserAndPurposeOrderByCreatedAtDesc(user, OtpPurpose.REGISTRATION)
                .orElseThrow(() -> new ResourceNotFoundException("OTP not found. Please request a new one."));

        if (otpToken.getUsedAt() != null || otpToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("OTP has expired. Please request a new one.");
        }

        if (!otpToken.getCode().equals(request.otp())) {
            throw new UnauthorizedException("Invalid OTP");
        }

        otpToken.setUsedAt(LocalDateTime.now());
        user.setEmailVerified(true);
        user.setEnabled(true);

        otpTokenRepository.save(otpToken);
        userRepository.save(user);

        return toAuthResponse(user);
    }

    @Override
    @Transactional
    public ApiMessageResponse resendOtp(ResendOtpRequest request) {
        User user = getUserByEmail(request.email());
        if (user.isEmailVerified()) {
            throw new ConflictException("This account is already verified");
        }

        issueFreshOtp(user);
        return new ApiMessageResponse("A new OTP has been sent to your email.");
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        if (isDemoLoginRequest(email, request.password())) {
            return toAuthResponse(resolveDemoLoginUser(email));
        }

        User user = getUserByEmail(email);
        if (!user.isEnabled() || !user.isEmailVerified()) {
            throw new UnauthorizedException("Verify your email before logging in");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        return toAuthResponse(user);
    }

    private void issueFreshOtp(User user) {
        List<OtpToken> activeTokens = otpTokenRepository.findByUserAndPurposeAndUsedAtIsNull(user, OtpPurpose.REGISTRATION);
        LocalDateTime now = LocalDateTime.now();
        activeTokens.forEach(token -> token.setUsedAt(now));
        otpTokenRepository.saveAll(activeTokens);

        String otp = BookingCodeGenerator.otp();
        OtpToken token = OtpToken.builder()
                .user(user)
                .code(otp)
                .purpose(OtpPurpose.REGISTRATION)
                .expiresAt(now.plusMinutes(10))
                .build();
        otpTokenRepository.save(token);
        emailService.sendRegistrationOtp(user, otp);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    protected User resolveDemoLoginUser(String email) {
        User demoUser = userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> User.builder()
                        .email(email)
                        .build());

        demoUser.setFirstName(demoLoginFirstName.trim());
        demoUser.setLastName(blankToNull(demoLoginLastName));
        demoUser.setRole(Role.ROLE_ADMIN);
        demoUser.setEnabled(true);
        demoUser.setEmailVerified(true);
        if (demoUser.getPassword() == null || !passwordEncoder.matches(demoLoginPassword, demoUser.getPassword())) {
            demoUser.setPassword(passwordEncoder.encode(demoLoginPassword));
        }

        return userRepository.save(demoUser);
    }

    private boolean isDemoLoginRequest(String email, String password) {
        return demoLoginEnabled
                && email != null
                && demoLoginPassword != null
                && email.equalsIgnoreCase(normalizeEmail(demoLoginEmail))
                && demoLoginPassword.equals(password);
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole()
        );
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
