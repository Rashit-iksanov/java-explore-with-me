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
     * Поиск комментария по его идентификатору с одновременной инициализацией
     * связи с автором (JOIN FETCH).
     * <p>
     * Использование этого метода предотвращает проблему N+1 запросов и
     * LazyInitializationException при последующем обращении к полю author
     * полученной сущности вне транзакции или при проверке прав доступа.
     */
    @Query("SELECT c FROM Comment c JOIN FETCH c.author WHERE c.id = :id")
    Optional<Comment> findByIdWithAuthor(@Param("id") Long id);

    /**
     * Проверка существования комментариев к событию.
     */
    boolean existsByEventId(Long eventId);
}