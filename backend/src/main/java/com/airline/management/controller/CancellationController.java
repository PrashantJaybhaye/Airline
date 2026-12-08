package com.airline.management.controller;

import com.airline.management.constant.Constant;
import com.airline.management.dto.CancelDto;
import com.airline.management.pojo.req.CancelTicketRequestPojo;
import com.airline.management.pojo.res.ApiResponsePojo;
import com.airline.management.pojo.res.CancelResponsePojo;
import com.airline.management.service.interfaces.CancellationService;
import jakarta.validation.Valid;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for ticket cancellations and cancellation history.
 */
@RestController
@RequestMapping(Constant.API_BASE + "/cancellations")
public class CancellationController {

    private final CancellationService cancellationService;
    private final ModelMapper modelMapper;

    public CancellationController(CancellationService cancellationService, ModelMapper modelMapper) {
        this.cancellationService = cancellationService;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<ApiResponsePojo<CancelResponsePojo>> cancelTicket(
            @Valid @RequestBody CancelTicketRequestPojo request) {
        CancelDto cancelDto = cancellationService.cancelTicket(request.getPnr());
        CancelResponsePojo response = modelMapper.map(cancelDto, CancelResponsePojo.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponsePojo.ok("Ticket cancelled successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponsePojo<List<CancelResponsePojo>>> getAllCancellations() {
        List<CancelResponsePojo> cancellations = cancellationService.getAllCancellations().stream()
                .map(dto -> modelMapper.map(dto, CancelResponsePojo.class))
                .toList();
        return ResponseEntity.ok(ApiResponsePojo.ok("Cancellations fetched", cancellations));
    }
}
