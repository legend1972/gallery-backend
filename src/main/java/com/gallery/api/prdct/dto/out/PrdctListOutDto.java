package com.gallery.api.prdct.dto.out;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctListOutDto {
    // 작품목록번호
    private String prdctListNo;

    // 작품번호
    private String prdctNo;

    // 회원번호
    private String mberNo;

    // 등록일시
    private LocalDateTime registDt;

    // 작품파일번호
    private String prdctFileNo;

    // 제목
    private String sj;

    // 제작년도
    private String mnfctYear;

    // 카테고리코드
    private String ctgryCode;

    // 크기시작
    private BigDecimal mgBegin;

    // 크기종료
    private BigDecimal mgEnd;

    // 단위코드
    private String unitCode;

    // 제작기법
    private String mnfctTechnic;

    // 재료
    private String matrl;

    // 크기설명
    private String mgDc;

    // 작품설명
    private String prdctDc;

    // 태그번호
    private String tagNo;

    // 공개여부
    private String othbcAt;

    // 대표여부
    private String reprsntAt;

    // 사용여부
    private String useAt;

    // 생성회원번호
    private String creatMberNo;

    // 생성일시
    private LocalDateTime creatDt;

    // 변경회원번호
    private String changeMberNo;

    // 변경일시
    private LocalDateTime changeDt;

    // 처리상세번호 (사용자반응처리내역)
    private String processDtlsNo;

    private String recomendDtlsNo;

    // 파일URL
    private String fileUrl;

    // 좋아요 건수
    private int likeCnt;

    //신작 여부
    private String newAt;

    //좋아요 여부
    private String likeAt;
}
