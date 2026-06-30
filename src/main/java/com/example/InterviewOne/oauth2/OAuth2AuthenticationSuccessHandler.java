package com.example.InterviewOne.oauth2;

import com.example.InterviewOne.entity.User;
import com.example.InterviewOne.jwt.JwtUtils;
import com.example.InterviewOne.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    // Change this to your frontend URL in production
    private static final String REDIRECT_URI = "http://localhost:5173/oauth2/callback";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        // Determine provider from the registered client ID via request URI
        String requestURI = request.getRequestURI(); // e.g. /login/oauth2/code/google
        String provider = requestURI.contains("google") ? "google" : "linkedin";

        OAuth2UserInfo userInfo = new OAuth2UserInfo(attributes, provider);

        String email = userInfo.getEmail();
        String name = userInfo.getName();

        // Upsert user — create if not exists
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setRole("ROLE_USER");
            userRepository.save(newUser.getName(), newUser.getEmail(), newUser.getRole());
            var newId = userRepository.findByEmail(newUser.getEmail()).get().getId();
            newUser.setId(newId);
            return newUser;
        });

        String token = jwtUtils.generateToken(user);

        // Redirect to frontend with token as query param
        String redirectUrl = REDIRECT_URI + "?token=" + token
                + "&id=" + user.getId()
                + "&name=" + user.getName()
                + "&email=" + user.getEmail()
                + "&role=" + user.getRole();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}