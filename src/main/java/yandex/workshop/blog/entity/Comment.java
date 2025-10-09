package yandex.workshop.blog.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Table("comments")
public class Comment {

    @Id
    @Column("id")
    public Long id;

    @Column("post_id")
    public Long postId;

    @Column("text")
    public String text;
}
