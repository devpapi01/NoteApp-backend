package com.noteapp.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AuthRequest {
    @NotBlank(message= "Email requis")
    @Email(message = "Email invalide")
    private String email;

    @NotBlank(message = "mot de passe requis")
    @Size(min = 6 )
    private String password;

}
