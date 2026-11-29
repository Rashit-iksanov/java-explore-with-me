package ru.practicum.service;

import ru.practicum.dto.CommentDto;
import ru.practicum.dto.NewCommentDto;
import ru.practicum.dto.UpdateCommentDto;

import java.util.List;

/**
 * Сервис для работы с комментариями к событиям.
 */
public interface CommentService {

    CommentDto addComment(Long userId, Long eventId, NewCommentDto dto);

    List<CommentDto> getEventComments(Long eventId, Integer from, Integer size);

    CommentDto updateComment(Long userId, Long commentId, UpdateCommentDto dto);

    void deleteComment(Long userId, Long commentId);
}