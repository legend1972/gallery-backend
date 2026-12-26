package com.gallery.api.prdct.controller;

import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.gallery.api.common.ArtistService;
import com.gallery.api.file.dto.in.FileDetailInDto;
import com.gallery.api.file.dto.in.FileDtlsInDto;
import com.gallery.api.file.dto.out.FileDtlsOutDto;
import com.gallery.api.file.service.FileDtlsService;
import com.gallery.api.member.dto.out.MberInfoOutDto;
import com.gallery.api.prdct.dto.PrdctActBindingOutDto;
import com.gallery.api.prdct.dto.PrdctActEtcBindingInDto;
import com.gallery.api.prdct.dto.PrdctActEtcBindingOutDto;
import com.gallery.api.prdct.dto.PrdctActEtcChangeBindingInDto;
import com.gallery.api.prdct.dto.in.InsttAuspcChangeInDto;
import com.gallery.api.prdct.dto.in.InsttAuspcInDto;
import com.gallery.api.prdct.dto.in.PrdctActInDto;
import com.gallery.api.prdct.dto.out.InsttAuspcOutDto;
import com.gallery.api.prdct.dto.out.PrdctActOutDto;
import com.gallery.api.prdct.service.InsttAuspcService;
import com.gallery.api.prdct.service.PrdctActService;
import com.gallery.commn.ApiResponse;
import com.gallery.commn.ErrorCode;
import com.gallery.commn.FileUploadType;
import com.gallery.commn.exception.CustomException;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * 작품활동
 * PrdctActController
 */
@RestController
@RequestMapping("/api/prdct/act")
@RequiredArgsConstructor
public class PrdctActController {
    /**
     * 작품활동서비스
     */
    private final PrdctActService prdctActService;

    private final ArtistService artistService;

    private final FileDtlsService fileDtlsService;

    private final InsttAuspcService insttAuspcService;

    private static Logger logger = LoggerFactory.getLogger(PrdctActController.class);

