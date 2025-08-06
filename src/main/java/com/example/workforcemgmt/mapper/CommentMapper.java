package com.example.workforcemgmt.mapper;

import com.example.workforcemgmt.dto.CommentDto;
import com.example.workforcemgmt.model.Comment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CommentMapper {
    CommentDto toDto(Comment comment);
}
