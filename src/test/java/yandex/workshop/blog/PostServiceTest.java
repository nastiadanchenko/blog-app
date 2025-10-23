package yandex.workshop.blog;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.AssertionErrors.assertEquals;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.webservices.server.WebServiceServerTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.multipart.MultipartFile;
import yandex.workshop.blog.dto.CommentDTO;
import yandex.workshop.blog.dto.PostDTO;
import yandex.workshop.blog.dto.PostListResponseDTO;
import yandex.workshop.blog.entity.Comment;
import yandex.workshop.blog.entity.Post;
import yandex.workshop.blog.repo.CommentRepository;
import yandex.workshop.blog.repo.PostRepository;
import yandex.workshop.blog.service.PostService;

@DisplayName("Тесты для PostService")
@ExtendWith(MockitoExtension.class)
public class PostServiceTest {
    @Mock
    private PostRepository postRepository;

    @Mock
    private CommentRepository commentRepository;

    private MultipartFile multipartFile = mock(MultipartFile.class);

    @InjectMocks
    private PostService postService;

    @Nested
    @DisplayName("Тесты для методов результатом которых является PostDTO или PostListResponseDTO")
    class PostDtoTests {

        // ---------- getPostById ----------
        @Test
        @DisplayName("getPostById() — должен вернуть DTO, если пост найден")
        void getPostById_found() {
            Post post = new Post();
            post.setId(1L);
            post.setTitle("Test title");

            when(postRepository.findById(1L)).thenReturn(Optional.of(post));

            PostDTO dto = postService.getPostById(1L);

            assertEquals("Test title", post.getTitle(), dto.title());
        }

        @Test
        @DisplayName("getPostById() — должен бросать исключение, если пост не найден")
        void getPostById_notFound() {
            when(postRepository.findById(1L)).thenReturn(Optional.empty());
            assertThrows(IllegalArgumentException.class, () -> postService.getPostById(1L));
        }

        // ---------- savePost ----------
        @Test
        @DisplayName("savePost() — должен сохранять пост и вернуть DTO")
        void savePost_success() {
            PostDTO dto = new PostDTO(
                1L,
                "New post",
                "Updated text",
                List.of("tag1", "tag2"),
                0,
                0
            );

            Post post = new Post();
            post.setId(10L);
            post.setTitle("New post");

            when(postRepository.save(any(Post.class))).thenReturn(post);

            PostDTO result = postService.savePost(dto);

            assertEquals("New post id", 10L, result.id());
            verify(postRepository).save(any(Post.class));
        }

        // ---------- updatePost ----------
        @Test
        @DisplayName("updatePost() — должен обновить существующий пост")
        void updatePost_success() {
            Post existing = new Post();
            existing.setId(1L);
            existing.setTitle("Old title");

            Post updated = new Post();
            updated.setId(1L);
            updated.setTitle("New title");

            when(postRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(postRepository.save(any(Post.class))).thenReturn(updated);

            PostDTO dto = new PostDTO(
                1L,
                "New title",
                "Updated text",
                List.of("tag1", "tag2"),
                0,
                0);

            PostDTO result = postService.updatePost(dto, 1L);

            assertEquals("New title", dto.title(), result.title());
            verify(postRepository).save(existing);
        }

        // ---------- deletePostById ----------
        @Test
        @DisplayName("deletePostById() — должен удалять пост и его комментарии")
        void deletePostById_success() {
            postService.deletePostById(5L);
            verify(commentRepository).deleteAllByPostId(5L);
            verify(postRepository).deleteById(5L);
        }
    }

    @Nested
    @DisplayName("Тесты для методов инрементирующих счетчики, работы с изображениями и комментариями")
    class OtherTests {
        // ---------- incrementLike ----------
        @Test
        @DisplayName("incrementLike() — должен увеличить количество лайков")
        void incrementLike_success() {
            Post post = new Post();
            post.setId(1L);
            post.setLikesCount(3);

            when(postRepository.findById(1L)).thenReturn(Optional.of(post));

            Integer newCount = postService.incrementLikeCount(1L);

            assertEquals("Likes count ", 4, newCount);
            verify(postRepository).incrementLickCount(1L, 4);
        }

        // ---------- incrementCommentCount ----------
        @Test
        @DisplayName("incrementCommentCount() — должен увеличить количество комментариев")
        void incrementCommentCount_success() {
            Post post = new Post();
            post.setId(1L);
            post.setCommentsCount(1);

            when(postRepository.findById(1L)).thenReturn(Optional.of(post));

            postService.incrementCommentCount(1L);

            verify(postRepository).incrementCommentCount(1L, 2);
        }
    }

    @Nested
    @DisplayName("Тесты для методов работы с комментариями")
    class CommentTests {

        // ---------- getCommentsByPostId ----------
        @Test
        @DisplayName("getCommentsByPostId() — должен вернуть список комментариев")
        void getCommentsByPostId_success() {
            List<Comment> comments = List.of(new Comment(), new Comment());
            when(commentRepository.findAllByPostId(1L)).thenReturn(comments);

            List<CommentDTO> result = postService.getCommentsByPostId(1L);

            assertEquals("Comment", 2, result.size());
        }

    }

