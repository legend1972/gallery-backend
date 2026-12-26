package com.gallery.api.prdct.dto;

import java.util.List;

import com.gallery.api.artist.dto.out.WritrInfoOutDto;
import com.gallery.api.etc.dto.out.AnswerOutDto;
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
    private WritrInfoOutDto writrInfoOutDto;
    private PrdctListOutDto prdctListOutDto;
    private List<PrdctStyleOutDto> prdctStyleOutDtoList;
    private List<TagOutDto> tagOutDtoList;
    private FileDtlsOutDto prdctFileNo;
    private FileDtlsOutDto writrFileDtlsOutDto;
    private List<PrdctListOutDto> prdctListFileInfoList;
    private int likeCnt;
    private String recomendAt;
    private String likedAt;
    private List<AnswerOutDto> answerOutDtoList;
}
