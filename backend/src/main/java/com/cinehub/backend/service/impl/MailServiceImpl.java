package com.cinehub.backend.service.impl;

import com.cinehub.backend.exception.BadRequestException;
import com.cinehub.backend.model.User;
import com.cinehub.backend.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${app.mail.mock-mode:true}")
    private boolean mockMode;

    @Value("${spring.mail.username:no-reply@cinehub.local}")
    private String fromAddress;

    @Override
    public void sendRegistrationOtp(User user, String otp) {
        if (mockMode) {
            log.info("Mock OTP for {} is {}", user.getEmail(), otp);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(user.getEmail());
        message.setSubject("CineHub account verification OTP");
        message.setText("""
                Welcome to CineHub!

                Use the OTP below to verify your account:
                %s

                This code expires in 10 minutes.
                """.formatted(otp));

        try {
            javaMailSender.send(message);
        } catch (MailException exception) {
            log.error("Failed to send registration OTP", exception);
            throw new BadRequestException("Unable to send OTP email right now");
        }
    }
}

