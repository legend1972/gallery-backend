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
public class UserRespnsProcessDtlsOutDto {
    private String processDtlsNo;           // 처리상세번호
    private String mberNo;                  // 회원번호
    private LocalDateTime beginDt;          // 시작일시
    private LocalDateTime endDt;            // 종료일시
    private String trgetMberNo;             // 대상회원번호
    private String trgetIdntfr;             // 대상식별자
    private String heartProcessCode;        // 하트처리코드
    private String userRespnsCode;          // 사용자응답코드
    private String creatMberNo;             // 생성회원번호
    private LocalDateTime creatDt;          // 생성일시
    private String changeMberNo;            // 변경회원번호
    private LocalDateTime changeDt;         // 변경일시
}
