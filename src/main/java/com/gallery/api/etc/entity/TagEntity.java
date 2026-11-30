package com.gallery.api.etc.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TagEntity {
    private String tagNo;              // 태그번호
    private Integer sn;                // 순번
    private String tagNm;              // 태그명
    private String creatMberNo;        // 생성회원번호
    private LocalDateTime creatDt;     // 생성일시
    private String changeMberNo;       // 변경회원번호
    private LocalDateTime changeDt;    // 변경일시
}
