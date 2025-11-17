package com.noteapp.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PublicLinkDto {
    private Long id;
    private Long NoteId;
    private String urlToken;
    private String publicUrl;
    private Instant expiresAt;
    private Instant createdAt;

}
