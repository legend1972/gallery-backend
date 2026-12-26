package com.gallery.api.etc.dto.in;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WrterSttemntInDto {
    private String wrterSttemntNo;       // 작성자신고번호
    private String sttemntMberNo;        // 신고회원번호
    private String trgetMberNo;          // 대상회원번호
    private LocalDateTime rceptDt;       // 접수일시
    private String wrterSttemntResnCode; // 작성자신고사유코드
    private String detailResn;           // 상세사유
    private String processSttusCode;     // 처리상태코드
    private String processResultCode;   // 처리결과코드
    private String processCn;            // 처리내용
    private LocalDateTime processComptDt;// 처리완료일시
    private String processMberNo;        // 처리회원번호
    private String creatMberNo;          // 생성회원번호
    private LocalDateTime creatDt;       // 생성일시
    private String changeMberNo;         // 변경회원번호
    private LocalDateTime changeDt;      // 변경일시

    private String hideAt; //숨김 여부
}
