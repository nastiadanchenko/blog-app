package yandex.workshop.blog;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import yandex.workshop.blog.entity.Post;
import yandex.workshop.blog.repo.PostRepository;

@DataJdbcTest()
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class PostRepositoryTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private Long postId;

    @BeforeEach
    void setUp(){
        // Очищаем и наполняем базу перед каждым тестом
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 1;");

        jdbcTemplate.execute("DELETE FROM posts");

        jdbcTemplate.execute("INSERT INTO posts (title, text, likes_count, comment_count) "
            + "VALUES ('First Post', 'This is the first post', 10, 1)");
        postId = 1L;
    }

    @Nested
    @DisplayName("save(), findById(), deleteById(), updateImageById()")
    class SaveAndFindTests {
        @Test
        @DisplayName("save и findById — сохранение и поиск поста")
        void saveAndFindPost_ShouldWork() {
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
        @DisplayName("deleteById() — удаляет запись из таблицы posts")
        void deletePostById_ShouldRemoveRow() {
            postRepository.deleteById(1L);
            Optional<Post> found = postRepository.findById(postId);
            assertTrue(found.isEmpty());
        }

        @Test
        @DisplayName("updateImageById() — обновляет бинарное поле")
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

    @Nested
    @DisplayName("incrementLikeCount() и incrementCommentCount()")
    class IncrementCountsTests {
        @Test
        @DisplayName("incrementLikeCount() — увеличивает количество лайков")
        void incrementLikesCount_ShouldUpdateColumn() {

            postRepository.incrementLickCount(postId, 5);

            Integer count = jdbcTemplate.queryForObject(
                "SELECT likes_count FROM posts WHERE id = ?",
                Integer.class, postId
            );

            assertEquals(5, count);
        }

        @Test
        @DisplayName("incrementCommentCount() — увеличивает количество комментариев")
        void incrementCommentsCount_ShouldUpdateColumn() {

            postRepository.incrementCommentCount(postId, 2);

            Integer count = jdbcTemplate.queryForObject(
                "SELECT comment_count FROM posts WHERE id = ?",
                Integer.class, postId
            );

            assertEquals(2, count);
        }

    }
}
