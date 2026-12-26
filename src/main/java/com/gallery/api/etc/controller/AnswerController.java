package com.gallery.api.etc.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gallery.api.common.ArtistService;
import com.gallery.api.etc.dto.in.AnswerInDto;
import com.gallery.api.etc.dto.out.AnswerOutDto;
import com.gallery.api.etc.service.AnswerService;
import com.gallery.api.member.dto.out.MberInfoOutDto;
import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;
import com.gallery.api.prdct.service.UserRespnsProcessDtlsService;
import com.gallery.commn.ApiResponse;
import com.gallery.commn.ErrorCode;
import com.gallery.commn.StcCommVari;
import com.gallery.commn.exception.CustomException;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RequestMapping("/api/answer")
@RestController
@RequiredArgsConstructor
public class AnswerController {
    private final AnswerService answerService;

    private final ArtistService artistService;

    private final UserRespnsProcessDtlsService userRespnsProcessDtlsService;

    /**
     * 댓글 등록
     * @param answerInDto
     * @param session
     * @return
     */
    @PostMapping("/regist")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> registAnswer(@RequestBody AnswerInDto answerInDto, HttpSession session) {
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

        answerInDto.setAnswerMberNo(mberNo);
        answerInDto.setAnswerSttusCode(StcCommVari.ANSWER_STTUS_NORM);
        answerInDto.setCreatMberNo(mberInfoOutDto.getMberNo());
        answerInDto.setChangeMberNo(mberInfoOutDto.getMberNo());

        /******************************
         * 댓글 등록
         ******************************/
        answerService.createAnswer(answerInDto);

        return ResponseEntity.ok(ApiResponse.success("댓글 등록에 성공했습니다.", null));
    }

    /**
     * 댓글 삭제
     * 1. 댓글 번호로 댓글 상태 변경
     * 2. 사용자반응처리내역 만료 처리
     * @param answerNo
     * @param answerMberNo
     * @param session
     * @return
     */
    @DeleteMapping("/del/{answerNo}/{answerMberNo}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> delAnswerEtc(@PathVariable String answerNo, @PathVariable String answerMberNo, HttpSession session) {
        /******************************
         * 세션 정보 취득
        ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto) session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }
        
        /******************************
         * 댓글 번호로 댓글 상태 변경
         ******************************/
        int cnt = answerService.chgAnswerByAnswerNo(AnswerInDto
            .builder()
                .answerNo(answerNo)
                .answerSttusCode(StcCommVari.ANSWER_STTUS_DELE)
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build());

        if(cnt == 0) {
            throw new CustomException(ErrorCode.ANSWER_NOT_FOUND);
        }

        /******************************
         * 사용자반응처리내역 만료 처리
         ******************************/
        userRespnsProcessDtlsService.chgListUserRespnsProcessDtls(UserRespnsProcessDtlsInDto
            .builder()
                .heartProcessCode(StcCommVari.HEART_PROCESS_CMNT)
                .userRespnsCode(StcCommVari.USER_RESPNS_LIKE)
                .trgetMberNo(answerMberNo)
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build(), answerNo);

        return ResponseEntity.ok(ApiResponse.success("댓글 정상 삭제 처리되었습니다.", null));
    }

    /**
     * 댓글 변경
     * @param answerInDto
     * @param session
     * @return
     */
    @PutMapping("/change")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> changeAnswer(@RequestBody AnswerInDto answerInDto, HttpSession session) {
        /******************************
         * 세션 정보 취득
        ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto) session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }

        answerInDto.setChangeMberNo(mberInfoOutDto.getMberNo());

        /******************************
         * 댓글 번호로 댓글 변경
         ******************************/
        int cnt = answerService.chgAnswerByAnswerNo(answerInDto);

        if(cnt == 0) {
            throw new CustomException(ErrorCode.ANSWER_NOT_FOUND);
        }

        return ResponseEntity.ok(ApiResponse.success("댓글 변경 처리되었습니다.", null));
    }

    /**
     * 댓글 중 가장 최근 자료 조회
     * @param answerMberNo
     * @return
     */
    @GetMapping("/{answerMberNo}")
    public ResponseEntity<ApiResponse<AnswerOutDto>> getAnswerRecentInfo(@PathVariable String answerMberNo) {
        if(answerMberNo == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        return ResponseEntity.ok(ApiResponse.success("댓글 중 가장 최근 자료 조회 완료했습니다.", answerService.getListAnswerByAnswerMberNoAndEtc(answerMberNo, StcCommVari.ANSWER_STTUS_NORM)
            .stream()
            .sorted(Comparator.comparing(AnswerOutDto::getWritngDt).reversed())
            .findFirst()
            .orElse(null)));
    }
}
