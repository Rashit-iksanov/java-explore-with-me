package ru.practicum.controller.private_;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.dto.CommentDto;
import ru.practicum.dto.NewCommentDto;
import ru.practicum.dto.UpdateCommentDto;
import ru.practicum.service.CommentService;

/**
 * Закрытый API для управления комментариями текущего пользователя.
 */
@RestController
@RequiredArgsConstructor
public class PrivateCommentController {

    private final CommentService commentService;

    /**
     * Добавление нового комментария к событию.
     * Комментировать можно только опубликованные события.
     *
     * @param userId  ID текущего пользователя
     * @param eventId ID события
     * @param dto     данные комментария
     * @return созданный комментарий
     */
    @PostMapping("/users/{userId}/events/{eventId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto addComment(
            @PathVariable Long userId,
            @PathVariable Long eventId,
            @Valid @RequestBody NewCommentDto dto) {
        return commentService.addComment(userId, eventId, dto);
    }

    /**
     * Обновление текста своего комментария.
     *
     * @param userId    ID текущего пользователя
     * @param commentId ID комментария
     * @param dto       новые данные
     * @return обновлённый комментарий
     */
    @PatchMapping("/users/{userId}/comments/{commentId}")
    public CommentDto updateComment(
            @PathVariable Long userId,
            @PathVariable Long commentId,
            @Valid @RequestBody UpdateCommentDto dto) {
        return commentService.updateComment(userId, commentId, dto);
    }

    /**
     * Удаление своего комментария.
     *
     * @param userId    ID текущего пользователя
     * @param commentId ID комментария
     */
    @DeleteMapping("/users/{userId}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable Long userId,
            @PathVariable Long commentId) {
        commentService.deleteComment(userId, commentId);
    }
}