    /**
     * 작품활동 등록 및 기관주최 등록 및 활동유형 이미지 등록
     * @param prdctActEtcBindingInDto
     * @param reprsntPrdctFile
     * @param insttAuspcFiles
     * @param actTyFiles
     * @param session
     * @return
     */
    @PostMapping(value = "/regist", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<ApiResponse<Void>> changePrdctAct(
        @RequestPart("prdctActEtcBindingInDto") PrdctActEtcBindingInDto prdctActEtcBindingInDto,
        @RequestParam Map<String, MultipartFile> files,
        HttpSession session
    ) {

        if(prdctActEtcBindingInDto == null || prdctActEtcBindingInDto.getPrdctActInDto() == null || prdctActEtcBindingInDto.getInsttAuspcInDtoList() == null || prdctActEtcBindingInDto.getFileDetailInDtoList() == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        /******************************
         * 세션 정보 취득
         ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto) session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }
        
        PrdctActInDto prdctActInDto = prdctActEtcBindingInDto.getPrdctActInDto();

        /******************************
         * 작가회원인 경우 작가회원번호 리턴, 그렇지 않으면 일반회원번호 리턴
         ******************************/
        String mberNo = artistService.getMberNo(mberInfoOutDto.getMberNo(), mberInfoOutDto.getMberSbscrbTyCode());
        if(ObjectUtils.nullSafeEquals(mberInfoOutDto.getMberNo(), mberNo)) {
            //회원번호가 같은 경우 작가가 아니므로 예외 처리함
            throw new CustomException(ErrorCode.WRITR_NOT_FOUND);
        }

        /******************************
         * 대표 작품 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
         ******************************/
        List<FileDetailInDto> fileDetailInDtoList = prdctActEtcBindingInDto.getFileDetailInDtoList();
        FileDetailInDto fileDetailInDto = fileDetailInDtoList.stream().filter((item) -> ObjectUtils.nullSafeEquals("REPRESENTATIVE", item.getTrget())).findFirst().orElse(null);

        String reprsntPrdctFileNo = "";
        if(fileDetailInDto != null) {
            MultipartFile reprsntPrdctFile = files.get(fileDetailInDto.getFileKey());

            List<FileDtlsInDto> reprsntDtoList = new ArrayList<>();
            FileDtlsInDto reprsntDto = fileDtlsService.getFileDtls(reprsntPrdctFile, mberNo, FileUploadType.ARTWORK.name(), 1, null, null);
            reprsntDtoList.add(reprsntDto);
            reprsntPrdctFileNo = fileDtlsService.createListFileDtls(reprsntDtoList);
        }

        /******************************
         * 다음작품순번 조회
         ******************************/
        String prdctActNo = "";
        Integer prdctSn = 1;
        PrdctActOutDto prdctActOutDto = prdctActService.getNextPrdctSnByMberNo(mberNo);
        /**
         * 작품활동 등록 없는 경우
         */
        if(prdctActOutDto == null) {
            /******************************
             * 작품활동등록 및 작품활동번호 조회
             ******************************/
            prdctActNo = prdctActService.createPrdctAct(PrdctActInDto
                .builder()
                    .prdctSn(prdctSn)
                    .mberNo(mberNo)
                    .actTyCode(prdctActInDto.getActTyCode())
                    .actNm(prdctActInDto.getActNm())
                    .actBgnde(prdctActInDto.getActBgnde())
                    .actEndde(prdctActInDto.getActEndde())
                    .actPlace(prdctActInDto.getActPlace())
                    .reprsntPrdctFileNo(reprsntPrdctFileNo)
                    .actIntrcn(prdctActInDto.getActIntrcn())
                    .othbcAt(prdctActInDto.getOthbcAt())
                    .actTyFileNo(null)
                    .useAt("Y")
                    .creatMberNo(mberInfoOutDto.getMberNo())
                    .changeMberNo(mberInfoOutDto.getMberNo())
                .build());
        /**
         * 등록된 작품활동이 있는 경우
         */
        } else {
            prdctActNo = prdctActOutDto.getPrdctActNo();
            prdctSn = prdctActOutDto.getPrdctSn();

            prdctActService.createNextPrdctAct(PrdctActInDto
                .builder()
                    .prdctActNo(prdctActNo)
                    .prdctSn(prdctSn)
                    .mberNo(mberNo)
                    .actTyCode(prdctActInDto.getActTyCode())
                    .actNm(prdctActInDto.getActNm())
                    .actBgnde(prdctActInDto.getActBgnde())
                    .actEndde(prdctActInDto.getActEndde())
                    .actPlace(prdctActInDto.getActPlace())
                    .reprsntPrdctFileNo(reprsntPrdctFileNo)
                    .actIntrcn(prdctActInDto.getActIntrcn())
                    .othbcAt(prdctActInDto.getOthbcAt())
                    .useAt("Y")
                    .creatMberNo(mberInfoOutDto.getMberNo())
                    .changeMberNo(mberInfoOutDto.getMberNo())
                .build());
        }

        /******************************
         * 기관주최 등록
         ******************************/
        /**
         * 기관주최 등록 및 파일내역 등록
         */
        int index = 0;
        String insttAuspcNo = "";
        String reprsntFileNo = "";

        /**
         * 활동 유형에 따른 파일내역 등록
         */
        int actTyindex = 0;
        String actTyFileNo = "";

        for(FileDetailInDto inDto : fileDetailInDtoList) {
            if(ObjectUtils.nullSafeEquals("ORGANIZATION", inDto.getTrget() )) {

                MultipartFile file = files.get(inDto.getFileKey());

                InsttAuspcInDto insttAuspcInDto = prdctActEtcBindingInDto.getInsttAuspcInDtoList()
                                                    .stream()
                                                    .filter((item) -> ObjectUtils.nullSafeEquals(item.getLocalId(), inDto.getLocalId()))
                                                    .findFirst()
                                                    .orElse(null);
                if(insttAuspcInDto == null) {
                    throw new CustomException(ErrorCode.ESSNTL_NOT_FOUND);
                }

                insttAuspcInDto.setSn(index + 1);

                /**
                 * 기관주최의 foreign key
                 */
                insttAuspcInDto.setPrdctActNo(prdctActNo);
                insttAuspcInDto.setPrdctSn(prdctSn);
                insttAuspcInDto.setMberNo(mberNo);

                insttAuspcInDto.setUseAt("Y");
                insttAuspcInDto.setCreatMberNo(mberNo);
                insttAuspcInDto.setChangeMberNo(mberNo);

                List<FileDtlsInDto> insttAuspcList = new ArrayList<>();
                /**
                 * 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
                 */
                FileDtlsInDto insttAuspcFileDtlsInDto = fileDtlsService.getFileDtls(file, mberNo, FileUploadType.ARTWORK.name(), index + 1, null, null);
                insttAuspcList.add(insttAuspcFileDtlsInDto);

                // if(index == 0) {
                //     /******************************
                //      * 파일 내역 등록 및 파일번호 조회
                //      ******************************/
                //     reprsntFileNo = fileDtlsService.createListFileDtls(insttAuspcList);
                // } else {
                //     /******************************
                //      * 파일 내역 등록
                //      ******************************/
                //     fileDtlsService.createListNextFileDtls(reprsntFileNo, insttAuspcList);
                // }
                insttAuspcInDto.setReprsntFileNo(fileDtlsService.createListFileDtls(insttAuspcList));

                /**
                 * 기관주최등록 및 기관주최번호 조회
                 */
                if(index == 0) {
                    /******************************
                     * 기관주최등록 및 기관주최번호 조회
                     ******************************/
                    insttAuspcNo = insttAuspcService.createInsttAuspc(insttAuspcInDto); //첫번재 기관주최번호 생성
                } else {
                    insttAuspcInDto.setInsttAuspcNo(insttAuspcNo);
                    /******************************
                     * 기관주최등록
                     ******************************/
                    insttAuspcService.createNextInsttAuspc(insttAuspcInDto);
                }

                index++;
            } else if(ObjectUtils.nullSafeEquals("ACTIVITY_IMAGE", inDto.getTrget())) {
                
                MultipartFile file = files.get(inDto.getFileKey());

                List<FileDtlsInDto> fileDtlsList = new ArrayList<>();
                FileDtlsInDto fileDtlsInDto = fileDtlsService.getFileDtls(file, mberNo, FileUploadType.ARTWORK.name(), actTyindex + 1, inDto.getImageTyCode(), null);
                fileDtlsList.add(fileDtlsInDto);

                if(actTyindex == 0) {
                    /******************************
                     * 파일 내역 등록 및 파일번호 조회
                     ******************************/
                    actTyFileNo = fileDtlsService.createListFileDtls(fileDtlsList);
                } else {
                    /******************************
                     * 파일 내역 등록
                     ******************************/
                    fileDtlsService.createListNextFileDtls(actTyFileNo, fileDtlsList);
                }

                actTyindex++;
            }

        }

        /******************************
         * 활동유형파일번호 변경
         ******************************/
        prdctActService.changePrdctActByKey(PrdctActInDto
            .builder()
                .prdctActNo(prdctActNo)
                .prdctSn(prdctSn)
                .mberNo(mberNo)
                .actTyFileNo(actTyFileNo)
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build());

        return ResponseEntity.ok(ApiResponse.success("작품활동 등록 정상 처리했습니다.", null));
    }

    /**
     * 작품활동/기관주최 리스트/파일 내역 리스트 조회
     * @param prdctActInDto
     * @return
     */
    @PostMapping("/get")
    public ResponseEntity<ApiResponse<PrdctActEtcBindingOutDto>> getPrdctActEtc(@RequestBody PrdctActInDto prdctActInDto) {
        if(prdctActInDto == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        /******************************
         * 작품활동번호가 없으면 성공으로 리턴
         * 작품활동 등록 전 대상인 경우
         ******************************/
        if(prdctActInDto.getPrdctActNo() == null || "".equals(prdctActInDto.getPrdctActNo()) ) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }

        /******************************
         * 작품활동 조회
         ******************************/
        PrdctActOutDto prdctActOutDto = prdctActService.getPrdctActByPrdctActNoAndSnAndMberNo(prdctActInDto);
        if(prdctActOutDto == null || ObjectUtils.nullSafeEquals("N", prdctActOutDto.getUseAt())) {
            throw new CustomException(ErrorCode.PRDCT_ACT_NOT_FOUND);
        }

        FileDtlsOutDto reprsntPrdctFileDtls = null;
        /******************************
         * 파일 내역 리스트 조회. 단, 한건 조회
         ******************************/
        StringBuffer sb = new StringBuffer();
        if(prdctActOutDto.getReprsntPrdctFileNo() != null && !prdctActOutDto.getReprsntPrdctFileNo().isEmpty()) {
            reprsntPrdctFileDtls = fileDtlsService.getList(prdctActOutDto.getReprsntPrdctFileNo()).get(0);
            // sb = new StringBuffer();
            // sb.append("/api/file/");
            // sb.append(reprsntPrdctFileDtls.getFileNo());
            // sb.append("/");
            // sb.append(reprsntPrdctFileDtls.getSn());
    
            // reprsntPrdctFileDtls.setFileUrl(sb.toString());
        }

        /******************************
         * 기관주최 리스트 조회
         ******************************/
        List<InsttAuspcOutDto> insttAuspcOutDtoList =  insttAuspcService.getListInsttAuspcByPrdctActNoAndPrdctSnAndMberNo(InsttAuspcInDto
            .builder()
                .prdctActNo(prdctActInDto.getPrdctActNo())
                .prdctSn(prdctActInDto.getPrdctSn())
                .mberNo(prdctActInDto.getMberNo())
            .build());

        List<FileDtlsOutDto> insttAuspcFileDtlsList = new ArrayList<>();
        for(InsttAuspcOutDto insttAuspcOutDto : insttAuspcOutDtoList) {
            /******************************
             * 파일 내역 리스트 조회. 단, 한건 조회
             ******************************/
            FileDtlsOutDto fileDtlsOutDto = fileDtlsService.getList(insttAuspcOutDto.getReprsntFileNo()).get(0);
            // sb = new StringBuffer();
            // sb.append("/api/file/");
            // sb.append(fileDtlsOutDto.getFileNo());
            // sb.append("/");
            // sb.append(fileDtlsOutDto.getSn());

            // fileDtlsOutDto.setFileUrl(sb.toString());

            insttAuspcOutDto.setImage(fileDtlsOutDto);

            insttAuspcFileDtlsList.add(fileDtlsOutDto);
        }
        
        List<FileDtlsOutDto> actTyFileDtlsList = null;
        /******************************
         * 파일 내역 리스트 조회
         ******************************/
        if(prdctActOutDto.getActTyFileNo() != null && !prdctActOutDto.getActTyFileNo().isEmpty()) {
            actTyFileDtlsList = fileDtlsService.getList(prdctActOutDto.getActTyFileNo());
            // for(FileDtlsOutDto fileDtlsOutDto : actTyFileDtlsList) {
            //     sb = new StringBuffer();
            //     sb.append("/api/file/");
            //     sb.append(fileDtlsOutDto.getFileNo());
            //     sb.append("/");
            //     sb.append(fileDtlsOutDto.getSn());
    
            //     fileDtlsOutDto.setFileUrl(sb.toString());
            // }
        }

        return ResponseEntity.ok(ApiResponse.success(PrdctActEtcBindingOutDto
                .builder()
                    .prdctActOutDto(prdctActOutDto)
                    .insttAuspcOutDtoList(insttAuspcOutDtoList)
                    .reprsntPrdctFileDtls(reprsntPrdctFileDtls)
                    .actTyFileDtlsList(actTyFileDtlsList)
                    .insttAuspcFileDtlsList(insttAuspcFileDtlsList)
                .build()));
    }

    /**
     * 작품활동 리스트 조회
     * @param session
     * @return
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<PrdctActBindingOutDto>> getListPrdctAct(HttpSession session) {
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

        List<PrdctActOutDto> prdctActOutDtoList = prdctActService.getListPrdctActByMberNo(mberNo);
        List<FileDtlsOutDto> fileDtlsOutDtoList = new ArrayList<>();
        for(PrdctActOutDto prdctActOutDto: prdctActOutDtoList) {
            /******************************
             * 파일 내역 리스트 조회. 단, 한건 조회
             ******************************/
            if(prdctActOutDto.getReprsntPrdctFileNo() != null && !prdctActOutDto.getReprsntPrdctFileNo().isEmpty()) {
                FileDtlsOutDto reprsntPrdctFileDtls = fileDtlsService.getList(prdctActOutDto.getReprsntPrdctFileNo()).get(0);
                // StringBuffer sb = new StringBuffer();
                // sb.append("/api/file/");
                // sb.append(reprsntPrdctFileDtls.getFileNo());
                // sb.append("/");
                // sb.append(reprsntPrdctFileDtls.getSn());
        
                // reprsntPrdctFileDtls.setFileUrl(sb.toString());
    
                fileDtlsOutDtoList.add(reprsntPrdctFileDtls);
            }
        }

        return ResponseEntity.ok(ApiResponse.success(PrdctActBindingOutDto
                .builder()
                    .prdctActOutDtoList(prdctActOutDtoList)
                    .fileDtlsOutDtoList(fileDtlsOutDtoList)
                .build()));
    }

