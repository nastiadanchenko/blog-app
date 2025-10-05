package yandex.workshop.blog.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import yandex.workshop.blog.entity.Post;

@Mapper
public interface PostDTOMapper {

    PostDTOMapper INSTANCE = org.mapstruct.factory.Mappers.getMapper(PostDTOMapper.class);

    @Mappings({
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "title", source = "title"),
        @Mapping(target = "text", source = "text"),
        @Mapping(target = "lickCount", source = "lickCount"),
        @Mapping(target = "commentCount", source = "commentCount"),
        @Mapping(target = "tags", source = "tags")
    })
    PostDTO toDTO(Post entity);


    @Mappings({
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "title", source = "title"),
        @Mapping(target = "text", source = "text"),
        @Mapping(target = "lickCount", source = "lickCount"),
        @Mapping(target = "commentCount", source = "commentCount"),
        @Mapping(target = "tags", source = "tags"),
    })
    Post toEntity(PostDTO dto);
}
