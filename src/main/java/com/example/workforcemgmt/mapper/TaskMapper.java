package com.example.workforcemgmt.mapper;

import com.example.workforcemgmt.dto.TaskDto;
import com.example.workforcemgmt.model.Task;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { CommentMapper.class, ActivityMapper.class })
public interface TaskMapper {
    TaskDto toDto(Task task);
}
