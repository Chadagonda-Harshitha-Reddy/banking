package com.transactionservice.transactionservice.clients;

import com.transactionservice.transactionservice.dto.VerifyPasswordRequest;
import com.transactionservice.transactionservice.dto.VerifyPasswordResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class AuthClient {

    private final RestTemplate restTemplate;

    @Value("${auth.service.base-url}")
    private String authBaseUrl;

    public AuthClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void verifyOrThrow(Long userid, String password) {
        if (userid == null || password == null || password.isBlank()) {
            throw new RuntimeException("Password is required to proceed");
        }

        String url = authBaseUrl + "/auth/verify-password";

        ResponseEntity<VerifyPasswordResponse> res =
                restTemplate.postForEntity(url,
                        new VerifyPasswordRequest(userid, password),
                        VerifyPasswordResponse.class);

        VerifyPasswordResponse body = res.getBody();
        if (body == null || !body.isValid()) {
            throw new RuntimeException("Invalid password");
        }
    }
}