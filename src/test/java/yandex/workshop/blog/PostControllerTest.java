package yandex.workshop.blog;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;
import yandex.workshop.blog.controller.PostController;
import yandex.workshop.blog.dto.CommentDTO;
import yandex.workshop.blog.dto.PostDTO;
import yandex.workshop.blog.service.PostService;

public class PostControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PostService postService;

    @InjectMocks
    private PostController postController;

    private ObjectMapper objectMapper;

    private PostDTO postDTO;
    private CommentDTO commentDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(postController).build();
        objectMapper = new ObjectMapper();


        postDTO = new PostDTO();
        postDTO.setId(1L);
        postDTO.setTitle("Hello");
        postDTO.setText("World");

        commentDTO = new CommentDTO();
        commentDTO.setId(1L);
        commentDTO.setText("Nice post!");
    }

    @Test
    @DisplayName("POST /api/posts — создание поста")
    void createPost_ShouldReturnCreatedPost() throws Exception {
        PostDTO dto = new PostDTO();
        dto.setId(1L);
        dto.setTitle("Hello");
        dto.setText("World");

        when(postService.savePost(any(PostDTO.class))).thenReturn(dto);

        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Hello"));
    }

    @Test
    @DisplayName("GET /api/posts/{id} — получение поста по id")
    void getPostById_ShouldReturnPost() throws Exception {
        PostDTO dto = new PostDTO();
        dto.setId(2L);
        dto.setTitle("Second post");
        when(postService.getPostById(2L)).thenReturn(dto);

        mockMvc.perform(get("/api/posts/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Second post"));
    }

    @Test
    void likePost_ShouldReturnLikeCount() throws Exception {
        when(postService.incrementLike(1L)).thenReturn(5);

        mockMvc.perform(post("/api/posts/1/likes"))
            .andExpect(status().isOk())
            .andExpect(content().string("5"));
    }

    @Test
    void getPostComments_ShouldReturnCommentsList() throws Exception {
        when(postService.getCommentsByPostId(1L)).thenReturn(List.of(new CommentDTO()));

        mockMvc.perform(get("/api/posts/1/comments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void addCommentToPost_ShouldReturnCommentDTO() throws Exception {
        when(postService.addCommentToPost(eq(1L), any(CommentDTO.class))).thenReturn(commentDTO);

        mockMvc.perform(post("/api/posts/1/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commentDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getPostImage_ShouldReturnImage() throws Exception {
        byte[] image = "fakeImage".getBytes();
        when(postService.getPostImage(1L)).thenReturn(image);

        mockMvc.perform(get("/api/posts/1/image"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_JPEG_VALUE));
    }

    @Test
    void updatePostImage_ShouldReturnOk() throws Exception {
        MockMultipartFile file = new MockMultipartFile("image", "image.jpg",
            MediaType.IMAGE_JPEG_VALUE, "imageContent".getBytes());

        doNothing().when(postService).updatePostImage(eq(1L), any(MultipartFile.class));

        mockMvc.perform(multipart("/api/posts/1/image")
                .file(file)
                .with(request -> { request.setMethod("PUT"); return request; }))
            .andExpect(status().isOk());
    }
}
