package com.noteapp.repository;

import com.noteapp.entities.PublicLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PublicLinkRepository extends JpaRepository<PublicLink,Long> {
    Optional<PublicLink> findByUrlToken(String urlToken);
    Optional<PublicLink> findByNoteId(Long noteId);
    void deleteByUrlToken(String urlToken);


}
