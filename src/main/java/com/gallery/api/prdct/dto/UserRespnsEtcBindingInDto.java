package com.gallery.api.prdct.dto;

import com.gallery.api.etc.dto.in.AnswerInDto;
import com.gallery.api.prdct.dto.in.PrdctListInDto;
import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRespnsEtcBindingInDto {
    private UserRespnsProcessDtlsInDto userRespnsProcessDtlsInDto;
    private PrdctListInDto prdctListInDto;
    private AnswerInDto answerInDto;
}
