package yandex.workshop.blog.dto;

import javax.annotation.processing.Generated;
import yandex.workshop.blog.entity.Comment;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-06T17:21:18+0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Microsoft)"
)
public class CommentDTOMapperImpl implements CommentDTOMapper {

    @Override
    public Comment toEntity(CommentDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Comment comment = new Comment();

        comment.setPostId( dto.getPostId() );
        comment.setText( dto.getText() );
        comment.setId( dto.getId() );

        return comment;
    }

    @Override
    public CommentDTO toDTO(Comment entity) {
        if ( entity == null ) {
            return null;
        }

        CommentDTO commentDTO = new CommentDTO();

        commentDTO.setPostId( entity.getPostId() );
        commentDTO.setText( entity.getText() );
        commentDTO.setId( entity.getId() );

        return commentDTO;
    }
}
