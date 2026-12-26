package com.gallery.api.prdct.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gallery.api.artist.dto.out.WritrInfoOutDto;
import com.gallery.api.artist.service.WritrInfoService;
import com.gallery.api.common.ArtistService;
import com.gallery.api.member.dto.out.MberInfoOutDto;
import com.gallery.api.member.dto.out.MberNtcnIemSetupOutDto;
import com.gallery.api.member.service.MberInfoService;
import com.gallery.api.member.service.MberNtcnIemSetupService;
import com.gallery.api.ntcn.dto.out.NtcnTyOutDto;
import com.gallery.api.ntcn.service.NtcnTyService;
import com.gallery.api.prdct.dto.UserRespnsEtcBindingInDto;
import com.gallery.api.prdct.dto.in.PrdctListInDto;
import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;
import com.gallery.api.prdct.dto.out.UserRespnsProcessDtlsOutDto;
import com.gallery.api.prdct.service.UserRespnsProcessDtlsService;
import com.gallery.commn.ApiResponse;
import com.gallery.commn.ErrorCode;
import com.gallery.commn.StcCommVari;
import com.gallery.commn.exception.CustomException;
import com.gallery.commn.utils.MessageUtil;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user/respns")
public class UserRespnsProcessDtlsController {
    private final UserRespnsProcessDtlsService userRespnsProcessDtlsService;

    private final ArtistService artistService;

    private final WritrInfoService writrInfoService;

    private final NtcnTyService ntcnTyService;

    private final MberNtcnIemSetupService mberNtcnIemSetupService;

    private final MberInfoService mberInfoService;

    private static Logger logger = LoggerFactory.getLogger(UserRespnsProcessDtlsController.class);

