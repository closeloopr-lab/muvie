package com.shortreel.dto;
import java.util.List;

public class ContentPreferenceDto {
    public Integer menuId;
    public String menuName;
    public Integer sort;
    public List<String> labels; // real field is List<ContentPreferenceItem>; flattened to label names here
}
