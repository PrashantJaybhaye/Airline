package com.airline.management.service.impl;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.LoginDto;
import com.airline.management.entity.LoginEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.LoginRepository;
import com.airline.management.service.interfaces.AuthService;
import com.airline.management.util.CommonUtil;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

/**
 * Service implementation for authenticating users against the existing `login` table.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final LoginRepository loginRepository;
    private final ModelMapper modelMapper;

    public AuthServiceImpl(LoginRepository loginRepository, ModelMapper modelMapper) {
        this.loginRepository = loginRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public LoginDto login(LoginDto loginDto) {
        String username = CommonUtil.safeTrim(loginDto.getUsername());
        String password = CommonUtil.safeTrim(loginDto.getPassword());

        LoginEntity entity = loginRepository.findByUsernameAndPassword(username, password)
                .orElseThrow(() -> new AirlineException(ErrorCodeEnum.INVALID_CREDENTIALS));

        LoginDto result = modelMapper.map(entity, LoginDto.class);
        result.setPassword(null);
        result.setAuthenticated(true);
        return result;
    }
}
