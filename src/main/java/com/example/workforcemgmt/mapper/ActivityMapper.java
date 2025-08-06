package com.example.workforcemgmt.mapper;

import com.example.workforcemgmt.dto.ActivityDto;
import com.example.workforcemgmt.model.Activity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ActivityMapper {
    ActivityDto toDto(Activity activity);
}
