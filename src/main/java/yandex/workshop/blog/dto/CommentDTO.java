package yandex.workshop.blog.dto;

public record CommentDTO(
    Long id,
    Long postId,
    String text
) {}
