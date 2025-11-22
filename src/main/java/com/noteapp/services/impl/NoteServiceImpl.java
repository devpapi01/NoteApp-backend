package com.noteapp.services.impl;

import com.noteapp.DTOs.NoteDto;
import com.noteapp.DTOs.NoteRequest;
import com.noteapp.DTOs.PublicLinkDto;
import com.noteapp.DTOs.ShareRequest;
import com.noteapp.entities.*;
import com.noteapp.exceptions.ForbiddenException;
import com.noteapp.exceptions.ResourceNotFoundException;
import com.noteapp.repository.*;
import com.noteapp.services.NoteService;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class NoteServiceImpl implements NoteService {
    @Autowired
    ModelMapper modelMapper;

    @Autowired
    NoteRepository noteRepository;

    @Autowired
    TagRepository tagRepository;

    @Autowired
    ShareRepository shareRepository;

    @Autowired
    PublicLinkRepository publicLinkRepository;

    @Autowired
    UserRepository userRepository;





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

    public PublicLinkDto publicLinkDto(PublicLink publicLink){
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.LOOSE);
        PublicLinkDto publicLinkDto= modelMapper.map(publicLink, PublicLinkDto.class);
        publicLinkDto.setPublicUrl("/p/" + publicLink.getUrlToken());

        return publicLinkDto;

    }

    private boolean canAccessNote(Note note, Long userId) {
        if (note.getOwnerId().equals(userId)) {
            return true;
        }

        if (note.getVisibility() == Note.Visibility.PUBLIC) {
            return true;
        }

        return shareRepository.existsByNoteIdAndSharedWithUserId(note.getId(), userId);
    }


    @Override
    public Page<NoteDto> getNotes(Long userId, String query, String tag, String visibility, int page, int size) {
        Pageable pageable= PageRequest.of(page, size);
        Note.Visibility visibility1= visibility!= null ? Note.Visibility.valueOf(visibility): null;
        Page<Note> notes = noteRepository.findByOwnerWithFilters(userId,query,visibility1, tag, pageable);

        return notes.map(this::convertToDTO);
    }

    @Override
    public NoteDto getNote(Long noteId, Long userId) {
        Note note= noteRepository.findById(noteId).
                orElseThrow(()-> new ResourceNotFoundException("Note introuvable"));
        if (!canAccessNote(note,userId)){
            throw new ForbiddenException("Acces non autorise");
        }

        return convertToDTO(note);
    }

    @Override
    @Transactional
    public NoteDto createNote(NoteRequest request,Long userId) {
        Note note = new Note();
        note.setOwnerId(userId);
        note.setTitle(request.getTitle());
        note.setContentMd(request.getContentMd() != null ? request.getContentMd() : "");
        note.setVisibility(request.getVisibility()!=null ? request.getVisibility(): Note.Visibility.PRIVATE);
        if (request.getTagsList()!=null && !request.getTagsList().isEmpty()){
            List<Tag> tagList = getOrCreateTags(request.getTagsList());
            note.setTagslist(tagList);
        }
        note=noteRepository.save(note);
        return convertToDTO(note);
    }

    @Override
    @Transactional
    public NoteDto updateNote(Long noteId, NoteRequest request, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note introuvable"));
        if (!note.getOwnerId().equals(userId)) {
            throw new ForbiddenException("Acces non autorise");
        }
        note.setTitle(request.getTitle());
        note.setContentMd(request.getContentMd() != null ? request.getContentMd() : "");

        if (request.getVisibility() != null) {
            note.setVisibility(request.getVisibility());
        }

        if (request.getTagsList() != null) {
            List<Tag> tagList = getOrCreateTags(request.getTagsList());
            note.setTagslist(tagList);
        }
        note.setUpdatedAt(Instant.now());

        note = noteRepository.save(note);
        return convertToDTO(note);
    }

    @Override
    @Transactional
    public void deleteNote(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note introuvable"));
        if (!note.getOwnerId().equals(userId)) {
            throw new ForbiddenException("Acces non autorise");
        }
        noteRepository.delete(note);

    }

    @Override
    @Transactional
    public void ShareWithUser(Long noteId, ShareRequest request, Long ownerId) {
        Note note = noteRepository.findById(noteId).orElseThrow(()-> new ResourceNotFoundException("Note introuvable"));
        if (!note.getOwnerId().equals(ownerId)) {
            throw new ForbiddenException("Access denied");
        }
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable:" + request.getEmail()));

        if (shareRepository.existsByNoteIdAndSharedWithUserId(noteId, user.getId())) {
            throw new IllegalArgumentException("Note accessible a cet utilisateur");
        }
        Share share= new Share();
        share.setNoteId(noteId);
        share.setSharedWithUserId(user.getId());
        share.setPermission(Share.Permission.READ);
        shareRepository.save(share);
        if (note.getVisibility()== Note.Visibility.PRIVATE){
            note.setVisibility(Note.Visibility.SHARED);
            noteRepository.save(note);
        }

    }

    @Transactional
    public void deleteShare(Long shareId, Long ownerId) {
        Share share = shareRepository.findById(shareId)
                .orElseThrow(() -> new ResourceNotFoundException("Share introuvable"));

        Note note = noteRepository.findById(share.getNoteId())
                .orElseThrow(() -> new ResourceNotFoundException("Note introuvable"));

        if (!note.getOwnerId().equals(ownerId)) {
            throw new ForbiddenException("Acces non autorisé");
        }

        shareRepository.delete(share);
    }

    @Override
    @Transactional
    public PublicLinkDto createPublicLink(Long noteId, Long ownerId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note introuvable"));
        if (!note.getOwnerId().equals(ownerId)) {
            throw new ForbiddenException("Acces non autorise");
        }
        if(publicLinkRepository.findByNoteId(noteId).isPresent()){
            throw new IllegalArgumentException("Lien existant");
        }
        PublicLink publicLink =new PublicLink();
        publicLink.setNoteId(noteId);
        publicLink.setUrlToken(generateUrlToken());
        publicLink= publicLinkRepository.save(publicLink);
        if (note.getVisibility()!= Note.Visibility.PUBLIC){
            note.setVisibility(Note.Visibility.PUBLIC);
            noteRepository.save(note);
        }
        return publicLinkDto(publicLink);
    }

    @Override
    public void deletePublicLink(Long linkId, Long ownerId) {
        PublicLink publicLink= publicLinkRepository.findById(linkId).orElseThrow(
                ()->new ResourceNotFoundException("Lien introuvable")

        );
        Note note= noteRepository.findById(publicLink.getNoteId()).orElseThrow(
                ()->new ResourceNotFoundException("Note introuvable")
        );
        if(!note.getOwnerId().equals(ownerId)){
            throw new ForbiddenException("Acces interdit");
        }
        publicLinkRepository.delete(publicLink);
    }

    @Override
    public NoteDto getNoteByPublicLink(String token) {
        PublicLink publicLink = publicLinkRepository.findByUrlToken(token).orElseThrow(
                ()-> new ResourceNotFoundException("Lien introuvable")

        );
        if (publicLink.getExpiresAt()!=null && publicLink.getExpiresAt().isBefore(Instant.now())){
            throw new ResourceNotFoundException("Lien expiré");
        }

        Note note = noteRepository.findById(publicLink.getNoteId()).orElseThrow(
                ()-> new ResourceNotFoundException("Note introuvable")
        );

        return convertToDTO(note);
    }

    public String generateUrlToken(){
        Random random= new Random();
        Integer code= 100000+ random.nextInt(900000);
        return code.toString();
    }

    public List<Tag> getOrCreateTags(List<String> tagLabels) {
        List<Tag> tags = new ArrayList<>();
        for (String label : tagLabels) {
            Tag tag = tagRepository.findByLabel(label)
                    .orElseGet(() -> {
                        Tag newTag = new Tag();
                        newTag.setLabel(label);
                        return tagRepository.save(newTag);
                    });
            tags.add(tag);
        }
        return tags;
    }
}
