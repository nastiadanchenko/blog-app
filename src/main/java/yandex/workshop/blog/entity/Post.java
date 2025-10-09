package yandex.workshop.blog.entity;

import java.util.List;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Table("posts")
public class Post {

    @Id
    @Column("id")
    private Long id;

    @Column("title")
    private String title;

    @Column("text")
    private String text;

    @Column("tags")
    private List<String> tags;

    @Column("likes_count")
    private Integer likesCount;

    @Column("comment_count")
    private Integer commentsCount;

    @Column("image")
    private byte[] image;

}
