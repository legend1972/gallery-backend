package com.gallery.api.prdct.dto;

import java.util.List;

import com.gallery.api.codes.dto.in.CmmCdInDto;
import com.gallery.api.prdct.dto.in.PrdctListInDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctListEtcBindingInDto {
    private PrdctListInDto prdctListInDto;
    private List<CmmCdInDto> styleList;
    private List<String> tagList;
    private String inqireMberNo;
}
