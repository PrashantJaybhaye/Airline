package com.airline.management.service.interfaces;

import com.airline.management.dto.LoginDto;

/**
 * Service interface for authentication operations.
 */
public interface AuthService {

    LoginDto login(LoginDto loginDto);
}
