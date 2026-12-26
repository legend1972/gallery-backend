package com.gallery.api.artist.dto;

import java.util.List;

import com.gallery.api.artist.dto.out.WritrInfoOutDto;
import com.gallery.api.artist.dto.out.WritrUrlOutDto;
import com.gallery.api.file.dto.out.FileDtlsOutDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WritrPrdctInfoBindingOutDto {
    private WritrInfoOutDto writrInfoOutDto;
    private FileDtlsOutDto writrFileDtlsOutDto;
    private List<FileDtlsOutDto> prdctFileDtlsOutDtoList;
    private WritrUrlOutDto writrUrlOutDto;
}
