package com.gallery.api.ntcn.dto.out;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NtcnInfoOutDto {
    private String ntcnNo;            // 알림번호
    private String ntcnTyCode;        // 알림유형코드
    private String sj;                // 제목
    private String cn;                // 내용
    private String trgetMberNo;       // 대상회원번호
    private String trgetTyCode;       // 대상유형코드
    private String trgetIdntfr;       // 대상식별자(JSON 문자열)
    private LocalDateTime ntcnEndDt;  // 알림만료일시
    private LocalDateTime registDt;   // 등록일시
    private String useAt;             // 사용여부
    private String creatMberNo;       // 생성회원번호
    private LocalDateTime creatDt;    // 생성일시
    private String changeMberNo;      // 변경회원번호
    private LocalDateTime changeDt;   // 변경일시
}
