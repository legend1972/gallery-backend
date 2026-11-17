package com.gallery.api.prdct.dto;

import java.util.List;

import com.gallery.api.file.dto.out.FileDtlsOutDto;
import com.gallery.api.prdct.dto.out.PrdctActOutDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctActBindingOutDto {
    private List<PrdctActOutDto> prdctActOutDtoList;
    private List<FileDtlsOutDto> fileDtlsOutDtoList;
}
