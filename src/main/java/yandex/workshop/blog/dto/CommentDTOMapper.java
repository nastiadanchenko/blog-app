package yandex.workshop.blog.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import yandex.workshop.blog.entity.Comment;

@Mapper
public interface CommentDTOMapper {
    CommentDTOMapper INSTANCE = org.mapstruct.factory.Mappers.getMapper(CommentDTOMapper.class);

    @Mappings({
        @Mapping(target = "postId", source = "postId"),
        @Mapping(target = "text", source = "text"),
        @Mapping(target = "id", source = "id")
    })
    Comment toEntity(CommentDTO dto);

    @Mappings({
        @Mapping(target = "postId", source = "postId"),
        @Mapping(target = "text", source = "text"),
        @Mapping(target = "id", source = "id")
    })
    CommentDTO toDTO(Comment entity);
}
