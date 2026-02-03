package com.noteapp.controllers;


import com.noteapp.DTOs.NoteDto;
import com.noteapp.services.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/p")
@CrossOrigin(origins = {"http://localhost", "http://localhost:4200"}, allowCredentials = "true")
public class PublicLinkController {
    @Autowired
    public NoteService noteService;

    @GetMapping("/{token}")
    public ResponseEntity<NoteDto>getNoteByPublicLink(@PathVariable("token") String token){
        return ResponseEntity.ok(noteService.getNoteByPublicLink(token));
    }
}
