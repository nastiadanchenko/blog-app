package yandex.workshop.blog;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import yandex.workshop.blog.entity.Comment;
import yandex.workshop.blog.entity.Post;
import yandex.workshop.blog.repo.CommentRepository;
import yandex.workshop.blog.repo.PostRepository;

@DataJdbcTest()
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class DataBaseTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private Long postId;

    private Long commentId;

    @BeforeEach
    void setUp(){
        // Очищаем и наполняем базу перед каждым тестом
        jdbcTemplate.execute("ALTER TABLE comments ALTER COLUMN id RESTART WITH 1;");
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 1;");

        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");

        jdbcTemplate.execute("INSERT INTO posts (title, text, likes_count, comment_count) "
            + "VALUES ('First Post', 'This is the first post', 10, 1)");
        postId = 1L;

        jdbcTemplate.execute("INSERT INTO comments (post_id, text) "
            + "VALUES (1, 'This is the first comment of first post')");
        commentId = 1L;
    }

    @Nested
    @DisplayName("Тесты для методов методов работы с постами")
    class SaveAndFindTests {
        @Test
        @DisplayName("save() и findById() - должен сохранять и находить пост по ID")
        void findPost_ShouldWork() {
            Post post = new Post();
            post.setTitle("Second Post");
            post.setText("This is the second post");
            post.setLikesCount(0);
            post.setCommentsCount(0);

            Post saved = postRepository.save(post);
            assertNotNull(saved.getId());


            Optional<Post> found = postRepository.findById(saved.getId());
            assertTrue(found.isPresent());
            assertEquals("Second Post",found.get().getTitle());
        }

        @Test
        @DisplayName("deleteById() — должен удалять запись из таблицы posts")
        void deletePostById_ShouldRemoveRow() {
            postRepository.deleteById(1L);
            Optional<Post> found = postRepository.findById(postId);
            assertTrue(found.isEmpty());
        }

    }


    @Nested
    @DisplayName("Тесты для методов работы с комментариями")
    class CommentTests {
        @Test
        @DisplayName("save() и findAllByPostId() — должен сохранять и находить комментарии по ID поста")
        void saveAndFindByPostId_ShouldReturnSavedComment() {
            Comment comment = new Comment();
            comment.setPostId(postId);
            comment.setText("Second comment");

            Comment saved = commentRepository.save(comment);
            assertNotNull(saved.getId());

            List<Comment> comments = commentRepository.findAllByPostId(postId);
            assertFalse(comments.isEmpty());
            assertEquals(2, comments.size());
            assertEquals("Second comment", comments.get(1).getText());
        }

        @Test
        @DisplayName("deleteAllByPostId() — должен удалять комментарии по ID поста")
        void deleteCommentsByPostId_ShouldRemoveComments() {
            commentRepository.deleteAllByPostId(postId);
            List<Comment> comments = commentRepository.findAllByPostId(postId);
            assertTrue(comments.isEmpty());
        }

        @Test
        @DisplayName("findById() — должен находить комментарий по ID")
        void findCommentById_ShouldReturnComment() {
            Optional<Comment> found = commentRepository.findById(commentId);
            assertTrue(found.isPresent());
            assertEquals("This is the first comment of first post", found.get().getText());
        }

        @Test
        @DisplayName("findAllByPostId() - должен искать комментарии для поста, у которого нет комментариев")
        void findAllByPostId_NoComments_ShouldReturnEmptyList() {
            // Создаём новый пост без комментариев
            Post post = new Post();
            post.setTitle("No Comment Post");
            post.setText("This post has no comments");
            post.setLikesCount(0);
            post.setCommentsCount(0);
            Post testPost = postRepository.save(post);

            List<Comment> comments = commentRepository.findAllByPostId(testPost.getId());
            assertNotNull(comments);
            assertTrue(comments.isEmpty());
        }
    }

    @Nested
    @DisplayName("Тесты для методов работы с отдельными полями в таблице posts")
    class IncrementCountsTests {
        @Test
        @DisplayName("incrementLikeCount() — должен увеличивать количество лайков")
        void incrementLikesCount_ShouldUpdateColumn() {

            postRepository.incrementLikesCount(postId, 5);

            Integer count = jdbcTemplate.queryForObject(
                "SELECT likes_count FROM posts WHERE id = ?",
                Integer.class, postId
            );

            assertEquals(5, count);
        }

        @Test
        @DisplayName("incrementCommentCount() — должен увеличивать количество комментариев")
        void incrementCommentsCount_ShouldUpdateColumn() {

            postRepository.incrementCommentCount(postId, 2);

            Integer count = jdbcTemplate.queryForObject(
                "SELECT comment_count FROM posts WHERE id = ?",
                Integer.class, postId
            );

            assertEquals(2, count);
        }

        @Test
        @DisplayName("updateImageById() — должен обновлять бинарное поле image в таблице posts")
        void updateImageById_ShouldStoreBytes() {
            byte[] image = {1, 2, 3, 4};
            postRepository.updateImageById(postId, image);
            byte[] dbImage = jdbcTemplate.queryForObject(
                "SELECT image FROM posts WHERE id = ?",
                byte[].class, postId
            );

            assertArrayEquals(dbImage, image);
        }

    }
}