    /**
     * 작품 활동 내역 리스트 조회
     * @param mberNo
     * @return
     */
    @GetMapping("/hist")
    public ResponseEntity<ApiResponse<Map<Year, List<PrdctActOutDto>>>> getDetail(@RequestParam String mberNo, @RequestParam String code) {
        if(mberNo == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        if(ObjectUtils.nullSafeEquals("ALL", code)) {
            code = "";
        }

        /******************************
         * 그룹코드, 상위코드, 회원번호로 작품 활동 내역 리스트 조회
         ******************************/
        Map<Year, List<PrdctActOutDto>> map = prdctActService.getListPrdctActByCodeAndMberNo("ACT_TY", code, mberNo)
            .stream()
            .sorted(Comparator.comparing(PrdctActOutDto::getActBgnde) //활동 시작일 오름차순 정렬
                            .thenComparing(PrdctActOutDto::getActEndde) //시작일이 같으면 종료일 오름차순 정렬
            )
            .collect(
                Collectors.groupingBy(
                    dto -> Year.from(dto.getActBgnde()), //그룹화 기준
                    () -> new TreeMap<Year, List<PrdctActOutDto>>(Comparator.reverseOrder()), //Map 오른차순 생성 이후 Key 내림차순 정렬
                    Collectors.toList() //그룹별 데이터 처리 방식 지정
                )
            );

        return ResponseEntity.ok(ApiResponse.success(map));
    }

    /**
     * 작품활동, 기관주최 등 사용여부 'N' 처리
     * @param prdctActInDto
     * @param session
     * @return
     */
    @PostMapping("/del")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> delPrdctActEtc(@RequestBody PrdctActInDto prdctActInDto, HttpSession session) {
        /******************************
         * 작품활동 요청 확인
         ******************************/
        if(prdctActInDto == null) {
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
         * 기관주최 리스트 조회
         ******************************/
        List<InsttAuspcOutDto> insttAuspcOutDtoList =  insttAuspcService.getListInsttAuspcByPrdctActNoAndPrdctSnAndMberNo(InsttAuspcInDto
            .builder()
                .prdctActNo(prdctActInDto.getPrdctActNo())
                .prdctSn(prdctActInDto.getPrdctSn())
                .mberNo(prdctActInDto.getMberNo())
            .build()).stream().filter((item) -> ObjectUtils.nullSafeEquals("Y", item.getUseAt())).toList();

        int cnt = 0;
        for(InsttAuspcOutDto insttAuspcOutDto: insttAuspcOutDtoList) {
            /******************************
             * 기관주최 대표 파일번호로 사용여부 'N' 변경
             ******************************/
            cnt = fileDtlsService.chgFileDtlsByFileNo(mberInfoOutDto.getMberNo(), insttAuspcOutDto.getReprsntFileNo());
            if(cnt == 0) {
                throw new CustomException(ErrorCode.FILE_DTLS_NOT_FOUND);
            }

            /******************************
             * 사용여부 'N' 으로 변경
             ******************************/
            cnt = insttAuspcService.changeInsttAuspcByInsttAuspcNoAndSn(InsttAuspcInDto
                .builder()
                    .changeMberNo(mberInfoOutDto.getMberNo())
                    .insttAuspcNo(insttAuspcOutDto.getInsttAuspcNo())
                    .sn(insttAuspcOutDto.getSn())
                .build());

            if(cnt == 0) {
                throw new CustomException(ErrorCode.INSTT_AUSPC_NOT_FOUND);
            }
        }

        /******************************
         * 작품활동 조회
         ******************************/
        PrdctActOutDto prdctActOutDto = prdctActService.getPrdctActByPrdctActNoAndSnAndMberNo(prdctActInDto);
        if(prdctActOutDto == null || ObjectUtils.nullSafeEquals("N", prdctActOutDto.getUseAt())) {
            throw new CustomException(ErrorCode.PRDCT_ACT_NOT_FOUND);
        }

        String reprsntPrdctFileNo = prdctActOutDto.getReprsntPrdctFileNo();
        String actTyFileNo = prdctActOutDto.getActTyFileNo();

        if(reprsntPrdctFileNo != null && !reprsntPrdctFileNo.isEmpty()) {
            /******************************
             * 대표 파일번호로 사용여부 'N' 변경
             ******************************/
            fileDtlsService.chgFileDtlsByFileNo(mberInfoOutDto.getMberNo(), reprsntPrdctFileNo);
        }

        /******************************
         * 활동유형 파일번호로 사용여부 'N' 변경
         ******************************/
        if(actTyFileNo != null && !actTyFileNo.isEmpty()) {
            cnt = fileDtlsService.chgFileDtlsByFileNo(mberInfoOutDto.getMberNo(), actTyFileNo);
            if(cnt == 0) {
                throw new CustomException(ErrorCode.FILE_DTLS_NOT_FOUND);
            }
        }

        prdctActInDto.setActTyFileNo(null);
        prdctActInDto.setUseAt("N");
        prdctActInDto.setChangeMberNo(mberInfoOutDto.getMberNo());

        /******************************
         * 사용여부 'N' 변경
         ******************************/
        prdctActService.changePrdctActByKey(prdctActInDto);

        return ResponseEntity.ok(ApiResponse.success("작품활동 및 파일내역 삭제 완료했습니다.", null));
    }

    @PutMapping(value = "/change", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<ApiResponse<Void>> changePrdctActEtc(
        @RequestPart("prdctActEtcBindingInDto") PrdctActEtcChangeBindingInDto prdctActEtcChangeBindingInDto,
        @RequestParam Map<String, MultipartFile> files,
        HttpSession session
    ) {
        if(prdctActEtcChangeBindingInDto == null) {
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

        String prdctActNo = prdctActEtcChangeBindingInDto.getPrdctActNo();
        Integer prdctSn = prdctActEtcChangeBindingInDto.getPrdctSn();

        /******************************
         * 작품활동 조회
         ******************************/
        PrdctActOutDto prdctActOutDto = prdctActService.getPrdctActByPrdctActNoAndSnAndMberNo(PrdctActInDto
            .builder()
                .prdctActNo(prdctActNo)
                .prdctSn(prdctSn)
                .mberNo(mberNo)
            .build()
        );

        if(prdctActOutDto == null || ObjectUtils.nullSafeEquals("N", prdctActOutDto.getUseAt())) {
            throw new CustomException(ErrorCode.PRDCT_ACT_NOT_FOUND);
        }

        /******************************************************************************************
         * 작품활동, 기관주최, 활동유형 이미지 삭제
         ******************************************************************************************/
        List<FileDtlsInDto> deleteFileDtlsList = prdctActEtcChangeBindingInDto.getDeleteFiles();
        for(FileDtlsInDto delFileDtlsInDto : deleteFileDtlsList) {
            /******************************
             * 파일번호와 순번으로 사용여부 'N' 변경
             ******************************/
            delFileDtlsInDto.setChangeMberNo(mberNo);
            int cnt = fileDtlsService.chgFileDtlsByFileNoAndSn(delFileDtlsInDto);
            if(cnt == 0) {
                throw new CustomException(ErrorCode.FILE_DTLS_NOT_FOUND);
            }
        }

        /******************************************************************************************
         * 작품활동 변경 및 대표 이미지 등록
         ******************************************************************************************/
        /**
         * 작품활동 대표 이미지 등록 처리
         */
        List<FileDetailInDto> fileDetailInDtoList = prdctActEtcChangeBindingInDto.getFileDetailInDtoList();
        FileDetailInDto fileDetailInDto = fileDetailInDtoList.stream().filter((item) -> ObjectUtils.nullSafeEquals("REPRESENTATIVE", item.getTrget())).findFirst().orElse(null);

        String reprsntPrdctFileNo = "";
        if(fileDetailInDto != null) {
            MultipartFile reprsntPrdctFile = files.get(fileDetailInDto.getFileKey());
            if(reprsntPrdctFile == null) {
                throw new CustomException(ErrorCode.FILE_NOT_FOUND);
            }

            /**
             * 작품활동 대표 이미지 파일은 필수가 아님.
             */
            List<FileDtlsInDto> reprsntDtoList = new ArrayList<>();
            /******************************
             * 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
             ******************************/
            FileDtlsInDto reprsntDto = fileDtlsService.getFileDtls(reprsntPrdctFile, mberNo, FileUploadType.ARTWORK.name(), 1, null, null);
            reprsntDtoList.add(reprsntDto);
            reprsntPrdctFileNo = fileDtlsService.createListFileDtls(reprsntDtoList);

            PrdctActInDto prdctActInDto = prdctActEtcChangeBindingInDto.getPrdctActInDto();
            /**
             * 작품활동 내역에 변경이 없는 경우
             */
            if(prdctActInDto == null) {
                /******************************
                 * 작품활동 변경
                 ******************************/
                if(reprsntPrdctFile != null) {
                    prdctActService.changePrdctActByKey(PrdctActInDto
                        .builder()
                            .prdctActNo(prdctActNo)
                            .prdctSn(prdctSn)
                            .mberNo(mberNo)
                            .reprsntPrdctFileNo(reprsntPrdctFileNo)
                            .changeMberNo(mberNo)
                        .build()
                    );
                }
            /**
             * 작품활동 내역에 변경이 있는 경우
             */
            } else {
                /******************************
                 * 작품활동 변경
                 ******************************/
                prdctActService.changePrdctActByKey(PrdctActInDto
                    .builder()
                        .prdctActNo(prdctActNo)
                        .prdctSn(prdctSn)
                        .mberNo(mberNo)
                        .actTyCode(prdctActInDto.getActTyCode())
                        .actNm(prdctActInDto.getActNm())
                        .actBgnde(prdctActInDto.getActBgnde())
                        .actEndde(prdctActInDto.getActEndde())
                        .actPlace(prdctActInDto.getActPlace())
                        .reprsntPrdctFileNo(reprsntPrdctFileNo)
                        .actIntrcn(prdctActInDto.getActIntrcn())
                        .othbcAt(prdctActInDto.getOthbcAt())
                        .changeMberNo(mberNo)
                    .build()
                );
            }
        /**
         * 작품활동 대표 이미지 파일이 없는 경우
         */
        } else {
            PrdctActInDto prdctActInDto = prdctActEtcChangeBindingInDto.getPrdctActInDto();
            if(prdctActInDto != null) {
                /******************************
                 * 작품활동 변경
                 ******************************/
                prdctActService.changePrdctActByKey(PrdctActInDto
                    .builder()
                        .prdctActNo(prdctActNo)
                        .prdctSn(prdctSn)
                        .mberNo(mberNo)
                        .actTyCode(prdctActInDto.getActTyCode())
                        .actNm(prdctActInDto.getActNm())
                        .actBgnde(prdctActInDto.getActBgnde())
                        .actEndde(prdctActInDto.getActEndde())
                        .actPlace(prdctActInDto.getActPlace())
                        .actIntrcn(prdctActInDto.getActIntrcn())
                        .othbcAt(prdctActInDto.getOthbcAt())
                        .changeMberNo(mberNo)
                    .build()
                );
            }
        }

        /******************************************************************************************
         * 기관주최 삭제
         ******************************************************************************************/
        List<InsttAuspcInDto> insttAuspcInDtoList = prdctActEtcChangeBindingInDto.getDeleteInsttAuspcList();
        for(InsttAuspcInDto insttAuspcInDto: insttAuspcInDtoList) {
            insttAuspcInDto.setChangeMberNo(mberNo);
            /******************************
             * 사용여부 'N' 으로 변경
             ******************************/
            insttAuspcService.changeInsttAuspcByInsttAuspcNoAndSn(insttAuspcInDto);
        }

        /******************************************************************************************
         * 기관주최 변경
         ******************************************************************************************/
        List<InsttAuspcChangeInDto> insttAuspcChangeInDtoList = prdctActEtcChangeBindingInDto.getChangeInsttAuspcList();
        for(InsttAuspcChangeInDto insttAuspcChangeInDto: insttAuspcChangeInDtoList) {
            InsttAuspcInDto insttAuspcInDto = insttAuspcChangeInDto.getChangedFields();
            insttAuspcInDto.setInsttAuspcNo(insttAuspcChangeInDto.getInsttAuspcNo());
            insttAuspcInDto.setSn(insttAuspcChangeInDto.getSn());
            insttAuspcInDto.setChangeMberNo(mberNo);

            /******************************
             * 기관주최 변경
             ******************************/
            insttAuspcService.changeInsttAuspcByKey(insttAuspcInDto);
        }

        for(FileDetailInDto inDto: fileDetailInDtoList) {
            if(ObjectUtils.nullSafeEquals("ORGANIZATION", inDto.getTrget() )) {
                /**
                 * 기존 파일 삭제 및 기존 파일 대체
                 */
                if(inDto.getInsttAuspcNo() == null) {
                    continue;
                }

                MultipartFile file = files.get(inDto.getFileKey());
                /**
                 * 기관주최는 이미지 파일은 필수임.
                 */
                if(file == null) {
                    throw new CustomException(ErrorCode.FILE_NOT_FOUND);
                }

                String insttAuspcNo = inDto.getInsttAuspcNo();
                Integer sn = inDto.getSn();

                List<FileDtlsInDto> insttAuspcList = new ArrayList<>();
                /**
                 * 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
                 */
                FileDtlsInDto insttAuspcFileDtlsInDto = fileDtlsService.getFileDtls(file, mberNo, FileUploadType.ARTWORK.name(), 1, null, null);
                insttAuspcList.add(insttAuspcFileDtlsInDto);

                String reprsntFileNo = fileDtlsService.createListFileDtls(insttAuspcList);

                /******************************
                 * 기관주최 변경
                 ******************************/
                insttAuspcService.changeInsttAuspcByKey(InsttAuspcInDto
                    .builder()
                        .insttAuspcNo(insttAuspcNo)
                        .sn(sn)
                        .changeMberNo(mberNo)
                        .reprsntFileNo(reprsntFileNo)
                    .build());
            }
        }
        /******************************************************************************************
         * 기관주최 추가 및 기관주최 대표 파일 번호 추가 및 활동유형 이미지 파일 추가
         ******************************************************************************************/
        int index = 0;
        String insttAuspcNo = "";
        // String reprsntFileNo = "";

        /******************************
         * 다음순번 및 기관주최번호 조회
         ******************************/
        InsttAuspcOutDto insttAuspcOutDto = insttAuspcService.getNextSnByMberNo(prdctActNo, prdctSn, mberNo);
        if(insttAuspcOutDto != null) {
            insttAuspcNo = insttAuspcOutDto.getInsttAuspcNo();
            index = insttAuspcOutDto.getSn();
        }

        /**
         * 활동유형 이미지 파일은 필수임.
         */
        String actTyFileNo = prdctActOutDto.getActTyFileNo();
        // if(actTyFileNo == null) {
        //     throw new CustomException(ErrorCode.ESSNTL_NOT_FOUND);
        // }

        /******************************
         * 최종 순번 조회
         ******************************/
        int actTyindex;
        FileDtlsOutDto fileDtlsOutDto = fileDtlsService.getNextSnByFileNo(actTyFileNo);
        if(fileDtlsOutDto == null) {
            actTyindex = 1;
        } else {
            actTyindex = fileDtlsOutDto.getSn();
        }

        /**
         * 활동 유형에 따른 파일내역 등록
         */
        // int actTyindex = fileDtlsOutDto.getSn() != null ? fileDtlsOutDto.getSn() : 1;
        
        for(FileDetailInDto inDto: fileDetailInDtoList) {
            /**
             * 기관주최 추가 및 파일내역 추가
             */
            if(ObjectUtils.nullSafeEquals("ORGANIZATION", inDto.getTrget() )) {
                if(inDto.getLocalId() == null) {
                    continue;
                }

                MultipartFile file = files.get(inDto.getFileKey());
                /**
                 * 기관주최는 이미지 파일은 필수임.
                 */
                if(file == null) {
                    throw new CustomException(ErrorCode.FILE_NOT_FOUND);
                }

                InsttAuspcInDto insttAuspcInDto = prdctActEtcChangeBindingInDto.getAditInsttAuspcList()
                                                    .stream()
                                                    .filter((item) -> ObjectUtils.nullSafeEquals(item.getLocalId(), inDto.getLocalId()))
                                                    .findFirst()
                                                    .orElse(null);
                if(insttAuspcInDto == null) {
                    throw new CustomException(ErrorCode.INSTT_AUSPC_NOT_FOUND);
                }

                insttAuspcInDto.setSn(index + 1);

                /**
                 * 기관주최의 foreign key
                 */
                insttAuspcInDto.setPrdctActNo(prdctActNo);
                insttAuspcInDto.setPrdctSn(prdctSn);
                insttAuspcInDto.setMberNo(mberNo);

                insttAuspcInDto.setUseAt("Y");
                insttAuspcInDto.setCreatMberNo(mberNo);
                insttAuspcInDto.setChangeMberNo(mberNo);

                List<FileDtlsInDto> insttAuspcList = new ArrayList<>();
                /**
                 * 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
                 */
                FileDtlsInDto insttAuspcFileDtlsInDto = fileDtlsService.getFileDtls(file, mberNo, FileUploadType.ARTWORK.name(), index + 1, null, null);
                insttAuspcList.add(insttAuspcFileDtlsInDto);

                /**
                 * 작품활동의 기관주최는 필수값이 아니기 때문에 최초 등록할 수 있음.
                 */
                // if(index == 0) {
                //     /******************************
                //      * 파일 내역 등록 및 파일번호 조회
                //      ******************************/
                //     reprsntFileNo = fileDtlsService.createListFileDtls(insttAuspcList);
                // } else {
                //     /******************************
                //      * 파일 내역 등록
                //      ******************************/
                //     if(reprsntFileNo == null || "".equals(reprsntFileNo)) { //기관주최 등록 이력이 있는 경우도 있기 때문에 체크 필요
                //         reprsntFileNo = fileDtlsService.createListFileDtls(insttAuspcList);
                //     } else { //다음 파일내역 등록
                //         fileDtlsService.createListNextFileDtls(reprsntFileNo, insttAuspcList);
                //     }
                // }


                insttAuspcInDto.setReprsntFileNo(fileDtlsService.createListFileDtls(insttAuspcList));

                /**
                 * 작품활동의 기관주최는 필수값이 아니기 때문에 최초 등록할 수 있음.
                 */
                if(index == 0) {
                    /******************************
                     * 기관주최등록 및 기관주최번호 조회
                     ******************************/
                    insttAuspcNo = insttAuspcService.createInsttAuspc(insttAuspcInDto); //첫번재 기관주최번호 생성
                } else {
                    if(insttAuspcNo == null || "".equals(insttAuspcNo)) { //기관주최 등록 이력이 있는 경우도 있기 때문에 체크 필요
                        insttAuspcNo = insttAuspcService.createInsttAuspc(insttAuspcInDto); //첫번재 기관주최번호 생성
                    } else {
                        insttAuspcInDto.setInsttAuspcNo(insttAuspcNo);
                        /******************************
                         * 기관주최등록
                         ******************************/
                        insttAuspcService.createNextInsttAuspc(insttAuspcInDto);
                    }
                }

                index++;
            /**
             * 활동유형 파일 내역 추가
             */
            } else if(ObjectUtils.nullSafeEquals("ACTIVITY_IMAGE", inDto.getTrget())) {
                MultipartFile file = files.get(inDto.getFileKey());
                /**
                 * 활동유형 이미지 파일은 필수임.
                 */
                if(file == null) {
                    throw new CustomException(ErrorCode.FILE_NOT_FOUND);
                }

                List<FileDtlsInDto> fileDtlsList = new ArrayList<>();
                FileDtlsInDto fileDtlsInDto = fileDtlsService.getFileDtls(file, mberNo, FileUploadType.ARTWORK.name(), actTyindex, inDto.getImageTyCode(), null);
                fileDtlsList.add(fileDtlsInDto);

                /******************************
                 * 파일 내역 등록
                 ******************************/
                fileDtlsService.createListNextFileDtls(actTyFileNo, fileDtlsList);

                actTyindex++;
            }
        }

        /******************************************************************************************
         * 활동유형의 이미지 파일 내역 이미지유형코드 변경
         ******************************************************************************************/
        List<FileDtlsInDto> fileDtlsInDtoList = prdctActEtcChangeBindingInDto.getChangeImageTyCode();
        for(FileDtlsInDto fileDtlsInDto: fileDtlsInDtoList) {
            fileDtlsInDto.setChangeMberNo(mberNo);
            /******************************
             * 이미지유형코드 변경
             ******************************/
            fileDtlsService.chgImageTyCodeByFileNoAndSn(fileDtlsInDto);
        }

        return ResponseEntity.ok(ApiResponse.success("작품활동, 기관주최, 이미지 변경 처리했습니다", null));
    }
}
