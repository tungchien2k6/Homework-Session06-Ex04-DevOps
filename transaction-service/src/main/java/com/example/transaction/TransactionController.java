package com.example.transaction;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${ACCOUNT_SERVICE_URL:http://account-service:8080}")
    private String accountServiceUrl;

    @PostMapping("/transfer")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> request) {
        Long fromAccountId = Long.valueOf(request.get("fromAccountId").toString());
        String toAccountNumber = request.get("toAccountNumber").toString();
        BigDecimal amount = new BigDecimal(request.get("amount").toString());

        String url = accountServiceUrl + "/api/accounts/" + fromAccountId;

        try {
            ResponseEntity response = restTemplate.getForEntity(url, Map.class);
            Map<String, Object> sourceAccount = (Map<String, Object>) response.getBody();

            BigDecimal currentBalance = new BigDecimal(sourceAccount.get("balance").toString());
            if (currentBalance.compareTo(amount) < 0) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "FAILED",
                        "reason", "So du tai khoan nguon khong du",
                        "currentBalance", currentBalance
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "message", "Chuyen tien thanh cong",
                    "fromAccount", sourceAccount.get("accountNumber"),
                    "ownerName", sourceAccount.get("ownerName"),
                    "toAccount", toAccountNumber,
                    "amount", amount
            ));
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", "FAILED",
                    "reason", "Tai khoan nguon ID " + fromAccountId + " khong ton tai tren account-service"
            ));
        }
    }
}
