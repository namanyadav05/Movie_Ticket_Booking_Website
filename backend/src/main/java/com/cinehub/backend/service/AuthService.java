package com.cinehub.backend.service;

import com.cinehub.backend.dto.ApiMessageResponse;
import com.cinehub.backend.dto.auth.AuthResponse;
import com.cinehub.backend.dto.auth.LoginRequest;
import com.cinehub.backend.dto.auth.OtpVerificationRequest;
import com.cinehub.backend.dto.auth.RegisterRequest;
import com.cinehub.backend.dto.auth.ResendOtpRequest;

public interface AuthService {

    ApiMessageResponse register(RegisterRequest request);

    AuthResponse verifyOtp(OtpVerificationRequest request);

    ApiMessageResponse resendOtp(ResendOtpRequest request);

    AuthResponse login(LoginRequest request);
}

