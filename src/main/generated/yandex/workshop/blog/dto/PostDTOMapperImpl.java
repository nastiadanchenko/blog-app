package yandex.workshop.blog.dto;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import yandex.workshop.blog.entity.Post;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-04T19:48:51+0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Microsoft)"
)
public class PostDTOMapperImpl implements PostDTOMapper {

    @Override
    public PostDTO toDTO(Post entity) {
        if ( entity == null ) {
            return null;
        }

        PostDTO postDTO = new PostDTO();

        postDTO.setId( entity.getId() );
        postDTO.setTitle( entity.getTitle() );
        postDTO.setText( entity.getText() );
        postDTO.setLickCount( entity.getLickCount() );
        postDTO.setCommentCount( entity.getCommentCount() );
        List<String> list = entity.getTags();
        if ( list != null ) {
            postDTO.setTags( new ArrayList<String>( list ) );
        }

        return postDTO;
    }

    @Override
    public Post toEntity(PostDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Post post = new Post();

        post.setId( dto.getId() );
        post.setTitle( dto.getTitle() );
        post.setText( dto.getText() );
        post.setLickCount( dto.getLickCount() );
        post.setCommentCount( dto.getCommentCount() );
        List<String> list = dto.getTags();
        if ( list != null ) {
            post.setTags( new ArrayList<String>( list ) );
        }

        return post;
    }
}
