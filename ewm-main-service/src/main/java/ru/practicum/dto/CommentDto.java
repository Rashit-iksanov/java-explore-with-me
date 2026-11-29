package ru.practicum.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * DTO для отображения комментария к событию.
 * Возвращается в ответах эндпоинтов получения комментариев.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentDto {

    /**
     * Идентификатор комментария.
     * Пример: 1
     */
    private Long id;

    /**
     * Текст комментария.
     * Пример: "Отличное мероприятие, очень понравилось!"
     */
    private String text;

    /**
     * Имя автора комментария.
     * Пример: "Иван Петров"
     */
    private String authorName;

    /**
     * Дата и время создания комментария (в формате "yyyy-MM-dd HH:mm:ss").
     * Пример: "2026-11-26 14:30:00"
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

    /**
     * Дата и время последнего обновления комментария (в формате "yyyy-MM-dd HH:mm:ss").
     * Равно null, если комментарий ни разу не редактировался.
     * Пример: "2026-11-26 15:45:30"
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedOn;
}