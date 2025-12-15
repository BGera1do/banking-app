package com.banking_transaction_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Slf4j
public class CardController {

    private final CardService cardService;

    @PostMapping("/request/debit")
    public ResponseEntity<ApiResponse<CardRequestResponse>> requestDebitCard(
            @Valid @RequestBody DebitCardRequest request) {
        log.info("Request for new debit card");
        CardRequestResponse response = cardService.requestDebitCard(request);
        return ResponseEntity.ok(ApiResponse.success("Debit card created successfully", response));
    }

    @PostMapping("/request/credit")
    public ResponseEntity<ApiResponse<CardRequestResponse>> requestCreditCard(
            @Valid @RequestBody CreditCardRequest request) {
        log.info("Request for new credit card");
        CardRequestResponse response = cardService.requestCreditCard(request);
        String message = response.getStatus().name().equals("REJECTED") 
                ? "Credit card request rejected due to low salary" 
                : "Credit card request submitted for approval";
        return ResponseEntity.ok(ApiResponse.success(message, response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CardResponse>>> getMyCards() {
        log.info("Get my cards request");
        List<CardResponse> cards = cardService.getMyCards();
        return ResponseEntity.ok(ApiResponse.success(cards));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CardResponse>> getCardById(@PathVariable Long id) {
        log.info("Get card by id: {}", id);
        CardResponse card = cardService.getCardById(id);
        return ResponseEntity.ok(ApiResponse.success(card));
    }
}
