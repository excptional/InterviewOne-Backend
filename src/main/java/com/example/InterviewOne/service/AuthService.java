package com.example.InterviewOne.service;

import com.example.InterviewOne.data.AuthResponse;
import com.example.InterviewOne.data.LoginRequest;
import com.example.InterviewOne.data.RegisterRequest;
import com.example.InterviewOne.entity.User;
import com.example.InterviewOne.exception.DuplicateResourceException;
import com.example.InterviewOne.exception.InvalidRequestException;
import com.example.InterviewOne.exception.ResourceNotFoundException;
import com.example.InterviewOne.jwt.JwtUtils;
import com.example.InterviewOne.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    private final OTPService otpService;

    public void sendRegisterOtp(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already in use");
        }

        String otp = otpService.generateOTP(email);
        otpService.sendOtpMessage(email, "Verify your email – interview.one", otp);
    }

    public void sendLoginOtp(String email) {
        userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + email));

        String otp = otpService.generateOTP(email);
        otpService.sendOtpMessage(email, "Your login code – interview.one", otp);
    }

    public AuthResponse login(LoginRequest request) {
        validateOtp(request.getEmail(), request.getOtp());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        otpService.clearOTP(request.getEmail());

        String token = jwtUtils.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already in use");
        }

        validateOtp(request.getEmail(), request.getOtp());

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole("ROLE_USER");

        userRepository.save(user.getName(), user.getEmail(), user.getRole());
        var newId = userRepository.findByEmail(user.getEmail()).get().getId();
        user.setId(newId);

        otpService.clearOTP(request.getEmail());

        String token = jwtUtils.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    private void validateOtp(String email, String otp) {
        if (!otpService.validateOTP(email, otp)) {
            throw new InvalidRequestException("Invalid or expired OTP");
        }
    }
}