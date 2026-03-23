package com.company.recruitment.service;

import com.company.recruitment.dto.AuthRequest;
import com.company.recruitment.dto.AuthResponse;
import com.company.recruitment.dto.ForgotPasswordRequest;
import com.company.recruitment.dto.RefreshTokenRequest;
import com.company.recruitment.dto.RegisterRequest;
import com.company.recruitment.dto.ResetPasswordRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(AuthRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    void verifyEmail(String token);
}
