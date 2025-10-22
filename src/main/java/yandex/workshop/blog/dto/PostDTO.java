package yandex.workshop.blog.dto;

import java.util.List;
 public record PostDTO(
    Long id,
    String title,
    String text,
    List<String> tags,
    Integer likesCount,
    Integer commentsCount
) {}