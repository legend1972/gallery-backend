package com.gallery.api.prdct.dto;

import java.util.List;

import com.gallery.api.etc.dto.out.TagOutDto;
import com.gallery.api.file.dto.out.FileDtlsOutDto;
import com.gallery.api.prdct.dto.out.PrdctListOutDto;
import com.gallery.api.prdct.dto.out.PrdctStyleOutDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctListEtcBindingOutDto {
    private PrdctListOutDto prdctListOutDto;
    private List<PrdctStyleOutDto> prdctStyleOutDtoList;
    private List<TagOutDto> tagOutDtoList;
    private FileDtlsOutDto prdctFileNo;
}
