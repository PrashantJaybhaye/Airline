package com.airline.management;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.airline.management.config.ModelMapperConfig;
import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.controller.AuthController;
import com.airline.management.controller.BookingController;
import com.airline.management.controller.CustomerController;
import com.airline.management.dto.LoginDto;
import com.airline.management.dto.ReservationDto;
import com.airline.management.exception.AirlineException;
import com.airline.management.exception.GlobalExceptionHandler;
import com.airline.management.service.interfaces.AuthService;
import com.airline.management.service.interfaces.BookingService;
import com.airline.management.service.interfaces.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * WebMvc tests verifying controller endpoints, validation, ModelMapper, and GlobalExceptionHandler.
 */
@WebMvcTest({AuthController.class, CustomerController.class, BookingController.class})
@Import({ModelMapperConfig.class, GlobalExceptionHandler.class})
class ControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private BookingService bookingService;

    @Test
    void loginReturnsOkWhenCredentialsValid() throws Exception {
        LoginDto responseDto = new LoginDto();
        responseDto.setUsername("admin");
        responseDto.setAuthenticated(true);
        when(authService.login(any(LoginDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.authenticated").value(true));
    }

    @Test
    void addCustomerRejectsBlankFieldsWithValidationError() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"aadhar\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("REQ_400"))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.aadhar").exists());
    }

    @Test
    void getBookingByPnrReturnsMappedBooking() throws Exception {
        ReservationDto dto = new ReservationDto();
        dto.setPnr("PNR-68235");
        dto.setTicket("TIC-4607");
        dto.setName("Vinayak Koli");
        dto.setFlightCode("1003");
        when(bookingService.getReservationByPnr("PNR-68235")).thenReturn(dto);

        mockMvc.perform(get("/api/bookings/PNR-68235"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pnr").value("PNR-68235"))
                .andExpect(jsonPath("$.data.name").value("Vinayak Koli"));
    }

    @Test
    void getBookingByUnknownPnrReturns404ViaGlobalExceptionHandler() throws Exception {
        when(bookingService.getReservationByPnr("PNR-000"))
                .thenThrow(new AirlineException(ErrorCodeEnum.RESERVATION_NOT_FOUND, "Not found"));

        mockMvc.perform(get("/api/bookings/PNR-000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("RES_404"));
    }
}
