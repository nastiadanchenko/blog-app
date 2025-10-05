package yandex.workshop.blog.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PostListResponseDTO {
    private List<PostDTO> posts;
    private boolean hasPrev;
    private boolean hasNext;
    private int lastPage;
}
