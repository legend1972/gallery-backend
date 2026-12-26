package com.gallery.api.artist.dto;

import java.util.List;

import com.gallery.api.artist.dto.out.WritrInfoOutDto;
import com.gallery.api.artist.dto.out.WritrUrlOutDto;
import com.gallery.api.file.dto.out.FileDtlsOutDto;
import com.gallery.api.prdct.dto.out.PrdctActOutDto;
import com.gallery.api.prdct.dto.out.PrdctListOutDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WritrProfileBindingOutDto {
    private WritrInfoOutDto writrInfoOutDto;
    private List<PrdctActOutDto> prdctActOutDtoList;
    private List<WritrUrlOutDto> writrUrlOutDtoList;
    private List<PrdctListOutDto> prdctListOutDtoList;
    private FileDtlsOutDto writrFileDtlsOutDto;
    private List<FileDtlsOutDto> prdctFileDtlsOutDtoList;
    private int artsLikeCnt;
}
