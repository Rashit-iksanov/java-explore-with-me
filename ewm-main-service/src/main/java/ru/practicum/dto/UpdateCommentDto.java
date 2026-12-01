package ru.practicum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO для обновления текста комментария.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCommentDto {

    /**
     * Новый текст комментария.
     * Должен содержать от 1 до 2000 символов.
     * Пример: "Исправленный текст комментария"
     */
    @NotBlank
    @Size(min = 1, max = 2000)
    private String text;
}