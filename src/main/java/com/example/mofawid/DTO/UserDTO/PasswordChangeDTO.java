package com.example.mofawid.DTO.UserDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// a user changes their own password: they must give the current one
@Data
public class PasswordChangeDTO {

    @NotBlank
    private String currentPassword;

    @NotBlank
    @Size(min = 8, message = "The new password must have at least 8 characters")
    private String newPassword;
}
