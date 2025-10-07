package yandex.workshop.blog.controller;

import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import yandex.workshop.blog.dto.CommentDTO;
import yandex.workshop.blog.dto.PostDTO;
import yandex.workshop.blog.dto.PostListResponseDTO;
import yandex.workshop.blog.entity.Comment;
import yandex.workshop.blog.service.PostService;

@RestController
@RequestMapping("api/posts")
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("")
    public ResponseEntity<PostListResponseDTO> getAllPosts(@RequestParam("search") String search,
                                                           @RequestParam("pageNumber") int pageNumber,
                                                           @RequestParam("pageSize") int pageSize) {

        return ResponseEntity.ok(postService.searchPosts(search, pageNumber, pageSize));
    }

    @PostMapping("")
    public ResponseEntity<PostDTO> createPost(@RequestBody PostDTO postDTO) {
        return ResponseEntity.ok()
            .body(postService.savePost(postDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> getPost(@PathVariable("id") Long id) {

        return ResponseEntity.ok(postService.getPostById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDTO> updatePost(@PathVariable("id") Long id,
                                              @RequestBody PostDTO postDTO) {
        return ResponseEntity.ok()
            .body(postService.updatePost(postDTO, id));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable("id") Long id) {
        postService.deletePostById(id);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/{id}/likes")
    public ResponseEntity<Integer> likePost(@PathVariable("id") Long id) {
        return ResponseEntity.ok()
            .body(postService.incrementLike(id));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentDTO>>getPostComments(@PathVariable("id") Long postId) {
        return ResponseEntity.ok()
            .body(postService.getCommentsByPostId(postId));
    }

    @GetMapping("/{id}/comments/{commentId}")
    public ResponseEntity<CommentDTO> getPostCommentById(@PathVariable("id") Long postId,
                                                      @PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok()
            .body(postService.getCommentById(commentId));
    }


    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentDTO> addCommentToPost(@PathVariable("id") String postId,
                                                    @RequestBody CommentDTO comment) {
        Long id = Long.parseLong(postId);
        return ResponseEntity.ok()
            .body(postService.addCommentToPost(id, comment));
    }

    @PutMapping("/{id}/comments/{commentId}")
    public ResponseEntity<CommentDTO> updateComment(@PathVariable("id") Long postId,
                                                    @PathVariable("commentId") Long commentId,
                                                    @RequestBody CommentDTO commentDTO) {
        return ResponseEntity.ok()
            .body(postService.updateComment(postId, commentId, commentDTO));
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable("id") Long postId,
                                              @PathVariable("commentId") Long commentId) {
        postService.deleteComment(postId, commentId);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getPostImage(@PathVariable("id") Long postId) {
        byte[] imageBytes = postService.getPostImage(postId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);

        if( imageBytes == null || imageBytes.length == 0) {
            return ResponseEntity.ok().build();
        }

        return ResponseEntity.ok()
            .headers(headers)
            .body(imageBytes);
    }

    @PutMapping(value = "/{id}/image",
                consumes = {"multipart/form-data"})
    public ResponseEntity<Void> updatePostImage(@PathVariable("id") Long id,
                                                @RequestParam("image") MultipartFile imageFile) {
        postService.updatePostImage(id, imageFile);
        return ResponseEntity.ok().build();
    }
}
