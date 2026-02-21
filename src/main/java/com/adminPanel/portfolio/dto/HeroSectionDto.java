package com.adminPanel.portfolio.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class HeroSectionDto {
    private String greetingText;
    private String displayName;
    private List<String> titles;
    private String summary;
    private boolean hasResume;
}
