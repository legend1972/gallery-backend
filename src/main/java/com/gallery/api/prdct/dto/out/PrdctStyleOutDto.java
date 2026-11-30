package com.gallery.api.prdct.dto.out;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctStyleOutDto {
    private String prdctStyleNo;       // 작품스타일번호
    private Integer sn;                // 순번
    private String prdctListNo;        // 작품목록번호
    private String prdctNo;            // 작품번호
    private String mberNo;             // 회원번호
    private String styleCode;          // 스타일코드
    private String cstmrStyleNm;       // 고객스타일명
    private String creatMberNo;        // 생성회원번호
    private LocalDateTime creatDt;     // 생성일시
    private String changeMberNo;       // 변경회원번호
    private LocalDateTime changeDt;    // 변경일시
}
