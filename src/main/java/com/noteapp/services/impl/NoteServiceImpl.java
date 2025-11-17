package com.noteapp.services.impl;

import com.noteapp.entities.Note;
import com.noteapp.repository.NoteRepository;
import com.noteapp.services.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteServiceImpl implements NoteService {
    @Autowired
    NoteRepository noteRepository;


}
