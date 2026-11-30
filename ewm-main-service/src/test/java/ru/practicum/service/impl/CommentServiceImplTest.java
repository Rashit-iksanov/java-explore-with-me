package ru.practicum.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.dto.CommentDto;
import ru.practicum.dto.NewCommentDto;
import ru.practicum.dto.UpdateCommentDto;
import ru.practicum.exception.ConflictException;
import ru.practicum.exception.NotFoundException;
import ru.practicum.model.Comment;
import ru.practicum.model.Event;
import ru.practicum.model.User;
import ru.practicum.model.enums.State;
import ru.practicum.repository.CommentRepository;
import ru.practicum.repository.EventRepository;
import ru.practicum.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульные тесты для CommentServiceImpl.
 * Проверяют бизнес-логику работы с комментариями.
 */
@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CommentServiceImpl commentService;

    @Test
    void addComment_shouldCreateComment_whenEventPublished() {
        Long userId = 1L;
        Long eventId = 1L;
        NewCommentDto dto = new NewCommentDto("Отличное мероприятие!");

        User author = new User(userId, "Иван Петров", "ivan@test.com");
        Event event = createEvent(eventId, State.PUBLISHED);

        when(userRepository.findById(userId)).thenReturn(Optional.of(author));
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment saved = invocation.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        CommentDto result = commentService.addComment(userId, eventId, dto);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("Отличное мероприятие!", result.getText());
        assertEquals("Иван Петров", result.getAuthorName());
        assertNotNull(result.getCreatedOn());
        assertNull(result.getUpdatedOn());

        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void addComment_shouldThrowNotFound_whenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> commentService.addComment(99L, 1L, new NewCommentDto("Текст")));

        assertEquals("User with id=99 was not found", exception.getMessage());
        verify(commentRepository, never()).save(any());
    }

    @Test
    void addComment_shouldThrowNotFound_whenEventDoesNotExist() {
        User author = new User(1L, "Иван", "ivan@test.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> commentService.addComment(1L, 99L, new NewCommentDto("Текст")));

        assertEquals("Event with id=99 was not found", exception.getMessage());
        verify(commentRepository, never()).save(any());
    }

    @Test
    void addComment_shouldThrowConflict_whenEventNotPublished() {
        User author = new User(1L, "Иван", "ivan@test.com");
        Event event = createEvent(1L, State.PENDING); // Событие в статусе PENDING

        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> commentService.addComment(1L, 1L, new NewCommentDto("Текст")));

        assertEquals("Cannot add comment to event with state: PENDING", exception.getMessage());
        verify(commentRepository, never()).save(any());
    }

    @Test
    void addComment_shouldThrowConflict_whenEventCanceled() {
        User author = new User(1L, "Иван", "ivan@test.com");
        Event event = createEvent(1L, State.CANCELED);

        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertThrows(ConflictException.class,
                () -> commentService.addComment(1L, 1L, new NewCommentDto("Текст")));

        verify(commentRepository, never()).save(any());
    }

    @Test
    void getEventComments_shouldReturnList_whenEventExists() {
        Long eventId = 1L;
        User author = new User(1L, "Иван", "ivan@test.com");
        Event event = createEvent(eventId, State.PUBLISHED);

        Comment comment = new Comment();
        comment.setId(100L);
        comment.setText("Тестовый комментарий");
        comment.setEvent(event);
        comment.setAuthor(author);
        comment.setCreatedOn(LocalDateTime.now());

        when(eventRepository.existsById(eventId)).thenReturn(true);
        when(commentRepository.findByEventId(eq(eventId), any())).thenReturn(List.of(comment));

        List<CommentDto> result = commentService.getEventComments(eventId, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).getId());
        assertEquals("Тестовый комментарий", result.get(0).getText());
        assertEquals("Иван", result.get(0).getAuthorName());
    }

    @Test
    void getEventComments_shouldReturnEmptyList_whenNoComments() {
        Long eventId = 1L;
        when(eventRepository.existsById(eventId)).thenReturn(true);
        when(commentRepository.findByEventId(eq(eventId), any())).thenReturn(Collections.emptyList());

        List<CommentDto> result = commentService.getEventComments(eventId, 0, 10);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void getEventComments_shouldThrowNotFound_whenEventDoesNotExist() {
        when(eventRepository.existsById(99L)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> commentService.getEventComments(99L, 0, 10));

        assertEquals("Event with id=99 was not found", exception.getMessage());
        verify(commentRepository, never()).findByEventId(anyLong(), any());
    }

    @Test
    void getEventComments_shouldUseDefaultPagination_whenInvalidParams() {
        Long eventId = 1L;
        when(eventRepository.existsById(eventId)).thenReturn(true);
        when(commentRepository.findByEventId(eq(eventId), any())).thenReturn(Collections.emptyList());

        List<CommentDto> result = commentService.getEventComments(eventId, -1, 0);

        assertNotNull(result);
        verify(commentRepository).findByEventId(eq(eventId), any());
    }

    @Test
    void updateComment_shouldUpdateText_whenAuthor() {
        Long userId = 1L;
        Long commentId = 100L;
        UpdateCommentDto dto = new UpdateCommentDto("Обновлённый текст");

        User author = new User(userId, "Автор", "author@test.com");
        Event event = createEvent(1L, State.PUBLISHED);
        Comment comment = createComment(commentId, "Старый текст", author, event);

        when(commentRepository.findByIdWithAuthor(commentId)).thenReturn(Optional.of(comment));
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);

        CommentDto result = commentService.updateComment(userId, commentId, dto);

        assertNotNull(result);
        assertEquals("Обновлённый текст", result.getText());
        assertNotNull(result.getUpdatedOn());
        assertEquals("Обновлённый текст", comment.getText());
        verify(commentRepository).save(comment);
    }

    @Test
    void updateComment_shouldThrowNotFound_whenCommentDoesNotExist() {
        when(commentRepository.findByIdWithAuthor(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> commentService.updateComment(1L, 999L, new UpdateCommentDto("Текст")));

        assertEquals("Comment with id=999 was not found", exception.getMessage());
        verify(commentRepository, never()).save(any());
    }

    @Test
    void updateComment_shouldThrowConflict_whenNotAuthor() {
        Long realAuthorId = 1L;
        Long otherUserId = 2L;
        Long commentId = 100L;

        User realAuthor = new User(realAuthorId, "Настоящий автор", "real@test.com");
        Event event = createEvent(1L, State.PUBLISHED);
        Comment comment = createComment(commentId, "Текст", realAuthor, event);

        when(commentRepository.findByIdWithAuthor(commentId)).thenReturn(Optional.of(comment));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> commentService.updateComment(otherUserId, commentId,
                        new UpdateCommentDto("Попытка изменить")));

        assertEquals("Only the author can update this comment", exception.getMessage());
        verify(commentRepository, never()).save(any());
    }

    @Test
    void deleteComment_shouldDelete_whenAuthor() {
        Long userId = 1L;
        Long commentId = 100L;
        User author = new User(userId, "Автор", "author@test.com");
        Event event = createEvent(1L, State.PUBLISHED);
        Comment comment = createComment(commentId, "Текст", author, event);

        when(commentRepository.findByIdWithAuthor(commentId)).thenReturn(Optional.of(comment));

        commentService.deleteComment(userId, commentId);

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteComment_shouldThrowNotFound_whenCommentDoesNotExist() {
        when(commentRepository.findByIdWithAuthor(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> commentService.deleteComment(1L, 999L));

        assertEquals("Comment with id=999 was not found", exception.getMessage());
        verify(commentRepository, never()).delete(any());
    }

    @Test
    void deleteComment_shouldThrowConflict_whenNotAuthor() {
        Long commentId = 100L;
        Long otherUserId = 2L;
        Long realAuthorId = 1L;

        User realAuthor = new User(realAuthorId, "Настоящий автор", "real@test.com");
        Event event = createEvent(1L, State.PUBLISHED);
        Comment comment = createComment(commentId, "Текст", realAuthor, event);

        when(commentRepository.findByIdWithAuthor(commentId)).thenReturn(Optional.of(comment));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> commentService.deleteComment(otherUserId, commentId));

        assertEquals("Only the author can delete this comment", exception.getMessage());
        verify(commentRepository, never()).delete(any());
    }

    /**
     * Создаёт тестовое событие с заданным статусом.
     */
    private Event createEvent(Long id, State state) {
        Event event = new Event();
        event.setId(id);
        event.setState(state);
        event.setTitle("Тестовое событие");
        event.setAnnotation("Аннотация для тестирования");
        event.setDescription("Описание для тестирования комментариев");
        event.setEventDate(LocalDateTime.now().plusDays(7));
        return event;
    }

    /**
     * Создаёт тестовый комментарий с указанным автором и событием.
     */
    private Comment createComment(Long id, String text, User author, Event event) {

        Comment comment = new Comment();
        comment.setId(id);
        comment.setText(text);
        comment.setAuthor(author);
        comment.setEvent(event);
        comment.setCreatedOn(LocalDateTime.now().minusHours(1));
        return comment;
    }
}