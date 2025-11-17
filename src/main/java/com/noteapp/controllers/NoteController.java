package com.noteapp.controllers;


import com.noteapp.entities.Note;
import com.noteapp.services.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/notes")
public class NoteController {
    @Autowired
    NoteService noteService;
    @GetMapping("/all")
    public String test (){
        return  "oK";
    }

}
