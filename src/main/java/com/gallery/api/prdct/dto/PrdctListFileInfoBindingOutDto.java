package com.gallery.api.prdct.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctListFileInfoBindingOutDto {
    // 작품목록번호
    private String prdctListNo;

    // 작품번호
    private String prdctNo;

    // 회원번호
    private String mberNo;

    // 파일URL
    private String fileUrl;
}
