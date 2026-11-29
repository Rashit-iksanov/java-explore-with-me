package ru.practicum.controller.public_;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.dto.CommentDto;
import ru.practicum.exception.NotFoundException;
import ru.practicum.service.CommentService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты для PublicCommentController.
 */
@WebMvcTest(PublicCommentController.class)
class PublicCommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CommentService commentService;

    @Test
    void getEventComments_shouldReturn200_whenEventExists() throws Exception {
        CommentDto comment = new CommentDto(1L, "Тест", "Иван",
                LocalDateTime.now(), null);
        when(commentService.getEventComments(1L, 0, 10))
                .thenReturn(List.of(comment));

        mockMvc.perform(get("/events/1/comments")
                        .param("from", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].text").value("Тест"))
                .andExpect(jsonPath("$[0].authorName").value("Иван"));
    }

    @Test
    void getEventComments_shouldReturn404_whenEventNotFound() throws Exception {
        when(commentService.getEventComments(999L, 0, 10))
                .thenThrow(new NotFoundException("Event with id=999 was not found"));

        mockMvc.perform(get("/events/999/comments")
                        .param("from", "0")
                        .param("size", "10"))
                .andExpect(status().isNotFound());
    }
}