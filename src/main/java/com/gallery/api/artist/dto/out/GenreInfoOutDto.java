package com.gallery.api.artist.dto.out;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenreInfoOutDto {
    /** 장르번호 */
    private String genreNo;

    /** 순번 */
    private Integer sn;

    /** 회원번호 */
    private String mberNo;

    /** 장르코드 */
    private String genreCode;

    /** 생성회원번호 */
    private String creatMberNo;

    /** 생성일시 */
    private LocalDateTime creatDt;

    /** 변경회원번호 */
    private String changeMberNo;

    /** 변경일시 */
    private LocalDateTime changeDt;
}
