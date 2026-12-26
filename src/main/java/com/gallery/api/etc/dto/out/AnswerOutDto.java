package com.gallery.api.etc.dto.out;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerOutDto {
    private String answerNo;          // 댓글번호
    private String mberNo;            // 회원번호
    private String prdctListNo;       // 작품목록번호
    private String prdctNo;           // 작품번호
    private String answerMberNo;      // 댓글회원번호
    private String answerCn;          // 댓글내용
    private LocalDateTime writngDt;   // 작성일시
    private String answerSttusCode;   // 댓글상태코드
    private String creatMberNo;       // 생성회원번호
    private LocalDateTime creatDt;    // 생성일시
    private String changeMberNo;      // 변경회원번호
    private LocalDateTime changeDt;   // 변경일시

    private int likeCnt; //댓글 좋아요 건수
    private String likedAt; //댓글 좋아요 여부
    private String fileUrl; //댓글 단 회원의 사진
    private String ncnm; //댓글 단 회원의 이름
    private String processDtlsNo; //사용자반응처리내역 만료 처리를 위해 필요
    private String writrAt; //댓글 작가 여부
}
