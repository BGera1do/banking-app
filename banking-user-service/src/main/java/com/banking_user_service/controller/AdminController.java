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
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final UserService userService;

    @PostMapping("/bankers")
    public ResponseEntity<ApiResponse<UserResponse>> createBanker(@Valid @RequestBody CreateUserRequest request) {
        log.info("Create banker request: {}", request.getUsername());
        UserResponse banker = userService.createBanker(request);
        return ResponseEntity.ok(ApiResponse.success("Banker created successfully", banker));
    }

    @GetMapping("/bankers")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllBankers() {
        log.info("Get all bankers request");
        List<UserResponse> bankers = userService.getAllBankers();
        return ResponseEntity.ok(ApiResponse.success(bankers));
    }

    @GetMapping("/bankers/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getBankerById(@PathVariable Long id) {
        log.info("Get banker by id request: {}", id);
        UserResponse banker = userService.getBankerById(id);
        return ResponseEntity.ok(ApiResponse.success(banker));
    }

    @PutMapping("/bankers/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateBanker(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("Update banker request: {}", id);
        UserResponse banker = userService.updateBanker(id, request);
        return ResponseEntity.ok(ApiResponse.success("Banker updated successfully", banker));
    }

    @DeleteMapping("/bankers/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBanker(@PathVariable Long id) {
        log.info("Delete banker request: {}", id);
        userService.deleteBanker(id);
        return ResponseEntity.ok(ApiResponse.success("Banker deleted successfully", null));
    }
}
