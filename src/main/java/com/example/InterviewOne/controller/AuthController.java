package com.example.InterviewOne.controller;

import com.example.InterviewOne.data.AuthResponse;
import com.example.InterviewOne.data.LoginRequest;
import com.example.InterviewOne.data.MessageResponse;
import com.example.InterviewOne.data.RegisterRequest;
import com.example.InterviewOne.data.SendOtpRequest;
import com.example.InterviewOne.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/send-otp/register")
    public ResponseEntity<MessageResponse> sendRegisterOtp(@Valid @RequestBody SendOtpRequest request) {
        authService.sendRegisterOtp(request.getEmail());
        return ResponseEntity.ok(new MessageResponse("OTP sent to " + request.getEmail()));
    }

    @PostMapping("/send-otp/login")
    public ResponseEntity<MessageResponse> sendLoginOtp(@Valid @RequestBody SendOtpRequest request) {
        authService.sendLoginOtp(request.getEmail());
        return ResponseEntity.ok(new MessageResponse("OTP sent to " + request.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }
}