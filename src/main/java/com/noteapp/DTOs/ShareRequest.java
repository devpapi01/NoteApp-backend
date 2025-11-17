package com.noteapp.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShareRequest {
    @NotBlank(message = "Email requis")
    @Email(message = "Email invalide")
    private String email;
}
