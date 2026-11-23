package com.evershine.EvershineServer.blogApi.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter @AllArgsConstructor @NoArgsConstructor
public class LightBlogResponseDto {
    private String title;
    private String slug;
    private String imageUrl;
    private LocalDateTime createdAt;
}
