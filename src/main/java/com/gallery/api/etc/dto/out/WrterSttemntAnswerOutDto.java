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
public class WrterSttemntAnswerOutDto {
    private String wrterSttemntNo;   // 작성자신고번호
    private String answerNo;         // 댓글번호
    private LocalDateTime registDt;  // 등록일시
    private String creatMberNo;      // 생성회원번호
    private LocalDateTime creatDt;   // 생성일시
    private String changeMberNo;     // 변경회원번호
    private LocalDateTime changeDt;  // 변경일시
}
