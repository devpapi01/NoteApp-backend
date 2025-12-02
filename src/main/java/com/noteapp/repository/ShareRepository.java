package com.noteapp.repository;

import com.noteapp.entities.Share;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShareRepository extends JpaRepository<Share,Long> {
    List<Share> findByNoteId(Long NoteId);
    Optional<Share>findByNoteIdAndSharedWithUserId(Long noteId,Long ShareUserId);

    List<Share> findAllBySharedWithUserId(Long sharedWithUserId);

    boolean existsByNoteIdAndSharedWithUserId(Long noteId, Long ShareUserId);

    @Transactional
    void deleteByNoteId(Long noteId);
}
