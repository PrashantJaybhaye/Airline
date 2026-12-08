package com.airline.management.controller;

import com.airline.management.constant.Constant;
import com.airline.management.dto.LookupResultDto;
import com.airline.management.pojo.res.ApiResponsePojo;
import com.airline.management.pojo.res.LookupResponsePojo;
import com.airline.management.service.interfaces.LookupService;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller demonstrating Spring Dependency Injection & Lookup (@Lookup / ApplicationContext / ObjectProvider).
 */
@RestController
@RequestMapping(Constant.API_BASE + "/lookup")
public class LookupController {

    private final LookupService lookupService;
    private final ModelMapper modelMapper;

    public LookupController(LookupService lookupService, ModelMapper modelMapper) {
        this.lookupService = lookupService;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponsePojo<LookupResponsePojo>> lookupRecord(
            @RequestParam String type,
            @RequestParam String key) {
        LookupResultDto dto = lookupService.lookupRecord(type, key);
        LookupResponsePojo response = modelMapper.map(dto, LookupResponsePojo.class);
        return ResponseEntity.ok(ApiResponsePojo.ok("Lookup completed", response));
    }

    @GetMapping("/prototype-demo")
    public ResponseEntity<ApiResponsePojo<LookupResponsePojo>> inspectPrototypeLookup() {
        LookupResultDto dto = lookupService.inspectPrototypeLookup();
        LookupResponsePojo response = modelMapper.map(dto, LookupResponsePojo.class);
        return ResponseEntity.ok(ApiResponsePojo.ok("Prototype lookup executed", response));
    }
}
