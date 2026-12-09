
package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.util.AppClock;
import com.example.road_complaint_cms.dto.request.LoginRequest;
import com.example.road_complaint_cms.dto.response.LoginResponse;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.iservice.IAuthService;
import com.example.road_complaint_cms.iservice.IJwtService;
import com.example.road_complaint_cms.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final IJwtService jwtService;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User systemUser = userDetails.getSystemUser();

        String accessToken = jwtService.generateToken(userDetails);

        LoginResponse response = new LoginResponse();

        response.setAccessToken(accessToken);
        response.setTokenType("Bearer");
        response.setExpiresIn(expirationMs / 1000);

        response.setUserId(systemUser.getId());
        response.setFullName(systemUser.getFullName());
        response.setEmail(systemUser.getEmail());
        response.setRoleName(systemUser.getRole().getName());
        response.setOfficerType(
                systemUser.getOfficerType() != null
                        ? systemUser.getOfficerType().name()
                        : null
        );
        response.setSuperAdmin(systemUser.isSuperAdmin());

        systemUser.setLastLoginAt(AppClock.nowUtc());

        return response;
    }
}
