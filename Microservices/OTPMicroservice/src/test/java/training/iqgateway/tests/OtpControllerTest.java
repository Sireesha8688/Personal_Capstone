package training.iqgateway.tests;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import training.iqgateway.controller.OtpController;
import training.iqgateway.service.OtpService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OtpController.class)
public class OtpControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OtpService otpService;

    private ObjectMapper mapper;

    @BeforeEach
    void setup() {
        mapper = new ObjectMapper();
    }

    // Tests for /otp/send

    @Test
    void sendOtp_success() throws Exception {
        Map<String, String> request = Map.of(
            "userId", "user123",
            "phone", "9999999999"
        );

        // No exception expected from otpService
        mockMvc.perform(post("/otp/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("OTP sent successfully"));

        verify(otpService).generateAndSendOtp("user123", "9999999999");
    }

    @Test
    void sendOtp_missingUserId() throws Exception {
        Map<String, String> request = Map.of(
            "phone", "9999999999"
        );

        mockMvc.perform(post("/otp/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("userId and phone are required"));
    }

    @Test
    void sendOtp_missingPhone() throws Exception {
        Map<String, String> request = Map.of(
            "userId", "user123"
        );

        mockMvc.perform(post("/otp/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("userId and phone are required"));
    }

    @Test
    void sendOtp_emptyPhone() throws Exception {
        Map<String, String> request = Map.of(
            "userId", "user123",
            "phone", "  "
        );

        mockMvc.perform(post("/otp/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("userId and phone are required"));
    }

    @Test
    void sendOtp_serviceThrowsException() throws Exception {
        Map<String, String> request = Map.of(
            "userId", "user123",
            "phone", "9999999999"
        );

        doThrow(new RuntimeException("Service error")).when(otpService).generateAndSendOtp("user123", "9999999999");

        mockMvc.perform(post("/otp/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Failed to send OTP"));
    }

    // Tests for /otp/verify

    @Test
    void verifyOtp_success() throws Exception {
        Map<String, String> request = Map.of(
            "userId", "user123",
            "phone", "9999999999",
            "otp", "1234"
        );

        when(otpService.verifyOtp("user123", "9999999999", "1234")).thenReturn(true);

        mockMvc.perform(post("/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("OTP verified"));
    }

    @Test
    void verifyOtp_missingUserId() throws Exception {
        Map<String, String> request = Map.of(
            "phone", "9999999999",
            "otp", "1234"
        );

        mockMvc.perform(post("/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("userId, phone, and otp are required"));
    }

    @Test
    void verifyOtp_missingPhone() throws Exception {
        Map<String, String> request = Map.of(
            "userId", "user123",
            "otp", "1234"
        );

        mockMvc.perform(post("/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("userId, phone, and otp are required"));
    }

    @Test
    void verifyOtp_missingOtp() throws Exception {
        Map<String, String> request = Map.of(
            "userId", "user123",
            "phone", "9999999999"
        );

        mockMvc.perform(post("/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("userId, phone, and otp are required"));
    }

    @Test
    void verifyOtp_invalidOtp() throws Exception {
        Map<String, String> request = Map.of(
            "userId", "user123",
            "phone", "9999999999",
            "otp", "0000"
        );

        when(otpService.verifyOtp("user123", "9999999999", "0000")).thenReturn(false);

        mockMvc.perform(post("/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid or expired OTP"));
    }
}
