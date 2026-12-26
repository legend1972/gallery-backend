package com.gallery.api.artist.dto;

import java.util.List;

import com.gallery.api.prdct.dto.out.PrdctListOutDto;
import com.gallery.api.prdct.dto.out.UserRespnsProcessDtlsOutDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WritrPrdctEtcBindingOutDto {
    private int prdctCo; //작품 건수
    private int likeCo; //좋아요 건수
    private int flwwCo; //팔로워 건수
    private String flwwAt; //팔로워 여부
    List<PrdctListOutDto> prdctListOutDtoList;
    UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto;
}