    /**
     * 사용자반응처리내역 변경
     * 1. 사용자반응처리내역 만료 처리
     * @param userRespnsEtcBindingInDto
     * @param session
     * @return
     */
    @PostMapping("/prdct/change")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> changeUserRespns(@RequestBody UserRespnsEtcBindingInDto userRespnsEtcBindingInDto, HttpSession session) {
        if(userRespnsEtcBindingInDto == null ||
            userRespnsEtcBindingInDto.getUserRespnsProcessDtlsInDto() == null ||
            userRespnsEtcBindingInDto.getUserRespnsProcessDtlsInDto().getProcessDtlsNo() == null) {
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
         * 사용자반응처리내역 만료 처리
         ******************************/
        userRespnsProcessDtlsService.changeUserRespnsProcessDtls(userRespnsEtcBindingInDto.getUserRespnsProcessDtlsInDto().getProcessDtlsNo(), mberInfoOutDto.getMberNo());

        return ResponseEntity.ok(ApiResponse.success("사용자반응처리내역 변경 처리 완료되었습니다.", null));
    }

    /**
     * 사용자반응처리내역 등록
     * @param prdctListInDto
     * @param session
     * @return
     */
    @PostMapping("/prdct/regist")
    @Transactional
    public ResponseEntity<ApiResponse<UserRespnsProcessDtlsOutDto>> registUserRespns(@RequestBody PrdctListInDto prdctListInDto, HttpSession session) {
        if(prdctListInDto == null) {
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
         * 회원번호로 작가 정보가 있는지 확인
         ******************************/
        WritrInfoOutDto writrInfoOutDto = writrInfoService.getWritrInfoByGnrlMberNo(mberInfoOutDto.getMberNo());
        if(writrInfoOutDto == null) {
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        /******************************
         * 사용자반응처리내역 등록
         ******************************/
        ObjectMapper mapper = new ObjectMapper();
        String trgetIdntfr = mapper.writeValueAsString(
            Map.of(
                "prdctListNo", prdctListInDto.getPrdctListNo(),
                "prdctNo", prdctListInDto.getPrdctNo(),
                "mberNo", prdctListInDto.getMberNo()
        ));

        userRespnsProcessDtlsService.createUserRespnsProcessDtls(UserRespnsProcessDtlsInDto
            .builder()
                .mberNo(mberNo)
                .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                .trgetMberNo(prdctListInDto.getMberNo())
                .trgetIdntfr(trgetIdntfr)
                .heartProcessCode(prdctListInDto.getHeartProcessCode())
                .userRespnsCode(prdctListInDto.getUserRespnsCode())
                .creatMberNo(mberInfoOutDto.getMberNo())
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build()
        );

        if(ObjectUtils.nullSafeEquals("Y", prdctListInDto.getNtcnAt())) {
            /******************************
             * 알림유형 조회
             ******************************/
            NtcnTyOutDto ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_ARTWORK_LIKE, StcCommVari.NTCN_SETUP_ARTWORK_LIKE); //알림유형 조회
            if(ntcnTyOutDto == null) {
                throw new CustomException(ErrorCode.NTCN_TY_NOT_FOUND);
            }
    
            /******************************
             * 회원알림 등록
             ******************************/
            writrInfoService.createMberNtcn(
                mberNo
                , MessageUtil.replaceMessage(ntcnTyOutDto.getCnTmpl(), Map.of("mberNm", writrInfoOutDto.getNm(), "prdctSj", prdctListInDto.getSj()))
                , prdctListInDto.getMberNo()
                , mberInfoOutDto.getMberNo()
                , trgetIdntfr
                , ntcnTyOutDto);
        }

        // UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = userRespnsProcessDtlsService.getCntUserRespnsProcessDtlsByMberNoAndEtc(UserRespnsProcessDtlsInDto
        //     .builder()
        //         .mberNo(mberNo)
        //         .trgetMberNo(prdctListInDto.getMberNo())
        //         .heartProcessCode(prdctListInDto.getHeartProcessCode())
        //         .userRespnsCode(prdctListInDto.getUserRespnsCode())
        //     .build()
        // );

        UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = userRespnsProcessDtlsService.getUserRespnsProcessDtlsByTrgetMberNoAndEtc(
            prdctListInDto.getMberNo(), prdctListInDto.getHeartProcessCode(), prdctListInDto.getUserRespnsCode(), prdctListInDto.getPrdctListNo(), prdctListInDto.getPrdctNo(), mberNo);

        return ResponseEntity.ok(ApiResponse.success("사용자반응처리내역 등록 처리 완료되었습니다.", userRespnsProcessDtlsOutDto));
    }

    /**
     * 사용자반응처리내역 등록
     * @param answerInDto
     * @param session
     * @return
     */
    @PostMapping("/answer/regist")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> registUserAnswer(@RequestBody UserRespnsEtcBindingInDto iEtcBindingInDto, HttpSession session) {
        if(iEtcBindingInDto == null ||
            iEtcBindingInDto.getUserRespnsProcessDtlsInDto() == null ||
            iEtcBindingInDto.getAnswerInDto() == null
        ) {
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
         * 사용자반응처리내역 등록
         ******************************/
        String trgetIdntfr = null;
        if(iEtcBindingInDto.getAnswerInDto().getAnswerNo() != null && !iEtcBindingInDto.getAnswerInDto().getAnswerNo().isEmpty()) {
            ObjectMapper mapper = new ObjectMapper();
            trgetIdntfr = mapper.writeValueAsString(
                Map.of(
                    "answerNo", iEtcBindingInDto.getAnswerInDto().getAnswerNo()
            ));
        }

        userRespnsProcessDtlsService.createUserRespnsProcessDtls(UserRespnsProcessDtlsInDto
            .builder()
                .mberNo(mberNo)
                .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                .trgetMberNo(iEtcBindingInDto.getAnswerInDto().getAnswerMberNo())
                .trgetIdntfr(trgetIdntfr)
                .heartProcessCode(iEtcBindingInDto.getUserRespnsProcessDtlsInDto().getHeartProcessCode())
                .userRespnsCode(iEtcBindingInDto.getUserRespnsProcessDtlsInDto().getUserRespnsCode())
                .creatMberNo(mberInfoOutDto.getMberNo())
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build()
        );

        return ResponseEntity.ok(ApiResponse.success("사용자반응처리내역 등록 처리 완료되었습니다.", null));
    }

    /**
     * 사용자반응처리내역 만료 처리
     * @param processDtlsNo
     * @param session
     * @return
     */
    @PutMapping("/change/{processDtlsNo}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> changeUserAnswer(@PathVariable String processDtlsNo, HttpSession session) {
        /******************************
         * 세션 정보 취득
         ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto) session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }

        /******************************
         * 사용자반응처리내역 만료 처리
         ******************************/
        userRespnsProcessDtlsService.changeUserRespnsProcessDtls(processDtlsNo, mberInfoOutDto.getMberNo());

        return ResponseEntity.ok(ApiResponse.success("사용자반응처리내역 만료 처리 완료되었습니다.", null));
    }

    /**
     * 사용자반응처리내역 등록
     * @param answerInDto
     * @param session
     * @return
     */
    @PostMapping("/artist/regist")
    @Transactional
    public ResponseEntity<ApiResponse<UserRespnsProcessDtlsOutDto>> registUserArtist(@RequestBody UserRespnsEtcBindingInDto iEtcBindingInDto, HttpSession session) {
        if(iEtcBindingInDto == null ||
            iEtcBindingInDto.getUserRespnsProcessDtlsInDto() == null
        ) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        UserRespnsProcessDtlsInDto userRespnsProcessDtlsInDto = iEtcBindingInDto.getUserRespnsProcessDtlsInDto();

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
         * 사용자반응처리내역 등록
         ******************************/
        String trgetIdntfr = null;
        if(userRespnsProcessDtlsInDto.getTrgetMberNo() != null && !userRespnsProcessDtlsInDto.getTrgetMberNo().isEmpty()) {
            ObjectMapper mapper = new ObjectMapper();
            trgetIdntfr = mapper.writeValueAsString(
                Map.of(
                    "mberNo", userRespnsProcessDtlsInDto.getTrgetMberNo()
            ));
        }

        userRespnsProcessDtlsService.createUserRespnsProcessDtls(UserRespnsProcessDtlsInDto
            .builder()
                .mberNo(mberNo)
                .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                .trgetMberNo(userRespnsProcessDtlsInDto.getTrgetMberNo())
                .trgetIdntfr(trgetIdntfr)
                .heartProcessCode(userRespnsProcessDtlsInDto.getHeartProcessCode())
                .userRespnsCode(userRespnsProcessDtlsInDto.getUserRespnsCode())
                .creatMberNo(mberInfoOutDto.getMberNo())
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build()
        );

        String userRespnsCode = userRespnsProcessDtlsInDto.getUserRespnsCode();
        if(ObjectUtils.nullSafeEquals(StcCommVari.USER_RESPNS_FLLW, userRespnsCode)) {
            /******************************
             * 회원알림항목설정 조회
             ******************************/
            MberNtcnIemSetupOutDto mberNtcnIemSetupOutDto = mberNtcnIemSetupService.getListMberNtcnIemSetupByMberNo(mberNo, StcCommVari.NTCN_SETUP_FOLLOW).get(0);
            if(ObjectUtils.nullSafeEquals("Y", mberNtcnIemSetupOutDto.getAplctnRecptnAt())) {
                /******************************
                 * 알림유형 조회
                 ******************************/
                NtcnTyOutDto ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_FOLLOW_REGIST, StcCommVari.NTCN_SETUP_FOLLOW);
                
                /******************************
                 * 회원알림 등록
                 ******************************/
                writrInfoService.createMberNtcn(
                    mberNo,
                    MessageUtil.replaceMessage(ntcnTyOutDto.getCnTmpl(), Map.of("mberNm", mberInfoService.getMberInfoByMberNo(mberInfoOutDto.getMberNo()).getNcnm())),
                    userRespnsProcessDtlsInDto.getTrgetMberNo(),
                    mberInfoOutDto.getMberNo(),
                    trgetIdntfr,
                    ntcnTyOutDto);

            } else if(ObjectUtils.nullSafeEquals("Y", mberNtcnIemSetupOutDto.getEmailRecptnAt())) {
                logger.info("메일 전송은 다음에 진행합니다."); //SJH
            } else if(ObjectUtils.nullSafeEquals("Y", mberNtcnIemSetupOutDto.getSmsRecptnAt())) {
                logger.info("SMS 전송은 다음에 진행합니다."); //SJH
            }
        } else if (ObjectUtils.nullSafeEquals(StcCommVari.USER_RESPNS_LIKE, userRespnsCode)) {
            logger.info("작가 좋아요에는 알림이 없습니다.");
        } else if (ObjectUtils.nullSafeEquals(StcCommVari.USER_RESPNS_RCMD, userRespnsCode)) {
            logger.info("작가 추천하기에는 알림이 없습니다.");
        } else {
            throw new CustomException(ErrorCode.MISSING_VALUE);
        }

        /******************************
         * 사용자반응처리내역 팔로우 여부 확인
         ******************************/
        UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = userRespnsProcessDtlsService.getCntUserRespnsProcessDtlsByMberNoAndEtc(UserRespnsProcessDtlsInDto
            .builder()
                .mberNo(mberNo)
                .trgetMberNo(userRespnsProcessDtlsInDto.getTrgetMberNo())
                .heartProcessCode(userRespnsProcessDtlsInDto.getHeartProcessCode())
                .userRespnsCode(userRespnsProcessDtlsInDto.getUserRespnsCode())
            .build()
        );

        return ResponseEntity.ok(ApiResponse.success("사용자반응처리내역 등록 처리 완료되었습니다.", userRespnsProcessDtlsOutDto));
    }
}