    @Nested
    @DisplayName("Тесты для методов работы с картинкой")
    class ImageTests {
        // ---------- getPostImage ----------
        @Test
        @DisplayName("getPostImage() — возвращает байты изображения, если пост найден и содержит картинку")
        void getPostImage_success() {
            Post post = new Post();
            post.setImage(new byte[] {1, 2, 3});

            when(postRepository.findById(1L)).thenReturn(Optional.of(post));

            byte[] result = postService.getPostImage(1L);

            assertArrayEquals(new byte[] {1, 2, 3}, result);
        }

        @Test
        @DisplayName("getPostImage() — выбрасывает исключение, если пост не найден")
        void getPostImage_postNotFound() {
            when(postRepository.findById(1L)).thenReturn(Optional.empty());
            assertThrows(NoSuchElementException.class, () -> postService.getPostImage(1L));
        }


        // ---------- updatePostImage ----------
        @Test
        @DisplayName("updatePostImage() — должен обновить изображение поста")
        void updatePostImage_success() throws IOException {
            when(multipartFile.getBytes()).thenReturn(new byte[] {1, 2, 3});
            postService.updatePostImage(1L, multipartFile);
            verify(postRepository).updateImageById(1L, new byte[] {1, 2, 3});
        }

        @Test
        @DisplayName("updatePostImage() — выбрасывает IllegalArgumentException при ошибке чтения файла")
        void updatePostImage_fail() throws IOException {
            when(multipartFile.getBytes()).thenThrow(new IOException("fail"));
            assertThrows(IllegalArgumentException.class, () -> postService.updatePostImage(1L, multipartFile));
        }
    }

    @Nested
    @DisplayName("Тесты для методов поиска постов")
    class SearchTests {

        // ---------- getPosts ----------
        @Test
        @DisplayName("searchPosts — корректно парсит строку с тегами и словами, вызывает репозиторий и возвращает DTO")
        void searchPosts_shouldParseSearchAndReturnResult() {
            // given
            String search = "#java #spring tutorial guide";
            int pageNumber = 1;
            int pageSize = 5;

            // что мы ожидаем получить при парсинге
            String expectedTitleSearch = "tutorial guide";
            String[] expectedTags = new String[] {"java", "spring"};

            Post firstPost = new Post();
            firstPost.setId(1L);
            firstPost.setTitle("Spring Boot Guide");
            firstPost.setText("Learn Spring...");
            firstPost.setTags(List.of("spring"));

            Post secondPost = new Post();
            secondPost.setId(2L);
            secondPost.setTitle("Java Streams");
            secondPost.setText("Working with streams...");
            secondPost.setTags(List.of("java"));

            List<Post> fakePosts = List.of(firstPost, secondPost);

            // мокаем репозиторий
            when(postRepository.countBySearch(expectedTitleSearch, expectedTags)).thenReturn(10L);
            when(postRepository.findBySearch(expectedTitleSearch, expectedTags, 0, pageSize)).thenReturn(fakePosts);

            // when
            PostListResponseDTO response = postService.searchPosts(search, pageNumber, pageSize);

            // then
            // проверяем, что репозиторий вызывался с корректными аргументами
            verify(postRepository).countBySearch(expectedTitleSearch, expectedTags);
            verify(postRepository).findBySearch(expectedTitleSearch, expectedTags, 0, pageSize);

            // проверяем пагинацию
            assertEquals("Post", 2, response.getPosts().size());
            assertTrue(response.isHasNext());   // т.к. totalCount = 10, pageSize = 5 → 2 страницы
            assertFalse(response.isHasPrev());
            assertEquals("Last page", 2, response.getLastPage());

            // проверяем DTO содержимое
            PostDTO first = response.getPosts().get(0);
            assertEquals("Title post", "Spring Boot Guide", first.title());
            assertNotNull(first.text());
        }

        @Test
        @DisplayName("searchPosts — пустая строка поиска обрабатывается корректно")
        void searchPosts_shouldHandleEmptySearch() {
            when(postRepository.countBySearch("", new String[0])).thenReturn(0L);
            when(postRepository.findBySearch("", new String[0], 0, 5)).thenReturn(List.of());

            PostListResponseDTO response = postService.searchPosts("   ", 1, 5);

            verify(postRepository).countBySearch("", new String[0]);
            verify(postRepository).findBySearch("", new String[0], 0, 5);

            assertTrue(response.getPosts().isEmpty());
            assertFalse(response.isHasNext());
            assertFalse(response.isHasPrev());
            assertEquals("Last page", 0, response.getLastPage());
        }

        @Test
        @DisplayName("searchPosts — корректно вычисляет offset при переходе на 3-ю страницу")
        void searchPosts_shouldCalculateOffsetCorrectly() {
            Post post = new Post();
            post.setId(1L);
            post.setTitle("Title");
            post.setText("Text");
            post.setTags(List.of());

            when(postRepository.countBySearch("test", new String[0])).thenReturn(50L);
            when(postRepository.findBySearch("test", new String[0], 10, 5))
                .thenReturn(List.of(post));

            PostListResponseDTO response = postService.searchPosts("test", 3, 5);

            verify(postRepository).findBySearch("test", new String[0], 10, 5);
            assertTrue(response.isHasPrev());
            assertTrue(response.isHasNext());
            assertEquals("Offset", 10, (3 - 1) * 5);
        }
    }
}
