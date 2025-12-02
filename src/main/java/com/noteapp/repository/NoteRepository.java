package com.noteapp.repository;

import com.noteapp.entities.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    Page<Note> findByOwnerIdOrderByUpdatedAtDesc(Long owner_id, Pageable pageable);

    @Query("SELECT DISTINCT n FROM Note n " +
            "LEFT JOIN n.tagslist t " +
            "WHERE n.ownerId = :ownerId " +
            "AND (:query IS NULL OR :query = '' OR " +
            "     LOWER(n.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "     LOWER(n.contentMd) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND (:visibility IS NULL OR n.visibility = :visibility) " +
            "AND (:tag IS NULL OR :tag = '' OR t.label = :tag) " +
            "ORDER BY n.updatedAt DESC")
    Page<Note> findByOwnerWithFilters(
            @Param("ownerId") Long ownerId,
            @Param("query") String query,
            @Param("visibility") Note.Visibility visibility,
            @Param("tag") String tag,
            Pageable pageable
    );


}
