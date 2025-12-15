package com.banking_user_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking_user_service.dto.*;
import com.banking_user_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/banker")
@RequiredArgsConstructor
@Slf4j
public class BankerController {

    private final UserService userService;

    @PostMapping("/clients")
    public ResponseEntity<ApiResponse<UserResponse>> createClient(@Valid @RequestBody CreateUserRequest request) {
        log.info("Create client request: {}", request.getUsername());
        UserResponse client = userService.createClient(request);
        return ResponseEntity.ok(ApiResponse.success("Client created successfully", client));
    }

    @GetMapping("/clients")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getClients() {
        log.info("Get clients request");
        List<UserResponse> clients = userService.getClientsByBanker();
        return ResponseEntity.ok(ApiResponse.success(clients));
    }

    @GetMapping("/clients/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getClientById(@PathVariable Long id) {
        log.info("Get client by id request: {}", id);
        UserResponse client = userService.getClientById(id);
        return ResponseEntity.ok(ApiResponse.success(client));
    }

    @PutMapping("/clients/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("Update client request: {}", id);
        UserResponse client = userService.updateClient(id, request);
        return ResponseEntity.ok(ApiResponse.success("Client updated successfully", client));
    }

    @DeleteMapping("/clients/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteClient(@PathVariable Long id) {
        log.info("Delete client request: {}", id);
        userService.deleteClient(id);
        return ResponseEntity.ok(ApiResponse.success("Client deleted successfully", null));
    }
}
