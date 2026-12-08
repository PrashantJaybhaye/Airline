package com.airline.management.controller;

import com.airline.management.constant.Constant;
import com.airline.management.dto.DashboardSummaryDto;
import com.airline.management.pojo.res.ApiResponsePojo;
import com.airline.management.pojo.res.DashboardSummaryResponsePojo;
import com.airline.management.service.interfaces.DashboardService;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller providing summary metrics for the dashboard home page.
 */
@RestController
@RequestMapping(Constant.API_BASE + "/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final ModelMapper modelMapper;

    public DashboardController(DashboardService dashboardService, ModelMapper modelMapper) {
        this.dashboardService = dashboardService;
        this.modelMapper = modelMapper;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponsePojo<DashboardSummaryResponsePojo>> getSummary() {
        DashboardSummaryDto dto = dashboardService.getSummary();
        DashboardSummaryResponsePojo response = modelMapper.map(dto, DashboardSummaryResponsePojo.class);
        return ResponseEntity.ok(ApiResponsePojo.ok("Dashboard summary fetched", response));
    }
}
