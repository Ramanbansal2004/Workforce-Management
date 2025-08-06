package com.example.workforcemgmt.dto;

import lombok.Data;

@Data
public class AddCommentRequest {
    private Long staffId;
    private String text;
}
