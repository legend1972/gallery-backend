package com.gallery.api.prdct.dto;

import java.util.List;

import com.gallery.api.file.dto.out.FileDtlsOutDto;
import com.gallery.api.prdct.dto.out.InsttAuspcOutDto;
import com.gallery.api.prdct.dto.out.PrdctActOutDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctActEtcBindingOutDto {
    private PrdctActOutDto prdctActOutDto;
    private List<InsttAuspcOutDto> insttAuspcOutDtoList;
    private FileDtlsOutDto reprsntPrdctFileDtls; //작품활동의 대표작품 파일
    private List<FileDtlsOutDto> actTyFileDtlsList; //작품활동의 활동유형 파일 리스트
    private List<FileDtlsOutDto> insttAuspcFileDtlsList; //기관주최의 대표 파일 리스트
}
