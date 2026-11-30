package com.gallery.api.etc.dto;

import java.util.List;

import com.gallery.api.etc.dto.in.TagInDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TagBindingDto {
    String tagNo;
    List<TagInDto> tagInDtoList;
}
