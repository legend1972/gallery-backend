package com.gallery.api.prdct.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.gallery.api.artist.dto.out.WritrInfoOutDto;
import com.gallery.api.artist.service.WritrInfoService;
import com.gallery.api.codes.dto.in.CmmCdInDto;
import com.gallery.api.common.ArtistService;
import com.gallery.api.etc.dto.in.AnswerInDto;
import com.gallery.api.etc.dto.in.TagInDto;
import com.gallery.api.etc.dto.out.AnswerOutDto;
import com.gallery.api.etc.dto.out.TagOutDto;
import com.gallery.api.etc.service.AnswerService;
import com.gallery.api.etc.service.TagService;
import com.gallery.api.file.dto.in.FileDtlsInDto;
import com.gallery.api.file.dto.out.FileDtlsOutDto;
import com.gallery.api.file.service.FileDtlsService;
import com.gallery.api.member.dto.out.MberInfoOutDto;
import com.gallery.api.member.service.MberInfoService;
import com.gallery.api.ntcn.dto.in.NtcnInfoInDto;
import com.gallery.api.ntcn.dto.out.NtcnTyOutDto;
import com.gallery.api.ntcn.service.NtcnInfoService;
import com.gallery.api.ntcn.service.NtcnTyService;
import com.gallery.api.prdct.dto.PrdctListEtcBindingInDto;
import com.gallery.api.prdct.dto.PrdctListEtcBindingOutDto;
import com.gallery.api.prdct.dto.PrdctListManageBindingOutDto;
import com.gallery.api.prdct.dto.in.PrdctListInDto;
import com.gallery.api.prdct.dto.in.PrdctStyleInDto;
import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;
import com.gallery.api.prdct.dto.out.PrdctListOutDto;
import com.gallery.api.prdct.dto.out.PrdctStyleOutDto;
import com.gallery.api.prdct.dto.out.UserRespnsProcessDtlsOutDto;
import com.gallery.api.prdct.service.PrdctListService;
import com.gallery.api.prdct.service.PrdctStyleService;
import com.gallery.api.prdct.service.UserRespnsProcessDtlsService;
import com.gallery.commn.ApiResponse;
import com.gallery.commn.ErrorCode;
import com.gallery.commn.FileUploadType;
import com.gallery.commn.StcCommVari;
import com.gallery.commn.exception.CustomException;
import com.gallery.commn.utils.MessageUtil;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prdct/list")
public class PrdctListController {
    private final PrdctListService prdctListService;

    private final PrdctStyleService prdctStyleService;

    private final TagService tagService;

    private final FileDtlsService fileDtlsService;

    private final ArtistService artistService;

    private final NtcnInfoService ntcnInfoService;

    private final NtcnTyService ntcnTyService;

    private final WritrInfoService writrInfoService;

    private final UserRespnsProcessDtlsService userRespnsProcessDtlsService;

    private final AnswerService answerService;

    private final MberInfoService mberInfoService;

    @Value("${prdct.max-count}")
    private Integer prdctRegMaxCnt;

    @Value("${prdct.max-reprsnt-count}")
    private Integer prdctRegMaxReprsntCount;

    @Value("${prdct.max-retrieve-count}")
    private Integer prdctListMaxCnt;

    private static Logger logger = LoggerFactory.getLogger(PrdctListController.class);

