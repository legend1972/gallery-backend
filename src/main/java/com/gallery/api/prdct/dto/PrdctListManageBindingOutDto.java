package com.gallery.api.prdct.dto;

import java.util.List;

import com.gallery.api.file.dto.out.FileDtlsOutDto;
import com.gallery.api.prdct.dto.out.PrdctListOutDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrdctListManageBindingOutDto {
    private List<PrdctListOutDto> prdctListOutDtoList;
    private List<FileDtlsOutDto> fileDtlsOutDtoList;
    private List<Integer> likeCoList;
    private List<Integer> flwwCoList;
    private Integer prdctRegMaxCnt;
    private Integer prdctRegMaxReprsntCount;
}
