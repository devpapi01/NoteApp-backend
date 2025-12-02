package com.noteapp.DTOs;

import com.noteapp.entities.Note;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class NoteRequest {
    @NotBlank(message = "Titre requis")
    @Size(min =3, max=255, message = "Titre entre 3 et 255 caractères")
    private String title;

    @Size(max = 5000, message= "5000 caractères maximum")
    private String contentMd;
    private Note.Visibility visibility;
    private List<String> tagslist;
}
