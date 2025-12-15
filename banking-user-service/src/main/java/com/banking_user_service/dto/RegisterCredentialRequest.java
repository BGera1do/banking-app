package com.banking_user_service.dto;

import com.banking.common.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterCredentialRequest {
    private String username;
    private String password;
    private String email;
    private Role role;
    private Long userId;
}
