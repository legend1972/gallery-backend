package com.gallery.api.etc.controller;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gallery.api.common.ArtistService;
import com.gallery.api.etc.dto.in.AnswerInDto;
import com.gallery.api.etc.dto.in.AnswerSttemntInDto;
import com.gallery.api.etc.dto.out.AnswerOutDto;
import com.gallery.api.etc.service.AnswerService;
import com.gallery.api.etc.service.AnswerSttemntService;
import com.gallery.api.member.dto.out.MberInfoOutDto;
import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;
import com.gallery.api.prdct.service.UserRespnsProcessDtlsService;
import com.gallery.commn.ApiResponse;
import com.gallery.commn.ErrorCode;
import com.gallery.commn.StcCommVari;
import com.gallery.commn.exception.CustomException;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/answer/sttemnt")
@RequiredArgsConstructor
public class AnswerSttemntController {
    private final AnswerSttemntService answerSttemntService;

    private final AnswerService answerService;

    private final UserRespnsProcessDtlsService userRespnsProcessDtlsService;

    private final ArtistService artistService;

    /**
     * 댓글 신고 등록
     * @param answerSttemntInDto
     * @param session
     * @return
     */
    @PutMapping("/regist")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> registAnswerSttemnt(@RequestBody AnswerSttemntInDto answerSttemntInDto, HttpSession session) {
        /******************************
         * 세션 정보 취득
        ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto) session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }

        /******************************
         * 작가회원인 경우 작가회원번호 리턴, 그렇지 않으면 일반회원번호 리턴
         ******************************/
        String mberNo = artistService.getMberNo(mberInfoOutDto.getMberNo(), mberInfoOutDto.getMberSbscrbTyCode());

        answerSttemntInDto.setProcessSttusCode(StcCommVari.PROCESS_STTUS_PEND);
        answerSttemntInDto.setMberNo(mberNo);
        answerSttemntInDto.setCreatMberNo(mberInfoOutDto.getMberNo());
        answerSttemntInDto.setChangeMberNo(mberInfoOutDto.getMberNo());

        answerSttemntService.createAnswerSttemnt(answerSttemntInDto);

        if(ObjectUtils.nullSafeEquals("Y", answerSttemntInDto.getHideAt())) {
            // /******************************
            //  * 댓글 번호로 댓글 상태 변경
            //  ******************************/
            // int cnt = answerService.chgAnswerByAnswerNo(AnswerInDto
            //     .builder()
            //         .answerNo(answerSttemntInDto.getAnswerNo())
            //         .answerSttusCode(StcCommVari.ANSWER_STTUS_STTE)
            //         .changeMberNo(mberInfoOutDto.getMberNo())
            //     .build());
    
            // if(cnt == 0) {
            //     throw new CustomException(ErrorCode.ANSWER_NOT_FOUND);
            // }

            /******************************
             * 댓글 번호로 댓글 조회
             ******************************/
            AnswerOutDto answerOutDto = Optional.ofNullable(answerService.getAnswerByAnswerNo(answerSttemntInDto.getAnswerNo())).orElseThrow(() -> new CustomException(ErrorCode.ANSWER_NOT_FOUND));

            /******************************
             * 사용자반응처리내역 등록 (댓글 신고))
             ******************************/
            ObjectMapper mapper = new ObjectMapper();
            String trgetIdntfr = mapper.writeValueAsString(
                Map.of(
                    "answerNo", answerSttemntInDto.getAnswerNo()
            ));

            userRespnsProcessDtlsService.createUserRespnsProcessDtls(UserRespnsProcessDtlsInDto
                .builder()
                    .mberNo(mberNo)  //댓글 신고한 회원 번호
                    .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                    .trgetMberNo(answerOutDto.getAnswerMberNo()) //댓글 작성한 회원 번호
                    .trgetIdntfr(trgetIdntfr)
                    .heartProcessCode(StcCommVari.HEART_PROCESS_WRTR)
                    .userRespnsCode(StcCommVari.USER_RESPNS_HIDE)
                    .creatMberNo(mberInfoOutDto.getMberNo())
                    .changeMberNo(mberInfoOutDto.getMberNo())
                .build()
            );
        }

        return ResponseEntity.ok(ApiResponse.success("댓글신고 등록 정상 처리했습니다.", null));
    }
}
