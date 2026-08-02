package com.realestate.erp.service;

import com.realestate.erp.dto.auth.AuthTokenResponseDto;
import com.realestate.erp.dto.auth.CurrentUserResponseDto;
import com.realestate.erp.dto.auth.LoginRequestDto;
import com.realestate.erp.dto.auth.LogoutRequestDto;
import com.realestate.erp.dto.auth.RefreshTokenRequestDto;

public interface AuthService {

    AuthTokenResponseDto login(LoginRequestDto request, String ipAddress, String userAgent);

    AuthTokenResponseDto refresh(RefreshTokenRequestDto request, String ipAddress, String userAgent);

    void logout(LogoutRequestDto request);

    CurrentUserResponseDto me();
}
