package com.cinehub.backend.service;

import com.cinehub.backend.model.User;

public interface EmailService {

    void sendRegistrationOtp(User user, String otp);
}

