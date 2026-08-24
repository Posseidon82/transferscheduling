package com.ada.transferscheduling.integration;

import com.ada.transferscheduling.dto.request.LoginRequest;
import com.ada.transferscheduling.dto.request.ScheduleTransferRequest;
import com.ada.transferscheduling.dto.response.LoginResponse;
import com.ada.transferscheduling.dto.response.TransferResponse;
import com.ada.transferscheduling.entity.TransferStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TransferControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private String jwtToken;

    @BeforeEach
    void authenticate() {
        LoginRequest login = LoginRequest.builder()
                .username("admin")
                .password("admin123")
                .build();
        ResponseEntity<LoginResponse> loginResponse = restTemplate.postForEntity(
                "/api/auth/login", login, LoginResponse.class);
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        jwtToken = loginResponse.getBody().getToken();
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwtToken);
        return headers;
    }

    @Test
    void shouldScheduleTransferAndRetrieveIt() {
        // 1. Schedule
        ScheduleTransferRequest request = ScheduleTransferRequest.builder()
                .sourceAccount("11111-1")
                .destinationAccount("22222-2")
                .amount(new BigDecimal("300"))
                .transferDate(LocalDateTime.now().plusDays(5))
                .build();

        HttpEntity<ScheduleTransferRequest> entity = new HttpEntity<>(request, authHeaders());
        ResponseEntity<TransferResponse> scheduleResponse = restTemplate.postForEntity(
                "/api/transfers", entity, TransferResponse.class);
        assertThat(scheduleResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long id = scheduleResponse.getBody().getId();

        // 2. Get by id
        ResponseEntity<TransferResponse> getResponse = restTemplate.exchange(
                "/api/transfers/" + id,
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                TransferResponse.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().getSourceAccount()).isEqualTo("11111-1");
    }

    @Test
    void shouldReturnUnauthorizedWithoutToken() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/transfers", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void shouldCancelTransfer() {
        // Schedule a transfer for tomorrow
        ScheduleTransferRequest request = ScheduleTransferRequest.builder()
                .sourceAccount("11111-1")
                .destinationAccount("22222-2")
                .amount(new BigDecimal("100"))
                .transferDate(LocalDateTime.now().plusDays(1))
                .build();

        HttpEntity<ScheduleTransferRequest> entity = new HttpEntity<>(request, authHeaders());
        ResponseEntity<TransferResponse> scheduleResponse = restTemplate.postForEntity(
                "/api/transfers", entity, TransferResponse.class);
        Long id = scheduleResponse.getBody().getId();

        // Cancel
        ResponseEntity<TransferResponse> cancelResponse = restTemplate.exchange(
                "/api/transfers/" + id + "/cancel",
                HttpMethod.PATCH,
                new HttpEntity<>(authHeaders()),
                TransferResponse.class);
        assertThat(cancelResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cancelResponse.getBody().getStatus()).isEqualTo(TransferStatus.CANCELLED);
    }

    @Test
    void shouldFilterTransfersByDateRangeAndStatus() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<TransferResponse[]> response = restTemplate.exchange(
                "/api/transfers/filter?startDate=2026-08-10T00:00:00&endDate=2026-08-30T00:00:00&status=SCHEDULED",  // ← adicionar "/filter"
                HttpMethod.GET,
                entity,
                TransferResponse[].class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).allMatch(t -> t.getStatus() == TransferStatus.SCHEDULED);
    }
}