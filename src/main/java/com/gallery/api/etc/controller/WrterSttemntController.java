package com.gallery.api.etc.controller;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gallery.api.common.ArtistService;
import com.gallery.api.etc.dto.in.WrterSttemntAnswerInDto;
import com.gallery.api.etc.dto.in.WrterSttemntInDto;
import com.gallery.api.etc.dto.out.AnswerOutDto;
import com.gallery.api.etc.service.AnswerService;
import com.gallery.api.etc.service.WrterSttemntAnswerService;
import com.gallery.api.etc.service.WrterSttemntService;
import com.gallery.api.member.dto.out.MberInfoOutDto;
import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;
import com.gallery.api.prdct.service.UserRespnsProcessDtlsService;
import com.gallery.commn.ApiResponse;
import com.gallery.commn.ErrorCode;
import com.gallery.commn.StcCommVari;
import com.gallery.commn.exception.CustomException;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/wrter/sttemnt")
@RequiredArgsConstructor
public class WrterSttemntController {
    private final WrterSttemntService wrterSttemntService;

    private final WrterSttemntAnswerService wrterSttemntAnswerService;

    private final ArtistService artistService;

    private final AnswerService answerService;

    private final UserRespnsProcessDtlsService userRespnsProcessDtlsService;
    
    /**
     * 작성자 신고 처리
     * 1. 댓글 리스트 조회
     * 2. 작성자신고 등록 및 작성자신고번호 조회
     * 3. 작성자신고댓글 등록
     * 4. 사용자반응처리내역 등록
     * @param iSttemntInDto
     * @param session
     * @return
     */
    @PostMapping("/regist")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> registWrterSttemnt(@RequestBody WrterSttemntInDto iSttemntInDto, HttpSession session) {
        if(iSttemntInDto == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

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

        /******************************
         * 댓글 리스트 조회
        ******************************/
        String trgetMberNo = iSttemntInDto.getTrgetMberNo();
        List<AnswerOutDto> answerOutDtoList = answerService.getListAnswerByAnswerMberNoAndEtc(trgetMberNo, StcCommVari.ANSWER_STTUS_NORM)
            .stream()
            .sorted(Comparator.comparing(AnswerOutDto::getWritngDt))
            .toList();

        if(answerOutDtoList.size() == 0) {
            throw new CustomException(ErrorCode.ANSWER_NOT_FOUND);
        }

        iSttemntInDto.setSttemntMberNo(mberNo);
        iSttemntInDto.setProcessSttusCode(StcCommVari.PROCESS_STTUS_PEND);
        iSttemntInDto.setChangeMberNo(mberInfoOutDto.getMberNo());
        iSttemntInDto.setCreatMberNo(mberInfoOutDto.getMberNo());

        /******************************
         * 작성자신고 등록 및 작성자신고번호 조회
        ******************************/
        String wrterSttemntNo = wrterSttemntService.createWrterSttemnt(iSttemntInDto);
        for(AnswerOutDto answerOutDto : answerOutDtoList) {
            /******************************
             * 작성자신고댓글 등록
            ******************************/
            wrterSttemntAnswerService.createWrterSttemntAnswer(WrterSttemntAnswerInDto
                .builder()
                    .wrterSttemntNo(wrterSttemntNo)
                    .answerNo(answerOutDto.getAnswerNo())
                    .creatMberNo(mberInfoOutDto.getMberNo())
                    .changeMberNo(mberInfoOutDto.getMberNo())
                .build()
            );
        }
        
        if(ObjectUtils.nullSafeEquals("Y", iSttemntInDto.getHideAt())) {
            /******************************
             * 사용자반응처리내역 등록
            ******************************/
            userRespnsProcessDtlsService.createUserRespnsProcessDtls(UserRespnsProcessDtlsInDto
                .builder()
                    .mberNo(mberNo)
                    .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                    .trgetMberNo(trgetMberNo)
                    .trgetIdntfr(null)
                    .heartProcessCode(StcCommVari.HEART_PROCESS_WRTR)
                    .userRespnsCode(StcCommVari.USER_RESPNS_HIDE)
                    .creatMberNo(mberInfoOutDto.getMberNo())
                    .changeMberNo(mberInfoOutDto.getMberNo())
                .build()
            );
        }

        return ResponseEntity.ok(ApiResponse.success("작성자 신고 처리했습니다.", null));
    }
}
