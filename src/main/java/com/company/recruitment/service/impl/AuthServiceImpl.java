package com.company.recruitment.service.impl;

import com.company.recruitment.dto.AuthRequest;
import com.company.recruitment.dto.AuthResponse;
import com.company.recruitment.dto.ForgotPasswordRequest;
import com.company.recruitment.dto.RefreshTokenRequest;
import com.company.recruitment.dto.RegisterRequest;
import com.company.recruitment.dto.ResetPasswordRequest;
import com.company.recruitment.entity.CandidateProfile;
import com.company.recruitment.entity.RecruiterProfile;
import com.company.recruitment.entity.Role;
import com.company.recruitment.entity.User;
import com.company.recruitment.enums.ERole;
import com.company.recruitment.exception.BadRequestException;
import com.company.recruitment.exception.DuplicateResourceException;
import com.company.recruitment.exception.ResourceNotFoundException;
import com.company.recruitment.mapper.UserMapper;
import com.company.recruitment.repository.CandidateProfileRepository;
import com.company.recruitment.repository.RecruiterProfileRepository;
import com.company.recruitment.repository.RoleRepository;
import com.company.recruitment.repository.UserRepository;
import com.company.recruitment.security.CustomUserDetails;
import com.company.recruitment.security.JwtTokenProvider;
import com.company.recruitment.service.AuthService;
import com.company.recruitment.service.EmailService;
import com.company.recruitment.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final EmailService emailService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User with email " + request.getEmail() + " already exists");
        }

        ERole roleName = "RECRUITER".equalsIgnoreCase(request.getRole())
                ? ERole.ROLE_RECRUITER
                : ERole.ROLE_CANDIDATE;

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .active(true)
                .emailVerified(false)
                .roles(Set.of(role))
                .verificationToken(UUID.randomUUID().toString())
                .build();

        user = userRepository.save(user);

        if (roleName == ERole.ROLE_CANDIDATE) {
            CandidateProfile candidateProfile = CandidateProfile.builder()
                    .user(user)
                    .build();
            candidateProfileRepository.save(candidateProfile);
        } else if (roleName == ERole.ROLE_RECRUITER) {
            RecruiterProfile recruiterProfile = RecruiterProfile.builder()
                    .user(user)
                    .build();
            recruiterProfileRepository.save(recruiterProfile);
        }

        emailService.sendVerificationEmail(user.getEmail(), user.getVerificationToken());

        log.info("User registered successfully with email: {}", request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String tenantId = TenantContext.getCurrentTenant();
        String accessToken = jwtTokenProvider.generateAccessToken(userDetails, tenantId);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails, tenantId);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userMapper.toDto(user))
                .build();
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        log.info("Authenticating user with email: {}", request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String tenantId = TenantContext.getCurrentTenant();
        String accessToken = jwtTokenProvider.generateAccessToken(userDetails, tenantId);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails, tenantId);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        log.info("User authenticated successfully: {}", request.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userMapper.toDto(user))
                .build();
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        log.info("Refreshing token");

        String token = request.getRefreshToken();

        if (!jwtTokenProvider.validateToken(token)) {
            throw new BadRequestException("Invalid or expired refresh token");
        }

        String username = jwtTokenProvider.getUsernameFromToken(token);
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + username));

        CustomUserDetails userDetails = CustomUserDetails.build(user);
        String tenantId = jwtTokenProvider.getTenantIdFromToken(token);
        String newAccessToken = jwtTokenProvider.generateAccessToken(userDetails, tenantId);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userDetails, tenantId);

        log.info("Token refreshed successfully for user: {}", username);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .user(userMapper.toDto(user))
                .build();
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        log.info("Processing forgot password request for email: {}", request.getEmail());

        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            String resetToken = UUID.randomUUID().toString();
            user.setResetToken(resetToken);
            user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
            userRepository.save(user);

            emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
            log.info("Password reset email sent to: {}", request.getEmail());
        });
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        log.info("Processing password reset");

        User user = userRepository.findByResetToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid password reset token"));

        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Password reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        log.info("Password reset successfully for user: {}", user.getEmail());
    }

    @Override
    public void verifyEmail(String token) {
        log.info("Verifying email with token");

        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid verification token"));

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);

        log.info("Email verified successfully for user: {}", user.getEmail());
    }
}
