package yandex.workshop.blog.repo;

import java.util.List;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import yandex.workshop.blog.entity.Comment;

@Repository
public interface CommentRepository  extends CrudRepository<Comment, Long> {

    @Modifying
    @Query("DELETE FROM comments WHERE post_id = :id")
    void deleteAllByPostId(@Param("id") Long id);

    @Query("SELECT * FROM comments WHERE post_id = :id")
    List<Comment> findAllByPostId(@Param("id") Long id);
}
