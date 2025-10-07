package yandex.workshop.blog.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import lombok.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import yandex.workshop.blog.dto.CommentDTO;
import yandex.workshop.blog.dto.CommentDTOMapper;
import yandex.workshop.blog.dto.PostDTO;
import yandex.workshop.blog.dto.PostDTOMapper;
import yandex.workshop.blog.dto.PostListResponseDTO;
import yandex.workshop.blog.entity.Comment;
import yandex.workshop.blog.entity.Post;
import yandex.workshop.blog.repo.CommentRepository;
import yandex.workshop.blog.repo.PostRepository;

@Service
public class PostService {
    private static final int TEXT_PREVIEW_LENGTH = 128;
    public final PostRepository postRepository;

    public final CommentRepository commentRepository;

    public PostService(PostRepository postRepository, CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public PostDTO getPostById(@NonNull Long id) {
        Post post = postRepository.findById(id).orElseThrow(() ->
            new IllegalArgumentException("No post with id " + id));
        return PostDTOMapper.INSTANCE.toDTO(post);
    }

    public PostDTO savePost(@NonNull PostDTO postDTO) {
        Post post = PostDTOMapper.INSTANCE.toEntity(postDTO);
        post.setLikesCount(0);
        post.setCommentsCount(0);
        Post newPost = postRepository.save(post);

        return PostDTOMapper.INSTANCE.toDTO(newPost);
    }

    public PostDTO updatePost(@NonNull PostDTO postDTO, @NonNull Long postId) {
        Post post = postRepository.findById(postId).orElseThrow(() ->
            new IllegalArgumentException("No post with id " + postId));
        post.setTitle(postDTO.getTitle());
        post.setText(postDTO.getText());
        post.setTags(postDTO.getTags());

        Post newPost = postRepository.save(post);
        return PostDTOMapper.INSTANCE.toDTO(newPost);
    }

    public void deletePostById(@NonNull Long id) {
        commentRepository.deleteAllByPostId(id);
        postRepository.deleteById(id);
    }

    public Integer incrementLike(Long id) {
        Post post = postRepository.findById(id).orElseThrow(() ->
            new IllegalArgumentException("No post with id " + id));
        post.setLikesCount(post.getLikesCount() + 1);

        postRepository.incrementLickCount(id, post.getLikesCount());
        return post.getLikesCount();
    }

    public void incrementCommentCount(Long id) {
        Post post = postRepository.findById(id).orElseThrow(() ->
            new IllegalArgumentException("No post with id " + id));
        post.setCommentsCount(post.getCommentsCount() + 1);

        postRepository.incrementCommentCount(id, post.getCommentsCount());
    }

    public List<CommentDTO> getCommentsByPostId(Long postId) {

        return commentRepository.findAllByPostId(postId)
            .stream()
            .map(CommentDTOMapper.INSTANCE::toDTO)
            .collect(Collectors.toList());
    }

    public CommentDTO getCommentById(Long commentId) {
        return CommentDTOMapper.INSTANCE.toDTO(
            commentRepository.findById(commentId).orElseThrow(() ->
            new IllegalArgumentException("No comment with id " + commentId)));
    }

    public CommentDTO addCommentToPost(@NonNull Long postId, @NonNull CommentDTO commentDTO) {
        if (!commentDTO.postId.equals(postId)) {
            throw new IllegalArgumentException("Post id in path and in body must be the same");
        }
        Post post = postRepository.findById(postId).orElseThrow(() ->
            new IllegalArgumentException("No post with id " + postId));

        Comment newComment = commentRepository.save(CommentDTOMapper.INSTANCE.toEntity(commentDTO));

        incrementCommentCount(postId); // This seems like a mistake, should be incrementCommentCount or similar
        return CommentDTOMapper.INSTANCE.toDTO(newComment);
    }

    public CommentDTO updateComment(@NonNull Long postId, @NonNull Long commentId, @NonNull CommentDTO commentDTO) {

        Comment comment = commentRepository.save(CommentDTOMapper.INSTANCE.toEntity(commentDTO));
        return CommentDTOMapper.INSTANCE.toDTO(comment);
    }

    public void deleteComment(@NonNull Long postId, @NonNull Long commentId) {

        commentRepository.deleteById(commentId);
    }

    @Transactional(readOnly = true)
    public byte[] getPostImage(@NonNull Long postId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new NoSuchElementException("Post not found with id: " + postId));
        return post.getImage();

    }

    public void updatePostImage(Long postId, MultipartFile imageFile) {
        try {
            postRepository.updateImageById(postId, imageFile.getBytes());
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to read uploaded image", e);
        }
    }

    public PostListResponseDTO searchPosts(String search, int pageNumber, int pageSize) {
        List<String> tags = new ArrayList<>();
        StringBuilder titleSearch = new StringBuilder();

        Arrays.stream(search.trim().split("\\s+")).forEach(word -> {
            if (word.startsWith("#") && word.length() > 1) {
                tags.add(word.substring(1).toLowerCase());
            } else if (!word.isBlank()) {
                if (titleSearch.length() > 0) {
                    titleSearch.append(" ");
                }
                titleSearch.append(word.toLowerCase());
            }
        });

        long totalCount = postRepository.countBySearch(titleSearch.toString(), tags.toArray(new String[0]));
        int lastPage = (int) Math.ceil((double) totalCount / pageSize);

        boolean hasPrev = pageNumber > 1;
        boolean hasNext = pageNumber < lastPage;
        int offset = (pageNumber - 1) * pageSize;

        List<Post> posts = postRepository.findBySearch(titleSearch.toString(), tags.toArray(new String[0]),  offset, pageSize);

        List<PostDTO> postDTOs = posts.stream()
            .map(PostDTOMapper.INSTANCE::toDTO)
            .peek(postDTO -> postDTO.setText(shortenText(postDTO.getText())))
            .collect(Collectors.toList());

        PostListResponseDTO response = new PostListResponseDTO();
        response.setPosts(postDTOs);
        response.setHasPrev(hasPrev);
        response.setHasNext(hasNext);
        response.setLastPage(lastPage);

        return response;
    }

    private String shortenText(String text) {
        if (text == null) {
            return "";
        }
        if (text.length() <= TEXT_PREVIEW_LENGTH) {
            return text;
        }
        return text.substring(0, TEXT_PREVIEW_LENGTH) + "…";
    }
}
