package yandex.workshop.blog;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import yandex.workshop.blog.entity.Comment;
import yandex.workshop.blog.entity.Post;
import yandex.workshop.blog.repo.CommentRepository;
import yandex.workshop.blog.repo.PostRepository;

@SpringJUnitConfig(classes = {DatabaseConfigTest.class, CommentRepositoryTest.class})
@TestPropertySource("classpath:test-application.properties")
public class CommentRepositoryTest {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    private Post testPost;

    @BeforeEach
    void setUp() {
        // Создаём тестовый пост
        Post post = new Post();
        post.setTitle("Test Post");
        post.setText("Test text");
        post.setLikesCount(0);
        post.setCommentsCount(0);
        testPost = postRepository.save(post);
        assertNotNull(testPost.getId());
    }

    @Test
    @DisplayName("Сохраняем комментарий и проверяем его наличие")
    void saveAndFindByPostId_ShouldReturnSavedComment() {
        Comment comment = new Comment();
        comment.setPostId(testPost.getId());
        comment.setText("Test comment");

        Comment saved = commentRepository.save(comment);
        assertNotNull(saved.getId());

        List<Comment> comments = commentRepository.findAllByPostId(testPost.getId());
        assertFalse(comments.isEmpty());
        assertEquals(1, comments.size());
        assertEquals("Test comment", comments.get(0).getText());
    }

    @Test
    @DisplayName("Удаляем все комментарии по ID поста")
    void deleteAllByPostId_ShouldRemoveComments() {
        Comment comment1 = new Comment();
        comment1.setPostId(testPost.getId());
        comment1.setText("First comment");
        commentRepository.save(comment1);

        Comment comment2 = new Comment();
        comment2.setPostId(testPost.getId());
        comment2.setText("Second comment");
        commentRepository.save(comment2);

        List<Comment> beforeDelete = commentRepository.findAllByPostId(testPost.getId());
        assertEquals(2, beforeDelete.size());

        commentRepository.deleteAllByPostId(testPost.getId());

        List<Comment> afterDelete = commentRepository.findAllByPostId(testPost.getId());
        assertTrue(afterDelete.isEmpty());
    }

    @Test
    @DisplayName("Поиск комментариев для поста, у которого нет комментариев")
    void findAllByPostId_NoComments_ShouldReturnEmptyList() {
        List<Comment> comments = commentRepository.findAllByPostId(testPost.getId());
        assertNotNull(comments);
        assertTrue(comments.isEmpty());
    }
}
