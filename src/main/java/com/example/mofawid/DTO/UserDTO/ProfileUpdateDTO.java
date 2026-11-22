package com.example.mofawid.DTO.UserDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// what a user can change in their own profile
// (username, role and active stay with the admin)
@Data
public class ProfileUpdateDTO {

    @NotBlank
    @Email
    private String email;

    private String nom;

    private String prenom;

    private String phone;
}
