package com.noteapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Table(name = "PublicLink")
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long noteId;
    @Column(nullable = false)
    private String urlToken;
    @Column(nullable = false)
    private Instant expiresAt;
}
