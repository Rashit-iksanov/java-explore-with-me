package ru.practicum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO для создания нового комментария.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NewCommentDto {

    /**
     * Текст комментария.
     * Должен содержать от 1 до 2000 символов.
     * Пример: "Отличное мероприятие, очень понравилось!"
     */
    @NotBlank
    @Size(min = 1, max = 2000)
    private String text;
}