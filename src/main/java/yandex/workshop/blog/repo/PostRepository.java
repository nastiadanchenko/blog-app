package yandex.workshop.blog.repo;

import java.util.List;
import java.util.Optional;
import lombok.NonNull;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import yandex.workshop.blog.entity.Post;

@Repository
public interface PostRepository extends CrudRepository<Post, Long> {

    @Modifying
    @Query("UPDATE posts SET lick_count = :count WHERE id = :id")
    void incrementLickCount(@NonNull @Param("id") Long id, @NonNull @Param("count") Integer count);

    @Modifying
    @Query("UPDATE posts SET comment_count = :count WHERE id = :id")
    void incrementCommentCount(@NonNull @Param("id") Long id, @NonNull @Param("count") Integer count);

    @Modifying
    @Query ("UPDATE posts SET image = :image WHERE id = :id")
    void updateImageById(@NonNull @Param("id") Long id, @Param("image") byte @NonNull [] image);

    @Query("""
    SELECT COUNT(*) FROM posts
    WHERE
        (:search = '' OR LOWER(title) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (
            :tags IS NULL
            OR cardinality(CAST(:tags AS text[])) = 0
            OR tags @> CAST(:tags AS text[])
        )
    """)
    long countBySearch(@Param("search") String search,
                       @Param("tags") String[] tags);

    @Query("""
        SELECT * FROM posts
        WHERE
            (:search = '' OR LOWER(title) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (
                :tags IS NULL
                OR cardinality(CAST(:tags AS text[])) = 0
                OR tags @> CAST(:tags AS text[])
            )
        ORDER BY id
        LIMIT :pageSize OFFSET :offset
    """)
    List<Post> findBySearch(@Param("search") String search,
                            @Param("tags") String[] tags,
                            @Param("offset") int offset,
                            @Param("pageSize") int pageSize);
}
