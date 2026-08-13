package com.vanbora.api.modules.auth.service;

import com.vanbora.api.modules.auth.dto.AuthResponse;
import com.vanbora.api.modules.auth.dto.ChangePasswordRequest;
import com.vanbora.api.modules.auth.dto.ConsentStatusResponse;
import com.vanbora.api.modules.auth.dto.LoginRequest;
import com.vanbora.api.modules.auth.dto.RegisterGuardianRequest;

/**
 * Casos de uso de autenticação e cadastro (abstração para inversão de dependência).
 * O cadastro de transportador não existe aqui — vive na vanbora-transportador-api.
 */
public interface AuthService {

    AuthResponse registerGuardian(RegisterGuardianRequest request);

    AuthResponse login(LoginRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    /** Situação atual do consentimento (LGPD) do usuário. */
    ConsentStatusResponse getConsentStatus(Long userId);

    /** Revoga o consentimento vigente (LGPD, art. 8º §5º) e registra a data/hora. */
    ConsentStatusResponse revokeConsent(Long userId);
}
