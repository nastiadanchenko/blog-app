package yandex.workshop.blog;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import yandex.workshop.blog.entity.Post;
import yandex.workshop.blog.repo.PostRepository;

@SpringJUnitConfig(classes = {DatabaseConfigTest.class, PostRepositoryTest.class})
@TestPropertySource(locations = "classpath:test-application.properties")
public class PostRepositoryTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("save и findById — сохранение и поиск поста")
    void saveAndFind_ShouldWorkWithH2() {
        Post post = new Post();
        post.setTitle("H2 test");
        post.setText("Hello H2");
        post.setLikesCount(0);
        post.setCommentsCount(0);

        Post saved = postRepository.save(post);
        assertNotNull(saved.getId());


        Optional<Post> found = postRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("H2 test",found.get().getTitle());
    }

    @Test
    @DisplayName("deleteById() — удаляет запись из таблицы")
    void deleteById_ShouldRemoveRow() {
        Post post = new Post();
        post.setTitle("Temp Post");
        post.setText("Will be deleted");
        post.setLikesCount(0);
        post.setCommentsCount(0);
        Post saved = postRepository.save(post);

        postRepository.deleteById(saved.getId());

        Optional<Post> found = postRepository.findById(saved.getId());
        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("incrementLikeCount() — увеличивает количество лайков")
    void incrementLikeCount_ShouldUpdateColumn() {
        Post post = new Post();
        post.setTitle("Like Post");
        post.setText("Like test");
        post.setLikesCount(1);
        post.setCommentsCount(0);
        Post saved = postRepository.save(post);

        postRepository.incrementLickCount(saved.getId(), 5);

        Integer count = jdbcTemplate.queryForObject(
            "SELECT likes_count FROM posts WHERE id = ?",
            Integer.class, saved.getId()
        );

        assertEquals(5, count);
    }

    @Test
    @DisplayName("updateImageById() — обновляет бинарное поле")
    void updateImageById_ShouldStoreBytes() {
        Post post = new Post();
        post.setTitle("Image Post");
        post.setText("Image test");
        post.setLikesCount(0);
        post.setCommentsCount(0);
        Post saved = postRepository.save(post);

        byte[] image = {1, 2, 3, 4};
        postRepository.updateImageById(saved.getId(), image);

        byte[] dbImage = jdbcTemplate.queryForObject(
            "SELECT image FROM posts WHERE id = ?",
            byte[].class, saved.getId()
        );

        assertArrayEquals(dbImage, image);
    }
}
