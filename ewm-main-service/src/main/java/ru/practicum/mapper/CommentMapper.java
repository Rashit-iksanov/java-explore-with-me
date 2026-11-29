package ru.practicum.mapper;

import ru.practicum.dto.CommentDto;
import ru.practicum.dto.NewCommentDto;
import ru.practicum.model.Comment;
import ru.practicum.model.Event;
import ru.practicum.model.User;

import java.time.LocalDateTime;

/**
 * Маппер для преобразования между сущностью Comment и DTO.
 */
public class CommentMapper {

    /**
     * Преобразует DTO создания в сущность Comment.
     */
    public static Comment toComment(NewCommentDto dto, Event event, User author) {
        Comment comment = new Comment();
        comment.setText(dto.getText());
        comment.setEvent(event);
        comment.setAuthor(author);
        comment.setCreatedOn(LocalDateTime.now());
        return comment;
    }

    /**
     * Преобразует сущность Comment в DTO ответа.
     */
    public static CommentDto toCommentDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setText(comment.getText());
        dto.setAuthorName(comment.getAuthor() != null ? comment.getAuthor().getName() : null);
        dto.setCreatedOn(comment.getCreatedOn());
        dto.setUpdatedOn(comment.getUpdatedOn());
        return dto;
    }
}