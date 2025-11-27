package com.vera.notesservice.repository;

import com.vera.notesservice.entities.Note;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Integer> {
    List<Note> findByUserIdOrderByUpdatedAtDesc(String userId);
    Optional<Note> findByIdAndUserId(Long id, String userId);
    void deleteByIdAndUserId(Long id, String userId);
}
