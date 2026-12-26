package com.gallery.api.artist.dto;

import java.util.List;

import com.gallery.api.artist.dto.in.GenreInfoInDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenreInfoBindingDto {
    private String genreNo;
    private List<GenreInfoInDto> genreList;
}
