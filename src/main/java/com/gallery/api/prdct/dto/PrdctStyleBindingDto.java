package com.gallery.api.prdct.dto;

import java.util.List;

import com.gallery.api.prdct.dto.in.PrdctStyleInDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctStyleBindingDto {
    String prdctStyleNo;
    List<PrdctStyleInDto> prdctStyleInDtoList;
}
