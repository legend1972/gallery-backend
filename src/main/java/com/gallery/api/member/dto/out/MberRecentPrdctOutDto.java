package com.gallery.api.member.dto.out;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MberRecentPrdctOutDto {
    private String mberRecentPrdctNo;   // 회원최근작품번호
    private String prdctListNo;         // 작품목록번호
    private String prdctNo;             // 작품번호
    private String mberNo;              // 회원번호
    private String trgetMberNo;         // 대상회원번호
    private LocalDateTime lastInqireDt; // 마지막조회일시
    private Integer inqireCo;           // 조회건수
    private String creatMberNo;         // 생성회원번호
    private LocalDateTime creatDt;      // 생성일시
    private String changeMberNo;        // 변경회원번호
    private LocalDateTime changeDt;     // 변경일시
}
