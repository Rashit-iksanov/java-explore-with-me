package ru.practicum.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.dto.CommentDto;
import ru.practicum.dto.NewCommentDto;
import ru.practicum.dto.UpdateCommentDto;
import ru.practicum.exception.ConflictException;
import ru.practicum.exception.NotFoundException;
import ru.practicum.exception.ValidationException;
import ru.practicum.mapper.CommentMapper;
import ru.practicum.model.Comment;
import ru.practicum.model.Event;
import ru.practicum.model.User;
import ru.practicum.model.enums.State;
import ru.practicum.repository.CommentRepository;
import ru.practicum.repository.EventRepository;
import ru.practicum.repository.UserRepository;
import ru.practicum.service.CommentService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Реализация сервиса для работы с комментариями.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CommentDto addComment(Long userId, Long eventId, NewCommentDto dto) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User with id=" + userId + " was not found"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event with id=" + eventId + " was not found"));

        if (event.getState() != State.PUBLISHED) {
            throw new ConflictException("Cannot add comment to event with state: " + event.getState());
        }

        Comment comment = CommentMapper.toComment(dto, event, author);
        comment = commentRepository.save(comment);

        log.info("Comment id={} added by user id={} to event id={}", comment.getId(), userId, eventId);
        return CommentMapper.toCommentDto(comment);
    }

    @Override
    public List<CommentDto> getEventComments(Long eventId, Integer from, Integer size) {
        if (!eventRepository.existsById(eventId)) {
            throw new NotFoundException("Event with id=" + eventId + " was not found");
        }

        int safeFrom = (from != null && from >= 0) ? from : 0;
        int safeSize = (size != null && size > 0) ? size : 10;

        Pageable pageable = PageRequest.of(safeFrom / safeSize, safeSize);
        List<Comment> comments = commentRepository.findByEventId(eventId, pageable);

        return comments.stream()
                .map(CommentMapper::toCommentDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommentDto updateComment(Long userId, Long commentId, UpdateCommentDto dto) {
        Comment comment = commentRepository.findByIdAndAuthorId(commentId, userId)
                .orElseThrow(() -> {
                    if (!commentRepository.existsById(commentId)) {
                        return new NotFoundException("Comment with id=" + commentId + " was not found");
                    }
                    return new ConflictException("Only the author can update this comment");
                });

        comment.setText(dto.getText());
        comment.setUpdatedOn(LocalDateTime.now());
        comment = commentRepository.save(comment);

        log.info("Comment id={} updated by user id={}", commentId, userId);
        return CommentMapper.toCommentDto(comment);
    }

    @Override
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = commentRepository.findByIdAndAuthorId(commentId, userId)
                .orElseThrow(() -> {
                    if (!commentRepository.existsById(commentId)) {
                        return new NotFoundException("Comment with id=" + commentId + " was not found");
                    }
                    return new ConflictException("Only the author can delete this comment");
                });

        commentRepository.delete(comment);
        log.info("Comment id={} deleted by user id={}", commentId, userId);
    }
}