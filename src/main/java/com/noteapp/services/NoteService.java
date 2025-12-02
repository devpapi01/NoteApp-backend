package com.noteapp.services;

import com.noteapp.DTOs.NoteDto;
import com.noteapp.DTOs.NoteRequest;
import com.noteapp.DTOs.PublicLinkDto;
import com.noteapp.DTOs.ShareRequest;
import com.noteapp.entities.Note;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;

import java.util.List;

public interface NoteService {
Page<NoteDto> getNotes(Long userId, String query, String tag,String visibility,int page, int size);
NoteDto getNote(Long noteId, Long userId);

NoteDto createNote(NoteRequest request, Long userId);
NoteDto updateNote(Long noteId, NoteRequest request, Long userId);

void deleteNote(Long noteId,Long userId);

void ShareWithUser(Long noteId, ShareRequest request, Long ownerId);
    List<NoteDto> getSharedNotesForUser(Long userId);

void deleteShare(Long shareId, Long ownerId);
PublicLinkDto createPublicLink(Long noteId, Long ownerId);
void deletePublicLink(Long linkId, Long ownerId);
NoteDto getNoteByPublicLink(String token);

List<String>allpl();

}
