package com.noteapp.DTOs;

import com.noteapp.entities.Note;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NoteDto {
    private Long id;
    private Long ownerId;
    private String title;
    private String contentMd;
    private Note.Visibility visibility;
    private Instant createdAt;
    private Instant updatedAt;
    private List<String> tagslist;
}
