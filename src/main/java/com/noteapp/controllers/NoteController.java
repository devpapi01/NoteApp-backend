package com.noteapp.controllers;


import com.noteapp.DTOs.NoteDto;
import com.noteapp.DTOs.NoteRequest;
import com.noteapp.DTOs.PublicLinkDto;
import com.noteapp.DTOs.ShareRequest;
import com.noteapp.services.NoteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/notes")
@CrossOrigin(origins = {"http://localhost", "http://localhost:4200"}, allowCredentials = "true")
public class NoteController {
    @Autowired
    NoteService noteService;
    @GetMapping("/all")
    public ResponseEntity<Page<NoteDto>> getNotes(@RequestParam(required = false) String query,
                                                  @RequestParam(required = false) String tag,
                                                  @RequestParam(required = false) String visibility,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  HttpServletRequest request){
        Long userId= (Long) request.getAttribute("userId");
        return ResponseEntity.ok(noteService.getNotes(userId,query,tag,visibility,page,size));

    }
    @GetMapping("/{id}")
    public ResponseEntity<NoteDto> getNoteById(@PathVariable("id")Long id, HttpServletRequest request){
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(noteService.getNote(id, userId));
    }

    @PostMapping("/create")
    public ResponseEntity<NoteDto> createNote(@Valid @RequestBody NoteRequest noteRequest, HttpServletRequest request){
        Long userId= (Long) request.getAttribute("userId");
        return ResponseEntity.ok(noteService.createNote(noteRequest,userId));
    }
    @PutMapping("/{id}")
    public ResponseEntity<NoteDto> updateNote(@PathVariable("id") Long id,@Valid @RequestBody NoteRequest noteRequest, HttpServletRequest request){
        Long userId= (Long) request.getAttribute("userId");
        return ResponseEntity.ok(noteService.updateNote(id,noteRequest,userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable("id") Long id, HttpServletRequest request){
        Long userId= (Long) request.getAttribute("userId");
        noteService.deleteNote(id,userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/share/user")
    public ResponseEntity<Void> shareWithUser(@PathVariable("id") Long id,

                                              @Valid @RequestBody ShareRequest shareRequest,
                                              HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        noteService.ShareWithUser(id, shareRequest, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/share/public")
    public ResponseEntity<PublicLinkDto> createPublicLink(@PathVariable("id") Long id,
                                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(noteService.createPublicLink(id, userId));
    }

    @DeleteMapping("/publiclinks/{id}")
    public ResponseEntity<Void> deletePublicLink(@PathVariable("id")Long id, HttpServletRequest request){
        Long userId= (Long) request.getAttribute("userId");
        noteService.deletePublicLink(id,userId);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/allpl")
    public ResponseEntity<List<String>>getAllpl(){
        return ResponseEntity.ok(noteService.allpl());
    }


    @GetMapping("/sharedwm")
    public ResponseEntity<List<NoteDto>> getSharedNotes(HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");

        List<NoteDto> notes = noteService.getSharedNotesForUser(userId);

        return ResponseEntity.ok(notes);
    }
    @DeleteMapping("/shares/{shareId}")
    public ResponseEntity<Void> deleteShare(@PathVariable("shareId") Long shareId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        noteService.deleteShare(shareId, userId);
        return ResponseEntity.noContent().build();
    }
}
