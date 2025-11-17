package com.noteapp.services.impl;

import com.noteapp.DTOs.NoteDto;
import com.noteapp.entities.Note;
import com.noteapp.repository.NoteRepository;
import com.noteapp.services.NoteService;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.modelmapper.spi.MatchingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteServiceImpl implements NoteService {
    @Autowired
    ModelMapper modelMapper;

    @Autowired
    NoteRepository noteRepository;

    public NoteDto convertToDTO( Note note){
    modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.LOOSE);
    NoteDto noteDto=modelMapper.map(note, NoteDto.class);
    return noteDto;
    }

    public Note convertToEntity(NoteDto noteDto){
        Note note= new Note();
        note= modelMapper.map(noteDto, Note.class);
        return note;
    }


}
