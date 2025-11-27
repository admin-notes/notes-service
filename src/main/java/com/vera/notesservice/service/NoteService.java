package com.vera.notesservice.service;

import com.vera.notesservice.entities.Note;
import com.vera.notesservice.DTO.NoteRequest;
import com.vera.notesservice.DTO.NoteResponse;
import com.vera.notesservice.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteService {
    private final NoteRepository noteRepository;

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
    }

    private NoteResponse mapToResponse(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getUserId(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }

    public List<NoteResponse> getAllNotes() {
        String username = getCurrentUsername();
        return noteRepository.findByUserIdOrderByUpdatedAtDesc(username)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public NoteResponse getNoteById(Long id) {
        String username = getCurrentUsername();
        Note note = noteRepository.findByIdAndUserId(id, username)
                .orElseThrow(() -> new RuntimeException("Note not found"));
        return mapToResponse(note);
    }

    public NoteResponse createNote(NoteRequest request) {
        String username = getCurrentUsername();

        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setUserId(username);

        Note savedNote = noteRepository.save(note);
        return mapToResponse(savedNote);
    }

    public NoteResponse updateNote(Long id, NoteRequest request) {
        String username = getCurrentUsername();

        Note note = noteRepository.findByIdAndUserId(id, username)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        note.setTitle(request.getTitle());
        note.setContent(request.getContent());

        Note updatedNote = noteRepository.save(note);
        return mapToResponse(updatedNote);
    }

    @Transactional
    public void deleteNote(Long id) {
        String username = getCurrentUsername();

        if (!noteRepository.findByIdAndUserId(id, username).isPresent()) {
            throw new RuntimeException("Note not found");
        }

        noteRepository.deleteByIdAndUserId(id, username);
    }
}