    /**
     * 작품목록, 작품스타일 리스트, 태그 리스트 조회
     * @param prdctListInDto
     * @return
     */
    @PostMapping("/get")
    public ResponseEntity<ApiResponse<PrdctListEtcBindingOutDto>> getPrdctListEtc(@RequestBody PrdctListInDto prdctListInDto) {
        if(prdctListInDto == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        String prdctListNo = prdctListInDto.getPrdctListNo();
        String prdctNo = prdctListInDto.getPrdctNo();
        String mberNo = prdctListInDto.getMberNo();

        /******************************
         * 작품목록조회
         ******************************/
        PrdctListOutDto prdctListOutDto = Optional.ofNullable(prdctListService.getPrdctByKey(prdctListInDto)).orElseThrow(() -> new CustomException(ErrorCode.PRDCT_LIST_NOT_FOUND));

        /******************************
         * 작품스타일 리스트 조회
         ******************************/
        List<PrdctStyleOutDto> prdctStyleOutDtoList = prdctStyleService.getListPrdctStyleByFkey(prdctListNo, prdctNo, mberNo);

        List<TagOutDto> tagOutDtoList = null;
        if(prdctListOutDto.getTagNo() != null) {
            /******************************
             * 태그 리스트 조회
             ******************************/
            tagOutDtoList = tagService.getListTagByTagNo(prdctListOutDto.getTagNo());
        }

        /******************************
         * 파일 내역 리스트 조회. 단, 한건 조회
        ******************************/
        FileDtlsOutDto fileDtlsOutDto = fileDtlsService.getList(prdctListOutDto.getPrdctFileNo()).get(0);
        // StringBuffer sb = new StringBuffer();
        // sb.append("/api/file/");
        // sb.append(fileDtlsOutDto.getFileNo());
        // sb.append("/");
        // sb.append(fileDtlsOutDto.getSn());

        // fileDtlsOutDto.setFileUrl(sb.toString());

        return ResponseEntity.ok(ApiResponse.success(PrdctListEtcBindingOutDto
            .builder()
                .prdctListOutDto(prdctListOutDto)
                .prdctStyleOutDtoList(prdctStyleOutDtoList)
                .tagOutDtoList(tagOutDtoList)
                .prdctFileNo(fileDtlsOutDto)
            .build()));
    }

    /**
     * 작품목록상세, 작품스타일 리스트, 작품목록리스트, 좋아요 건수, 추천하기 여부
     * 1. 작가 정보 조회
     * 2. 작품목록조회
     * 3. 작품스타일 리스트 조회
     * 4. 파일 내역 리스트 조회. 단, 한건 조회
     * 5. 작품목록리스트와 파일URL 정보 조회
     * 6. 사용자반응처리내역 건수 조회 (작품 좋아여 건수)
     * 7. 사용자반응처리내역 건수 조회 (작품 추천하기 여부 확인)
     * @param prdctListInDto
     * @return
     */
    @PostMapping("/detail/get")
    @Transactional
    public ResponseEntity<ApiResponse<PrdctListEtcBindingOutDto>> getPrdctDtlsListEtc(@RequestBody PrdctListEtcBindingInDto prdctListEtcBindingInDto, HttpSession session) {
        if(prdctListEtcBindingInDto == null || prdctListEtcBindingInDto.getPrdctListInDto() == null || prdctListEtcBindingInDto.getInqireMberNo() == null) {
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
        String loginMberNo = artistService.getMberNo(mberInfoOutDto.getMberNo(), mberInfoOutDto.getMberSbscrbTyCode());
        
        PrdctListInDto prdctListInDto = prdctListEtcBindingInDto.getPrdctListInDto();

        String prdctListNo = prdctListInDto.getPrdctListNo();
        String prdctNo = prdctListInDto.getPrdctNo();
        String mberNo = prdctListInDto.getMberNo();

        /******************************
         * 작가 정보 조회
         ******************************/
        WritrInfoOutDto writrInfoOutDto = writrInfoService.getWritrInfoByMberNo(mberNo, StcCommVari.WRITR_STTUS_ACTV);
        if(writrInfoOutDto == null) {
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        /******************************
         * 파일 내역 리스트 조회. 단, 한건 조회
        ******************************/
        FileDtlsOutDto writrFileDtlsOutDto = null;
        if(writrInfoOutDto.getWritrFileNo() != null && !writrInfoOutDto.getWritrFileNo().isEmpty()) {
            writrFileDtlsOutDto = fileDtlsService.getList(writrInfoOutDto.getWritrFileNo()).get(0);
            // StringBuffer sb = new StringBuffer();
            // sb.append("/api/file/");
            // sb.append(writrFileDtlsOutDto.getFileNo());
            // sb.append("/");
            // sb.append(writrFileDtlsOutDto.getSn());
    
            // writrFileDtlsOutDto.setFileUrl(sb.toString());
        }

        /******************************
         * 작품목록조회
         ******************************/
        PrdctListOutDto prdctListOutDto = Optional.ofNullable(prdctListService.getPrdctByKey(prdctListInDto)).orElseThrow(() -> new CustomException(ErrorCode.PRDCT_LIST_NOT_FOUND));

        /******************************
         * 사용자반응처리내역 작가 좋아요 조회
         ******************************/
        UserRespnsProcessDtlsOutDto likeOutDto = userRespnsProcessDtlsService.getUserRespnsProcessDtlsByTrgetMberNoAndEtc(prdctListOutDto.getMberNo(), StcCommVari.HEART_PROCESS_ARTW, StcCommVari.USER_RESPNS_LIKE, prdctListOutDto.getPrdctListNo(), prdctListOutDto.getPrdctNo(), loginMberNo);
        if(likeOutDto != null) {
            prdctListOutDto.setProcessDtlsNo(likeOutDto.getProcessDtlsNo());
        }

        /******************************
         * 작품스타일 리스트 조회
         ******************************/
        List<PrdctStyleOutDto> prdctStyleOutDtoList = prdctStyleService.getListPrdctStyleByFkey(prdctListNo, prdctNo, mberNo);

        /******************************
         * 파일 내역 리스트 조회. 단, 한건 조회
        ******************************/
        FileDtlsOutDto fileDtlsOutDto = fileDtlsService.getList(prdctListOutDto.getPrdctFileNo()).get(0);
        // StringBuffer sb = new StringBuffer();
        // sb.append("/api/file/");
        // sb.append(fileDtlsOutDto.getFileNo());
        // sb.append("/");
        // sb.append(fileDtlsOutDto.getSn());

        // fileDtlsOutDto.setFileUrl(sb.toString());

        /******************************
         * 작품목록리스트 조회
         ******************************/
        List<PrdctListOutDto> prdctListOutDtoList = prdctListService.getListPrdctListByMberNo(mberNo)
            .stream()
            .filter(prdctList -> !(
                    ObjectUtils.nullSafeEquals(prdctList.getPrdctListNo(), prdctListNo)
                    && ObjectUtils.nullSafeEquals(prdctList.getPrdctNo(), prdctNo)
                    && ObjectUtils.nullSafeEquals(prdctList.getMberNo(), mberNo)))
            .sorted(Comparator.comparing(PrdctListOutDto::getRegistDt).reversed())
            .limit(prdctListMaxCnt)
            .toList();
            
        for(PrdctListOutDto outDto: prdctListOutDtoList) {
            /******************************
             * 파일 내역 리스트 조회. 단, 한건 조회
            ******************************/
            // FileDtlsOutDto fileDtlsDto = fileDtlsService.getListFileDtlsByFileNo(outDto.getPrdctFileNo()).get(0);
            // sb = new StringBuffer();
            // sb.append("/api/file/");
            // sb.append(fileDtlsDto.getFileNo());
            // sb.append("/");
            // sb.append(fileDtlsDto.getSn());

            outDto.setFileUrl(fileDtlsService.getList(outDto.getPrdctFileNo()).get(0).getFileUrl());
            outDto.setLikeCnt(userRespnsProcessDtlsService.getCntByTrgetMberNoAndEtc(
                outDto.getMberNo()
                , StcCommVari.HEART_PROCESS_ARTW
                , StcCommVari.USER_RESPNS_LIKE
                , outDto.getPrdctListNo()
                , outDto.getPrdctNo()
                , outDto.getMberNo()));
        }

        /******************************
         * 사용자반응처리내역 건수 조회 (작품 좋아여 건수)
         ******************************/
        int likeCnt = userRespnsProcessDtlsService.getCntByTrgetMberNoAndEtc(
                mberNo
                , StcCommVari.HEART_PROCESS_ARTW
                , StcCommVari.USER_RESPNS_LIKE
                , prdctListNo
                , prdctNo
                , mberNo);
        
        /******************************
         * 사용자반응처리내역 건수 조회 (작품 추천하기 여부 확인)
         ******************************/
        UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = userRespnsProcessDtlsService.getUserRespnsProcessDtlsByTrgetMberNoAndEtc(
                mberNo
                , StcCommVari.HEART_PROCESS_ARTW
                , StcCommVari.USER_RESPNS_RCMD
                , prdctListNo
                , prdctNo
                , prdctListEtcBindingInDto.getInqireMberNo()
        );

        if(userRespnsProcessDtlsOutDto != null) {
            prdctListOutDto.setRecomendDtlsNo(userRespnsProcessDtlsOutDto.getProcessDtlsNo());
        }

        /******************************
         * 사용자반응처리내역 건수 조회 (작품 좋아요 여부 확인)
         ******************************/
        UserRespnsProcessDtlsOutDto likedOutDto = userRespnsProcessDtlsService.getUserRespnsProcessDtlsByTrgetMberNoAndEtc(
                mberNo
                , StcCommVari.HEART_PROCESS_ARTW
                , StcCommVari.USER_RESPNS_LIKE
                , prdctListNo
                , prdctNo
                , prdctListEtcBindingInDto.getInqireMberNo()
        );

        /******************************
         * 댓글 리스트 조회 (댓글 상태가 정상인 건만 조회)
         ******************************/
        List<AnswerOutDto> answerOutDtoList = answerService.getListAnswerByPrdctListNoAndEtc(
            AnswerInDto
                .builder()
                    .mberNo(mberNo)
                    .prdctListNo(prdctListNo)
                    .prdctNo(prdctNo)
                    .answerSttusCode(StcCommVari.ANSWER_STTUS_NORM)
                .build(),
            UserRespnsProcessDtlsInDto
                .builder()
                    .mberNo(loginMberNo)
                    .userRespnsCode(StcCommVari.USER_RESPNS_HIDE)
                    .heartProcessCode(StcCommVari.HEART_PROCESS_WRTR)
                .build())
            .stream()
            .map(answer -> {
                String ncnm = "";
                
                /******************************
                 * 작가 정보 조회
                 ******************************/
                WritrInfoOutDto answerOutDto = writrInfoService.getWritrInfoByMberNo(answer.getAnswerMberNo(), StcCommVari.WRITR_STTUS_ACTV);

                /******************************
                 * 파일 내역 리스트 조회. 단, 한건 조회
                ******************************/
                String fileUrl = "";
                if(answerOutDto != null && answerOutDto.getWritrFileNo() != null && !answerOutDto.getWritrFileNo().isEmpty()) {
                    // FileDtlsOutDto outDto = fileDtlsService.getListFileDtlsByFileNo(answerOutDto.getWritrFileNo()).get(0);
                    // StringBuffer answerSb = new StringBuffer();
                    // answerSb.append("/api/file/");
                    // answerSb.append(outDto.getFileNo());
                    // answerSb.append("/");
                    // answerSb.append(outDto.getSn());
            
                    fileUrl = fileDtlsService.getList(answerOutDto.getWritrFileNo()).get(0).getFileUrl();
                    }

                if(answerOutDto != null) {
                    ncnm = answerOutDto.getNm();
                } else {
                    ncnm = mberInfoService.getMberInfoByMberNo(answer.getAnswerMberNo()).getNcnm();
                }

                /******************************
                 * 사용자반응처리내역 댓글 좋아요 건수 조회 (댓글 단 회원의 좋아요 건수)
                 ******************************/
                answer.setLikeCnt(userRespnsProcessDtlsService.getAnswerLikeCntByTrgetMberNoAndEtc(answer.getAnswerMberNo(), StcCommVari.HEART_PROCESS_CMNT, StcCommVari.USER_RESPNS_LIKE, answer.getAnswerNo()));
                answer.setFileUrl(fileUrl);
                answer.setNcnm(ncnm);

                /******************************
                 * 사용자반응처리내역 댓글 좋아요 여부 건수 조회 (사용자의 댓글 좋아요 여부 조회)
                 ******************************/
                UserRespnsProcessDtlsOutDto outDto = userRespnsProcessDtlsService.getAnswerLikeAtByTrgetMberNoAndEtc(loginMberNo, StcCommVari.HEART_PROCESS_CMNT, StcCommVari.USER_RESPNS_LIKE, answer.getAnswerNo());
                answer.setLikedAt(outDto != null ? "Y" : "N");
                answer.setProcessDtlsNo(outDto != null ? outDto.getProcessDtlsNo() : null);
                answer.setWritrAt(answerOutDto != null ? "Y" : "N");

                return answer;
            })
            .toList();


        return ResponseEntity.ok(ApiResponse.success(PrdctListEtcBindingOutDto
            .builder()
                .writrInfoOutDto(writrInfoOutDto)
                .prdctListOutDto(prdctListOutDto)
                .prdctStyleOutDtoList(prdctStyleOutDtoList)
                .prdctFileNo(fileDtlsOutDto)
                .writrFileDtlsOutDto(writrFileDtlsOutDto)
                .prdctListFileInfoList(prdctListOutDtoList)
                .likeCnt(likeCnt)
                .recomendAt(userRespnsProcessDtlsOutDto != null ? "Y" : "N")
                .likedAt(likedOutDto != null ? "Y" : "N")
                .answerOutDtoList(answerOutDtoList)
            .build()));
    }

    /**
     * 작품목록, 작품스타일, 태그 등록
     * @param prdctListEtcBindingInDto
     * @param multipartFile
     * @param session
     * @return
     */
    @PostMapping(value = "/regist", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<ApiResponse<Boolean>> registPrdctListEtc(
        @RequestPart("prdctListEtcBindingInDto") PrdctListEtcBindingInDto prdctListEtcBindingInDto,
        @RequestPart("files") MultipartFile multipartFile,
        HttpSession session
    ) {
        if(multipartFile == null || multipartFile.isEmpty()) {
            throw new CustomException(ErrorCode.FILE_NULL_ISEMPTY);
        }

        if(prdctListEtcBindingInDto == null || prdctListEtcBindingInDto.getPrdctListInDto() == null) {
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
        if(ObjectUtils.nullSafeEquals(mberInfoOutDto.getMberNo(), mberNo)) {
            //회원번호가 같은 경우 작가가 아니므로 예외 처리함
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        /******************************
         * 회원번호로 작가 정보가 있는지 확인
         ******************************/
        WritrInfoOutDto writrInfoOutDto = writrInfoService.getWritrInfoByGnrlMberNo(mberInfoOutDto.getMberNo());
        if(writrInfoOutDto == null) {
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        String reprsntAt = prdctListEtcBindingInDto.getPrdctListInDto().getReprsntAt();
        if(ObjectUtils.nullSafeEquals("Y", reprsntAt)) {
            /******************************
             * 회원번호로 작품목록 리스트 조회
             ******************************/
            long cnt = prdctListService.getListPrdctListByMberNo(mberNo).stream().filter(dto -> "Y".equals(dto.getReprsntAt())).count();
            if(cnt >= prdctRegMaxReprsntCount) {
                return ResponseEntity.ok(ApiResponse.success("선택할 수 있는 대표 작품 최대입니다.", false));
            }
        }

        PrdctListInDto prdctListInDto = prdctListEtcBindingInDto.getPrdctListInDto();
        prdctListInDto.setUseAt("Y");
        prdctListInDto.setMberNo(mberNo);
        prdctListInDto.setChangeMberNo(mberInfoOutDto.getMberNo());
        prdctListInDto.setCreatMberNo(mberInfoOutDto.getMberNo());

        /******************************
         * 작품목록 등록 및 작품목록번호, 작품번호 조회
        ******************************/
        Map<String, String> map = prdctListService.createPrdctList(prdctListInDto);
        String prdctListNo = map.get("prdctListNo");
        String prdctNo = map.get("prdctNo");

        List<CmmCdInDto> styleList = prdctListEtcBindingInDto.getStyleList();
        if(styleList.size() > 0) {
            List<PrdctStyleInDto> prdctStyleInDtos = IntStream.range(0, styleList.size())
                .mapToObj(i -> {
                    CmmCdInDto cmmCdInDto = styleList.get(i);

                    return PrdctStyleInDto
                            .builder()
                                .sn(i + 1)
                                .prdctListNo(prdctListNo)
                                .prdctNo(prdctNo)
                                .mberNo(mberNo)
                                .styleCode(cmmCdInDto.getCode())
                                .cstmrStyleNm(cmmCdInDto.getCodeNm())
                                .changeMberNo(mberInfoOutDto.getMberNo())
                                .creatMberNo(mberInfoOutDto.getMberNo())
                            .build();
                }).toList();

            /******************************
             * 작품스타일 리스트 등록
            ******************************/
            prdctStyleService.createPrdctStyle(prdctStyleInDtos);
        }

        String tagNo = "";
        List<String> tagList = prdctListEtcBindingInDto.getTagList();
        if(tagList.size() > 0) {
            List<TagInDto> tagInDtos = IntStream.range(0, tagList.size())
            .mapToObj(i -> {
                String tagNm = tagList.get(i);

                return TagInDto
                        .builder()
                            .sn(i + 1)
                            .tagNm(tagNm)
                            .changeMberNo(mberInfoOutDto.getMberNo())
                            .creatMberNo(mberInfoOutDto.getMberNo())
                        .build();
            }).toList();

            /******************************
             * 태그 등록 및 태그번호 조회
            ******************************/
            tagNo = tagService.createTag(tagInDtos);
        }

        List<FileDtlsInDto> prdctDtoList = new ArrayList<>();
        /******************************
         * 파일 내역 리스트 조회. 단, 한건 조회
        ******************************/
        FileDtlsInDto prdctDto = fileDtlsService.getFileDtls(multipartFile, mberNo, FileUploadType.ARTWORK.name(), 1, null, null);
        prdctDtoList.add(prdctDto);
        String prdctFileNo = fileDtlsService.createListFileDtls(prdctDtoList);

        /******************************
         * 작품목록 변경
        ******************************/
        int count = prdctListService.chgPrdctListByKey(PrdctListInDto
            .builder()
                .prdctFileNo(prdctFileNo)
                .tagNo(tagNo)
                .changeMberNo(mberInfoOutDto.getMberNo())
                .prdctListNo(prdctListNo)
                .prdctNo(prdctNo)
                .mberNo(mberNo)
            .build()
        );

        if(count == 0) {
            throw new CustomException(ErrorCode.PRDCT_LIST_NOT_FOUND);
        }

        /******************************
         * 알림유형 리스트 조회
        ******************************/
        List<NtcnTyOutDto> ntcnTyOutDtoList = ntcnTyService.getListNtcnTyByCode(StcCommVari.NTCN_CTGRY_ARTWORK, StcCommVari.EVENT_TY_ARTWORK_REGIST);
        for(NtcnTyOutDto ntcnTyOutDto : ntcnTyOutDtoList) {
            Map<String, String> inMap = null;
            ObjectMapper mapper = new ObjectMapper();
            String trgetIdntfr = null;

            if(ObjectUtils.nullSafeEquals("FAV_ARTIST_NEW_ARTWORK", ntcnTyOutDto.getNtcnTyCode())) {
                inMap = Map.of(
                    "mberNm", writrInfoOutDto.getNm(),
                    "prdctSj", prdctListInDto.getSj()
                );

                trgetIdntfr = mapper.writeValueAsString(
                    Map.of(
                        "prdctListNo", prdctListNo,
                        "prdctNo", prdctNo,
                        "mberNo", mberNo
                    )
                );
            }

            /******************************
             * 알림정보 등록
            ******************************/
            ntcnInfoService.createNtcnInfo(NtcnInfoInDto
                .builder()
                    .ntcnTyCode(ntcnTyOutDto.getNtcnTyCode())
                    .sj(ntcnTyOutDto.getSjTmpl())
                    .cn(MessageUtil.replaceMessage(ntcnTyOutDto.getCnTmpl(), inMap))
                    .trgetMberNo(mberNo)
                    .trgetTyCode(ntcnTyOutDto.getTrgetTyCode())
                    .trgetIdntfr(trgetIdntfr)
                    .ntcnEndDt(ntcnTyOutDto.getNtcnPd() != null ? LocalDateTime.now().plusDays(ntcnTyOutDto.getNtcnPd()) : LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                    .useAt("Y")
                    .creatMberNo(mberInfoOutDto.getMberNo())
                    .changeMberNo(mberInfoOutDto.getMberNo())
                .build());
        }

        return ResponseEntity.ok(ApiResponse.success("작품목록, 작품스타일, 태그 등록 정상 처리했습니다.", true));
    }

    /**
     * 작품목록 변경, 작품스타일 삭제 및 등록, 태그 삭제 및 등록
     * @param prdctListEtcBindingInDto
     * @param multipartFile
     * @param session
     * @return
     */
    @PostMapping(value = "/change", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<ApiResponse<Boolean>> chgPrdctListEtc(
        @RequestPart("prdctListEtcBindingInDto") PrdctListEtcBindingInDto prdctListEtcBindingInDto,
        @RequestPart(value = "files", required = false) MultipartFile multipartFile,
        HttpSession session
    ) {
        if(prdctListEtcBindingInDto == null || prdctListEtcBindingInDto.getPrdctListInDto() == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        PrdctListInDto prdctListInDto = prdctListEtcBindingInDto.getPrdctListInDto();
        String prdctListNo = prdctListInDto.getPrdctListNo();
        String prdctNo = prdctListInDto.getPrdctNo();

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
        if(ObjectUtils.nullSafeEquals(mberInfoOutDto.getMberNo(), mberNo)) {
            //회원번호가 같은 경우 작가가 아니므로 예외 처리함
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        /******************************
         * 작품목록조회
        ******************************/
        PrdctListOutDto prdctListOutDto = prdctListService.getPrdctByKey(prdctListInDto);
        if(prdctListOutDto == null) {
            throw new CustomException(ErrorCode.PRDCT_LIST_NOT_FOUND);
        }

        String reprsntAt = prdctListEtcBindingInDto.getPrdctListInDto().getReprsntAt();
        if(ObjectUtils.nullSafeEquals("Y", reprsntAt)) {
            /******************************
             * 회원번호로 작품목록 리스트 조회
             ******************************/
            long cnt = prdctListService.getListPrdctListByMberNo(mberNo).stream().filter(dto -> "Y".equals(dto.getReprsntAt())).count();
            if(cnt >= prdctRegMaxReprsntCount) {
                return ResponseEntity.ok(ApiResponse.success("선택할 수 있는 대표 작품 최대입니다.", false));
            }
        }
        
        String tagNo = prdctListOutDto.getTagNo();
        int cnt = 0;
        if(tagNo != null && !tagNo.isEmpty()) {
            /******************************
             * 태그 삭제
            ******************************/
            cnt = tagService.delTagByTagNo(tagNo);
            if(cnt == 0) {
                throw new CustomException(ErrorCode.TAG_NOT_FOUND);
            }
        }

        /******************************
         * 작품스타일 리스트 삭제
        ******************************/
        prdctStyleService.delListPrdctStyleByKey(prdctListNo, prdctNo, prdctListInDto.getMberNo());

        String prdctFileNo = prdctListOutDto.getPrdctFileNo();
        FileDtlsOutDto fileDtlsOutDto = null;
        if(multipartFile != null) {

            /******************************
             * 파일 내역 리스트 조회
            ******************************/
            fileDtlsOutDto = fileDtlsService.getListFileDtlsByFileNo(prdctListOutDto.getPrdctFileNo()).get(0);
    
            /******************************
             * 파일번호로 사용여부 'N' 변경
            ******************************/
            cnt = fileDtlsService.chgFileDtlsByFileNo(mberInfoOutDto.getMberNo(), prdctFileNo);
            if(cnt == 0) {
                throw new CustomException(ErrorCode.FILE_DTLS_NOT_FOUND);
            }
        }

        List<CmmCdInDto> styleList = prdctListEtcBindingInDto.getStyleList();
        if(styleList.size() > 0) {
            List<PrdctStyleInDto> prdctStyleInDtos = IntStream.range(0, styleList.size())
                .mapToObj(i -> {
                    CmmCdInDto cmmCdInDto = styleList.get(i);

                    return PrdctStyleInDto
                            .builder()
                                .sn(i + 1)
                                .prdctListNo(prdctListNo)
                                .prdctNo(prdctNo)
                                .mberNo(prdctListInDto.getMberNo())
                                .styleCode(cmmCdInDto.getCode())
                                .cstmrStyleNm(cmmCdInDto.getCodeNm())
                                .changeMberNo(mberInfoOutDto.getMberNo())
                                .creatMberNo(mberInfoOutDto.getMberNo())
                            .build();
                }).toList();

            /******************************
             * 작품스타일 리스트 등록
            ******************************/
            prdctStyleService.createPrdctStyle(prdctStyleInDtos);
        }

        tagNo = "";
        List<String> tagList = prdctListEtcBindingInDto.getTagList();
        if(tagList.size() > 0) {
            List<TagInDto> tagInDtos = IntStream.range(0, tagList.size())
            .mapToObj(i -> {
                String tagNm = tagList.get(i);

                return TagInDto
                        .builder()
                            .sn(i + 1)
                            .tagNm(tagNm)
                            .changeMberNo(mberInfoOutDto.getMberNo())
                            .creatMberNo(mberInfoOutDto.getMberNo())
                        .build();
            }).toList();

            /******************************
             * 태그 등록 및 태그번호 조회
            ******************************/
            tagNo = tagService.createTag(tagInDtos);
        }

        if(multipartFile != null) {
            List<FileDtlsInDto> prdctDtoList = new ArrayList<>();
            /******************************
             * 파일 내역 리스트 조회. 단, 한건 조회
            ******************************/
            FileDtlsInDto prdctDto = fileDtlsService.getFileDtls(multipartFile, mberNo, FileUploadType.ARTWORK.name(), 1, null, null);
            prdctDtoList.add(prdctDto);
            prdctFileNo = fileDtlsService.createListFileDtls(prdctDtoList);
        }

        /******************************
         * 작품목록 변경
        ******************************/
        int count = prdctListService.chgPrdctListByKey(PrdctListInDto
            .builder()
                .prdctListNo(prdctListNo)
                .prdctNo(prdctNo)
                .mberNo(prdctListInDto.getMberNo())
                .prdctFileNo(prdctFileNo)
                .registDt(prdctListInDto.getRegistDt())
                .sj(prdctListInDto.getSj())
                .mnfctYear(prdctListInDto.getMnfctYear())
                .ctgryCode(prdctListInDto.getCtgryCode())
                .mgBegin(prdctListInDto.getMgBegin())
                .mgEnd(prdctListInDto.getMgEnd())
                .unitCode(prdctListInDto.getUnitCode())
                .mnfctTechnic(prdctListInDto.getMnfctTechnic())
                .matrl(prdctListInDto.getMatrl())
                .mgDc(prdctListInDto.getMgDc())
                .prdctDc(prdctListInDto.getPrdctDc())
                .tagNo(tagNo)
                .othbcAt(prdctListInDto.getOthbcAt())
                .reprsntAt(prdctListInDto.getReprsntAt())
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build()
        );

        if(count == 0) {
            throw new CustomException(ErrorCode.PRDCT_LIST_NOT_FOUND);
        }

        if(multipartFile != null) {
            /******************************
             * 기존 파일 삭제 처리
            ******************************/
            fileDtlsService.delFileDtls(fileDtlsOutDto);
        }

        return ResponseEntity.ok(ApiResponse.success("작품목록, 작품스타일, 태그 변경 정상 처리했습니다.", true));
    }

    /**
     * 작품목록 리스트 조회 및 좋아요/팔로워 건수 조회
     * @param session
     * @return
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<PrdctListManageBindingOutDto>> getListPrdctListEtc(HttpSession session) {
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
        if(ObjectUtils.nullSafeEquals(mberInfoOutDto.getMberNo(), mberNo)) {
            //회원번호가 같은 경우 작가가 아니므로 예외 처리함
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        /******************************
         * 회원번호로 작품목록 리스트 조회
         ******************************/
        List<PrdctListOutDto> prdctListOutDtoList = prdctListService.getListPrdctListByMberNo(mberNo);
        List<FileDtlsOutDto> fileDtlsOutDtoList = new ArrayList<>();
        List<Integer> flwwCoList = new ArrayList<>();
        List<Integer> likeCoList = new ArrayList<>();
        for(PrdctListOutDto prdctListOutDto: prdctListOutDtoList) {
            /******************************
             * 파일 내역 리스트 조회. 단, 한건 조회
             ******************************/
            FileDtlsOutDto prdctFileFileDtls = fileDtlsService.getList(prdctListOutDto.getPrdctFileNo()).get(0);
            // StringBuffer sb = new StringBuffer();
            // sb.append("/api/file/");
            // sb.append(prdctFileFileDtls.getFileNo());
            // sb.append("/");
            // sb.append(prdctFileFileDtls.getSn());
    
            // prdctFileFileDtls.setFileUrl(sb.toString());

            fileDtlsOutDtoList.add(prdctFileFileDtls);

            /******************************
             * 작품 Follower 건수
             ******************************/
            flwwCoList.add(userRespnsProcessDtlsService.getCntByTrgetMberNoAndEtc(
                mberNo
                , StcCommVari.HEART_PROCESS_ARTW
                , StcCommVari.USER_RESPNS_FLLW
                , prdctListOutDto.getPrdctListNo()
                , prdctListOutDto.getPrdctNo()
                , prdctListOutDto.getMberNo()));

            /******************************
             * 작품 좋아요 건수
             ******************************/
            likeCoList.add(userRespnsProcessDtlsService.getCntByTrgetMberNoAndEtc(
                mberNo
                , StcCommVari.HEART_PROCESS_ARTW
                , StcCommVari.USER_RESPNS_LIKE
                , prdctListOutDto.getPrdctListNo()
                , prdctListOutDto.getPrdctNo()
                , prdctListOutDto.getMberNo()));
        }

        return ResponseEntity.ok(ApiResponse.success(PrdctListManageBindingOutDto
                .builder()
                    .prdctListOutDtoList(prdctListOutDtoList)
                    .fileDtlsOutDtoList(fileDtlsOutDtoList)
                    .flwwCoList(flwwCoList)
                    .likeCoList(likeCoList)
                    .prdctRegMaxCnt(prdctRegMaxCnt)
                    .prdctRegMaxReprsntCount(prdctRegMaxReprsntCount)
                .build()));
    }

    /**
     * 작품목록, 파일 내역, 알림정보 'N' 처리
     * 
     * 처리 내역
     * 1. 알림정보 'N' 처리
     * 2. 작품파일번호의 파일 내역 'N', 단, 파일은 삭제 처리하지 않음. 파일 삭제는 배치에서 따로 삭제 진행함.
     * 3. 작품목록 사용여부 'N' 처리
     * 4. 태그, 작품스타일 삭제 제외
     * @param prdctListInDto
     * @param session
     * @return
     */
    @PostMapping("/del")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> delPrdctListEtc(@RequestBody PrdctListInDto prdctListInDto, HttpSession session) {
        /******************************
         * 작품목록 요청 확인
         ******************************/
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
        if(ObjectUtils.nullSafeEquals(mberInfoOutDto.getMberNo(), mberNo)) {
            //회원번호가 같은 경우 작가가 아니므로 예외 처리함
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        /**
         * 등록 작가만 삭제 가능하도록 함.
         */
        prdctListInDto.setMberNo(mberNo);

        String prdctListNo = prdctListInDto.getPrdctListNo();
        String prdctNo = prdctListInDto.getPrdctNo();

        /******************************
         * 작품목록조회
         ******************************/
        PrdctListOutDto prdctListOutDto = prdctListService.getPrdctByKey(prdctListInDto);
        if(prdctListOutDto == null) {
            throw new CustomException(ErrorCode.PRDCT_LIST_NOT_FOUND);
        }

        /******************************
         * 알림정보 삭제
         ******************************/
        int cnt = ntcnInfoService.chgNtcnInfoByTrgetMberNo(mberInfoOutDto.getMberNo(), mberNo, prdctListNo, prdctNo, mberNo);
        if(cnt == 0) {
            throw new CustomException(ErrorCode.NTCN_INFO_NOT_FOUND);
        }

        /******************************
         * 작품파일번호로 사용여부 'N' 변경
         ******************************/
        cnt = fileDtlsService.chgFileDtlsByFileNo(mberInfoOutDto.getMberNo(), prdctListOutDto.getPrdctFileNo());
        if(cnt == 0) {
            throw new CustomException(ErrorCode.FILE_DTLS_NOT_FOUND);
        }

        /******************************
         * 작품목록 사용여부 'N' 
         ******************************/
        int count = prdctListService.chgPrdctListByKey(PrdctListInDto
            .builder()
                .useAt("N")
                .changeMberNo(mberInfoOutDto.getMberNo())
                .prdctListNo(prdctListNo)
                .prdctNo(prdctNo)
                .mberNo(mberNo)
            .build());

        if(count == 0) {
            throw new CustomException(ErrorCode.PRDCT_LIST_NOT_FOUND);
        }

        return ResponseEntity.ok(ApiResponse.success("작품목록 및 파일내역 삭제 완료했습니다.", null));
    }

    /**
     * 대표 작품 변경
     * 1. 대표 작품 등록 건수 확인
     * 2. 대표 작품 여부 변경
     * @param prdctListInDto
     * @param session
     * @return
     */
    @PostMapping("/chgreprsnt")
    @Transactional
    public ResponseEntity<ApiResponse<Boolean>> chgReprsntAt(@RequestBody PrdctListInDto prdctListInDto, HttpSession session) {
        /******************************
         * 작품목록 요청 확인
         ******************************/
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
        if(ObjectUtils.nullSafeEquals(mberInfoOutDto.getMberNo(), mberNo)) {
            //회원번호가 같은 경우 작가가 아니므로 예외 처리함
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        String reprsntAt = prdctListInDto.getReprsntAt();
        if(ObjectUtils.nullSafeEquals("Y", reprsntAt)) {
            /******************************
             * 회원번호로 작품목록 리스트 조회
             ******************************/
            long cnt = prdctListService.getListPrdctListByMberNo(mberNo).stream().filter(dto -> "Y".equals(dto.getReprsntAt())).count();
            if(cnt >= prdctRegMaxReprsntCount) {
                return ResponseEntity.ok(ApiResponse.success("선택할 수 있는 대표 작품 최대입니다.", false));
            }
        }

        /******************************
         * 작품목록 대표 작품 여부 변경
         ******************************/
        int count = prdctListService.chgPrdctListByKey(PrdctListInDto
            .builder()
                .reprsntAt(reprsntAt)
                .changeMberNo(mberInfoOutDto.getMberNo())
                .prdctListNo(prdctListInDto.getPrdctListNo())
                .prdctNo(prdctListInDto.getPrdctNo())
                .mberNo(mberNo)
            .build());

        if(count == 0) {
            throw new CustomException(ErrorCode.PRDCT_LIST_NOT_FOUND);
        }

        return ResponseEntity.ok(ApiResponse.success("대표 작품 변경 완료했습니다.", true));
    }
}
