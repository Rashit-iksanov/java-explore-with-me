package ru.practicum.controller.public_;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.dto.CommentDto;
import ru.practicum.service.CommentService;

import java.util.List;

/**
 * Публичный API для работы с комментариями к событиям.
 */
@RestController
@RequestMapping("/events/{eventId}/comments")
@RequiredArgsConstructor
public class PublicCommentController {

    private final CommentService commentService;

    /**
     * Получение списка комментариев к событию с пагинацией.
     *
     * @param eventId ID события
     * @param from    количество пропускаемых записей (по умолчанию 0)
     * @param size    размер страницы (по умолчанию 10)
     * @return список комментариев
     */
    @GetMapping
    public List<CommentDto> getEventComments(
            @PathVariable Long eventId,
            @RequestParam(defaultValue = "0") Integer from,
            @RequestParam(defaultValue = "10") Integer size) {
        return commentService.getEventComments(eventId, from, size);
    }
}