package ru.practicum.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.model.Comment;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с комментариями к событиям.
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * Поиск комментариев к событию с пагинацией, отсортированных по дате создания (новые сверху).
     */
    @Query("SELECT c FROM Comment c " +
            "WHERE c.event.id = :eventId " +
            "ORDER BY c.createdOn DESC")
    List<Comment> findByEventId(@Param("eventId") Long eventId, Pageable pageable);

    /**
     * Поиск всех комментариев к событию (без пагинации).
     */
    @Query("SELECT c FROM Comment c WHERE c.event.id = :eventId ORDER BY c.createdOn DESC")
    List<Comment> findAllByEventId(@Param("eventId") Long eventId);

    /**
     * Поиск комментария по ID и ID автора (для проверки прав доступа).
     */
    @Query("SELECT c FROM Comment c WHERE c.id = :id AND c.author.id = :authorId")
    Optional<Comment> findByIdAndAuthorId(@Param("id") Long id, @Param("authorId") Long authorId);

    /**
     * Проверка существования комментариев к событию.
     */
    boolean existsByEventId(Long eventId);
}