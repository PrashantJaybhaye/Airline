package com.airline.management.controller;

import com.airline.management.constant.Constant;
import com.airline.management.dto.LoginDto;
import com.airline.management.pojo.req.LoginRequestPojo;
import com.airline.management.pojo.res.ApiResponsePojo;
import com.airline.management.pojo.res.LoginResponsePojo;
import com.airline.management.service.interfaces.AuthService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for user login authentication.
 */
@RestController
@RequestMapping(Constant.API_BASE + "/auth")
public class AuthController {

    private final AuthService authService;
    private final ModelMapper modelMapper;

    public AuthController(AuthService authService, ModelMapper modelMapper) {
        this.authService = authService;
        this.modelMapper = modelMapper;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponsePojo<LoginResponsePojo>> login(
            @Valid @RequestBody LoginRequestPojo request) {
        LoginDto requestDto = modelMapper.map(request, LoginDto.class);
        LoginDto resultDto = authService.login(requestDto);
        LoginResponsePojo response = modelMapper.map(resultDto, LoginResponsePojo.class);
        return ResponseEntity.ok(ApiResponsePojo.ok("Login successful", response));
    }
}
