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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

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


    public NoteDto convertToDTO(Note note) {
        NoteDto dto = new NoteDto();
        dto.setId(note.getId());
        dto.setOwnerId(note.getOwnerId());
        dto.setTitle(note.getTitle());
        dto.setContentMd(note.getContentMd());
        dto.setVisibility(note.getVisibility());
        dto.setCreatedAt(note.getCreatedAt());
        dto.setUpdatedAt(note.getUpdatedAt());


        if (note.getTagslist() != null) {
            List<String> tagLabels = note.getTagslist().stream()
                    .map(Tag::getLabel)
                    .collect(Collectors.toList());
            dto.setTagslist(tagLabels);
        } else {
            dto.setTagslist(new ArrayList<>());
        }

        return dto;
    }

    public PublicLinkDto publicLinkDto(PublicLink publicLink) {
        PublicLinkDto dto = new PublicLinkDto();
        dto.setId(publicLink.getId());
        dto.setNoteId(publicLink.getNoteId());
        dto.setUrlToken(publicLink.getUrlToken());
        dto.setPublicUrl("/p/" + publicLink.getUrlToken());
        dto.setExpiresAt(publicLink.getExpiresAt());

        return dto;
    }

    public Note convertToEntity(NoteDto noteDto) {
        Note note = new Note();
        note = modelMapper.map(noteDto, Note.class);
        return note;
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
        Pageable pageable = PageRequest.of(page, size);
        Note.Visibility visibility1 = visibility != null ? Note.Visibility.valueOf(visibility) : null;
        Page<Note> notes = noteRepository.findByOwnerWithFilters(userId, query, visibility1, tag, pageable);

        return notes.map(this::convertToDTO);
    }

    @Override
    public NoteDto getNote(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId).
                orElseThrow(() -> new ResourceNotFoundException("Note introuvable"));
        if (!canAccessNote(note, userId)) {
            throw new ForbiddenException("Acces non autorise");
        }

        return convertToDTO(note);
    }

    @Override
    @Transactional
    public NoteDto createNote(NoteRequest request, Long userId) {
        Note note = new Note();
        note.setOwnerId(userId);
        note.setTitle(request.getTitle());
        note.setContentMd(request.getContentMd() != null ? request.getContentMd() : "");
        note.setVisibility(request.getVisibility() != null ? request.getVisibility() : Note.Visibility.PRIVATE);
        if (request.getTagslist() != null && !request.getTagslist().isEmpty()) {
            List<Tag> tagList = getOrCreateTags(request.getTagslist());
            note.setTagslist(tagList);
        }
        try {
            note = noteRepository.save(note);
            return convertToDTO(note);

        } catch (DataIntegrityViolationException ex) {
            String rootCauseMessage = ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage();

            if (rootCauseMessage != null && rootCauseMessage.contains("too long")) {

                throw new IllegalArgumentException(
                        "Contenu trop long"
                );
            }


            throw ex;
        }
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
            if (note.getVisibility() == Note.Visibility.PUBLIC && (request.getVisibility() == Note.Visibility.PRIVATE || request.getVisibility() == Note.Visibility.SHARED)) {
                Optional<PublicLink> publicLinkOptional = publicLinkRepository.findByNoteId(noteId);
                publicLinkOptional.ifPresent(publicLinkRepository::delete);
            }

            if (note.getVisibility() == Note.Visibility.SHARED && (request.getVisibility() == Note.Visibility.PRIVATE || request.getVisibility() == Note.Visibility.PUBLIC)) {
                shareRepository.deleteByNoteId(noteId);


            }

            note.setVisibility(request.getVisibility());
        }


        if (request.getTagslist() != null) {
            List<Tag> newTags = getOrCreateTags(request.getTagslist());
            List<Tag> existingTags = note.getTagslist();
            existingTags.removeIf(tag -> !newTags.contains(tag));

            for (Tag t : newTags) {
                if (!existingTags.contains(t)) {
                    existingTags.add(t);
                }
            }
        }

        note.setUpdatedAt(Instant.now());
        try {
            note = noteRepository.save(note);
            return convertToDTO(note);

        } catch (DataIntegrityViolationException ex) {
            String rootCauseMessage = ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage();

            if (rootCauseMessage != null && rootCauseMessage.contains("too long")) {

                throw new IllegalArgumentException(
                        "Contenu trop long"
                );
            }


            throw ex;
        }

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
        Note note = noteRepository.findById(noteId).orElseThrow(() -> new ResourceNotFoundException("Note introuvable"));
        if (!note.getOwnerId().equals(ownerId)) {
            throw new ForbiddenException("Access denied");
        }
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable:" + request.getEmail()));

        if (shareRepository.existsByNoteIdAndSharedWithUserId(noteId, user.getId())) {
            throw new IllegalArgumentException("Note accessible a cet utilisateur");
        }
        Share share = new Share();
        share.setNoteId(noteId);
        share.setSharedWithUserId(user.getId());
        share.setPermission(Share.Permission.READ);
        shareRepository.save(share);
        if (note.getVisibility() == Note.Visibility.PRIVATE || note.getVisibility() == Note.Visibility.PUBLIC) {
            note.setVisibility(Note.Visibility.SHARED);
            noteRepository.save(note);
        }

    }

    @Override
    public List<NoteDto> getSharedNotesForUser(Long userId) {
        List<Share> shares = shareRepository.findAllBySharedWithUserId(userId);

        if (shares.isEmpty()) {
            return Collections.emptyList();
        }


        List<Long> noteIds = shares.stream()
                .map(Share::getNoteId)
                .distinct()
                .collect(Collectors.toList());


        List<Note> sharedNotes = noteRepository.findAllById(noteIds);


        return sharedNotes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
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
        if (publicLinkRepository.findByNoteId(noteId).isPresent()) {
            throw new IllegalArgumentException("Lien existant");
        }
        PublicLink publicLink = new PublicLink();
        publicLink.setNoteId(noteId);
        publicLink.setUrlToken(generateUrlToken());
        publicLink.setExpiresAt(Instant.now().plus(2, ChronoUnit.DAYS));

        publicLink = publicLinkRepository.save(publicLink);
        if (note.getVisibility() != Note.Visibility.PUBLIC) {
            note.setVisibility(Note.Visibility.PUBLIC);
//            noteRepository.save(note);
        }
        return publicLinkDto(publicLink);
    }

    @Override
    public void deletePublicLink(Long linkId, Long ownerId) {
        PublicLink publicLink = publicLinkRepository.findById(linkId).orElseThrow(
                () -> new ResourceNotFoundException("Lien introuvable")

        );
        Note note = noteRepository.findById(publicLink.getNoteId()).orElseThrow(
                () -> new ResourceNotFoundException("Note introuvable")
        );
        if (!note.getOwnerId().equals(ownerId)) {
            throw new ForbiddenException("Acces interdit");
        }
        publicLinkRepository.delete(publicLink);
    }

    @Override
    public NoteDto getNoteByPublicLink(String token) {
        PublicLink publicLink = publicLinkRepository.findByUrlToken(token).orElseThrow(
                () -> new ResourceNotFoundException("Lien introuvable")

        );
        if (publicLink.getExpiresAt() != null && publicLink.getExpiresAt().isBefore(Instant.now())) {
            throw new ResourceNotFoundException("Lien expiré");
        }

        Note note = noteRepository.findById(publicLink.getNoteId()).orElseThrow(
                () -> new ResourceNotFoundException("Note introuvable")
        );

        return convertToDTO(note);
    }

    @Override
    public List<String> allpl() {
        return publicLinkRepository.findAllUrlTokens();
    }

    public String generateUrlToken() {

        final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        final int TOKEN_LENGTH = 9;
        SecureRandom random = new SecureRandom();


        return random.ints(TOKEN_LENGTH, 0, ALPHANUMERIC.length())
                .mapToObj(ALPHANUMERIC::charAt)
                .map(String::valueOf)
                .collect(Collectors.joining());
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
