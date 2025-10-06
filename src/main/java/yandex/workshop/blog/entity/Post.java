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
    private Long id;
    private String title;
    private String text;

    private List<String> tags;

    @Column("lick_count")
    private Integer likesCount;

    @Column("comment_count")
    private Integer commentsCount;

    private byte[] image;

}
