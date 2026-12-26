package com.gallery.api.artist.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.gallery.api.artist.dto.WritrInfoBindingDto;
import com.gallery.api.artist.dto.WritrInfoBindingOutDto;
import com.gallery.api.artist.dto.WritrJdgmnInfoBindingDto;
import com.gallery.api.artist.dto.WritrJdgmnInfoBindingOutDto;
import com.gallery.api.artist.dto.WritrJdgmnInfoCntDto;
import com.gallery.api.artist.dto.WritrPrdctEtcBindingOutDto;
import com.gallery.api.artist.dto.WritrPrdctInfoBindingOutDto;
import com.gallery.api.artist.dto.WritrProfileBindingOutDto;
import com.gallery.api.artist.dto.in.GenreInfoInDto;
import com.gallery.api.artist.dto.in.WritrCareerInDto;
import com.gallery.api.artist.dto.in.WritrInfoInDto;
import com.gallery.api.artist.dto.in.WritrJdgmnChangeHistInDto;
import com.gallery.api.artist.dto.in.WritrSttusChangeHistInDto;
import com.gallery.api.artist.dto.in.WritrUrlInDto;
import com.gallery.api.artist.dto.out.WritrCareerOutDto;
import com.gallery.api.artist.dto.out.WritrInfoOutDto;
import com.gallery.api.artist.dto.out.WritrUrlOutDto;
import com.gallery.api.artist.service.GenreInfoService;
import com.gallery.api.artist.service.WritrCareerService;
import com.gallery.api.artist.service.WritrInfoService;
import com.gallery.api.artist.service.WritrJdgmnChangeHistService;
import com.gallery.api.artist.service.WritrSttusChangeHistService;
import com.gallery.api.artist.service.WritrUrlService;
import com.gallery.api.common.ArtistService;
import com.gallery.api.file.dto.in.FileDtlsInDto;
import com.gallery.api.file.dto.out.FileDtlsOutDto;
import com.gallery.api.file.service.FileDtlsService;
import com.gallery.api.jdgmn.dto.in.JdgmnCeckDetailInDto;
import com.gallery.api.jdgmn.dto.out.JdgmnCeckDetailOutDto;
import com.gallery.api.jdgmn.service.JdgmnCeckDetailService;
import com.gallery.api.member.dto.in.MberNtcnIemSetupInDto;
import com.gallery.api.member.dto.in.MberNtcnSetupInDto;
import com.gallery.api.member.dto.out.MberInfoOutDto;
import com.gallery.api.member.service.MberInfoService;
import com.gallery.api.member.service.MberNtcnIemSetupService;
import com.gallery.api.member.service.MberNtcnSetupService;
import com.gallery.api.ntcn.dto.out.NtcnTyOutDto;
import com.gallery.api.ntcn.service.NtcnTyService;
import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;
import com.gallery.api.prdct.dto.out.PrdctActOutDto;
import com.gallery.api.prdct.dto.out.PrdctListOutDto;
import com.gallery.api.prdct.dto.out.UserRespnsProcessDtlsOutDto;
import com.gallery.api.prdct.service.PrdctActService;
import com.gallery.api.prdct.service.PrdctListService;
import com.gallery.api.prdct.service.UserRespnsProcessDtlsService;
import com.gallery.api.role.dto.in.MberRoleInDto;
import com.gallery.api.role.dto.in.RoleInfoInDto;
import com.gallery.api.role.dto.out.MberRoleOutDto;
import com.gallery.api.role.dto.out.RoleInfoOutDto;
import com.gallery.api.role.service.MberRoleService;
import com.gallery.api.role.service.RoleInfoService;
import com.gallery.commn.ApiResponse;
import com.gallery.commn.ErrorCode;
import com.gallery.commn.FileUploadType;
import com.gallery.commn.StcCommVari;
import com.gallery.commn.exception.CustomException;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/artist")
@RequiredArgsConstructor
public class WritrInfoController {
    private final PrdctActService prdctActService;

    private final MberInfoService mberInfoService;

    private final WritrInfoService writrInfoService;

    private final WritrSttusChangeHistService writrSttusChangeHistService;

    private final WritrUrlService writrUrlService;

    private final WritrCareerService writrCareerService;

    private final FileDtlsService fileDtlsService;

    private final GenreInfoService genreInfoService;

    private final WritrJdgmnChangeHistService writrJdgmnChangeHistService;

    private final ArtistService artistService;

    private final RoleInfoService roleInfoService;

    private final MberRoleService mberRoleService;

    private final NtcnTyService ntcnTyService;

    private final MberNtcnSetupService mberNtcnSetupService;

    private final MberNtcnIemSetupService mberNtcnIemSetupService;

    private final JdgmnCeckDetailService jdgmnCeckDetailService;

    private final PrdctListService prdctListService;

    private final UserRespnsProcessDtlsService userRespnsProcessDtlsService;

    @Value("${prdct.max-retrieve-count}")
    private Integer prdctListMaxCnt;

    @Value("${prdctact.max-retrieve-count}")
    private Integer prdctActMaxCnt;

    private static Logger logger = LoggerFactory.getLogger(WritrInfoController.class);

    /**
     * 작가 등록 신청
     * 작가 등록 신청만 한 상태이기 때문에 승인이 나기 전까지는 작가가 아님.
     * @param writrInfoBindingDto
     * @param reprsntPrdctFile
     * @param writrFile
     * @param session
     * @return
     */
    @PostMapping(value = "/regist", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<ApiResponse<Void>> writrInfoRegist(
        @RequestPart("writrInfoBindingDto") WritrInfoBindingDto writrInfoBindingDto,
        @RequestPart("reprsntPrdctFile") MultipartFile reprsntPrdctFile,
        @RequestPart("writrFile") MultipartFile writrFile,
        HttpSession session) {
        
        if(reprsntPrdctFile == null || reprsntPrdctFile.isEmpty()) {
            throw new CustomException(ErrorCode.FILE_NULL_ISEMPTY);
        }

        if(writrFile == null || writrFile.isEmpty()) {
            throw new CustomException(ErrorCode.FILE_NULL_ISEMPTY);
        }

        if(writrInfoBindingDto == null || writrInfoBindingDto.getWritrCareerInDtoList() == null || writrInfoBindingDto.getWritrInfoInDto() == null ||  writrInfoBindingDto.getWritrUrlInDtoList() == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        WritrInfoInDto writrInfoInDto = writrInfoBindingDto.getWritrInfoInDto();
        List<WritrCareerInDto> writrCareerInDtoList = writrInfoBindingDto.getWritrCareerInDtoList();
        List<WritrUrlInDto> writrUrlInDtoList = writrInfoBindingDto.getWritrUrlInDtoList();

        /******************************
         * 1. 세션 정보 취득
         * 2. 회원번호 및 가입유형코드 조회
         ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto)session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }
        String gnrlMberNo = mberInfoOutDto.getMberNo();

        /******************************
         * 회원번호로 작가 정보가 있는지 확인. 작가가 있으면 예외 처리
         ******************************/
        WritrInfoOutDto writrInfoOutDto = writrInfoService.getWritrInfoByGnrlMberNo(gnrlMberNo);

        if(writrInfoOutDto != null) {
            throw new CustomException(ErrorCode.WRITR_FOUND);
        }

        writrInfoInDto.setGnrlMberNo(gnrlMberNo);
        writrInfoInDto.setCreatMberNo(gnrlMberNo);
        writrInfoInDto.setChangeMberNo(gnrlMberNo);
        writrInfoInDto.setJdgmnSttusCode(StcCommVari.JDGMN_STTUS_PEND);
        writrInfoInDto.setMberSttusCode(StcCommVari.MBER_STTUS_ACTV);

        /******************************
         * 작가정보등록 및 작가회원번호 조회
         ******************************/
        String mberNo = writrInfoService.createWritrInfo(writrInfoInDto);

        /******************************
         * 작가상태변경이력 등록
         ******************************/
        writrSttusChangeHistService.createWritrSttusChangeHist(WritrSttusChangeHistInDto
            .builder()
                .mberNo(mberNo)
                .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                .writrSttusCode(StcCommVari.WRITR_STTUS_ACTV)
                .writrChangeResnCode(null)
                .resnDetail(null)
                .creatMberNo(gnrlMberNo)
                .changeMberNo(gnrlMberNo)
            .build());

        /******************************
         * 작가심사변경이력 등록
         ******************************/
        writrJdgmnChangeHistService.createWritrJdgmnChangeHist(WritrJdgmnChangeHistInDto
            .builder()
                .mberNo(mberNo)
                .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                .jdgmnSttusCode(StcCommVari.JDGMN_STTUS_PEND)
                .creatMberNo(gnrlMberNo)
                .changeMberNo(gnrlMberNo)
            .build()
        );
            
        /******************************
         * 작가 URL 등록 및 URL 번호 조회
        ******************************/
        writrUrlInDtoList.stream().forEach((dto) -> {
            dto.setMberNo(mberNo);
            dto.setChangeMberNo(gnrlMberNo);
            dto.setCreatMberNo(gnrlMberNo);
        });

        writrUrlService.creatListWritrUrl(writrUrlInDtoList);

        /******************************
         * 작가경력 등록 및 경력번호 조회
        ******************************/
        writrCareerInDtoList.stream().forEach((dto) -> {
            dto.setMberNo(mberNo);
            dto.setCreatMberNo(gnrlMberNo);
            dto.setChangeMberNo(gnrlMberNo);
        });

        writrCareerService.createWritrCarrer(writrCareerInDtoList);

        /******************************
         * 대표 작품 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
         ******************************/
        List<FileDtlsInDto> reprsntDtoList = new ArrayList<>();
        FileDtlsInDto reprsntDto = fileDtlsService.getFileDtls(reprsntPrdctFile, mberNo, FileUploadType.ARTWORK.name(), 1, null, null);
        reprsntDtoList.add(reprsntDto);
        String reprsntPrdctFileNo = fileDtlsService.createListFileDtls(reprsntDtoList);

        /******************************
         * 작가 프로필 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
         ******************************/
        List<FileDtlsInDto> writrDtoList = new ArrayList<>();
        FileDtlsInDto writrDto = fileDtlsService.getFileDtls(writrFile, mberNo, FileUploadType.ARTIST_PROFILE.name(), 1, null, null);
        writrDtoList.add(writrDto);
        String writrFileNo = fileDtlsService.createListFileDtls(writrDtoList);

        /******************************
         * 작가 파일 번호 및 대표 작품 파일 번호 변경
         ******************************/
        writrInfoService.chgWritrInfoByMberNo(WritrInfoInDto
            .builder()
                .mberNo(mberNo)
                .writrFileNo(writrFileNo)
                .reprsntPrdctFileNo(reprsntPrdctFileNo)
                .changeMberNo(gnrlMberNo)
            .build());

        /**
         * session 객체 작가로 교체
         */
        // mberInfoOutDto.setMberSbscrbTyCode(StcCommVari.MBER_SBSCRB_TY_ARTS);
        // session.setAttribute("loginMember", mberInfoOutDto);
        NtcnTyOutDto ntcnTyOutDto;
        String cn = "";
        String trgetNo = "";

        String[] list = {"APPLICANT", "ADMIN"};
        for(String str: list) {
            String ntcnTagetMberNo = "";
            if(ObjectUtils.nullSafeEquals(str, "APPLICANT")) {
                ntcnTagetMberNo = gnrlMberNo; //일반회원번호
                ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_WRITR_JDGMN_PEND, StcCommVari.NTCN_SETUP_WRITR_JDGMN); //알림유형 조회
                cn = ntcnTyOutDto.getCnTmpl().replace("{mberNm}", mberInfoService.getMberInfoByMberNo(gnrlMberNo).getNcnm()); //회원번호로 회원정보 조회 및 회원명 변경
                trgetNo = mberNo;
            } else {
                ntcnTagetMberNo = StcCommVari.JDGMN_ADMIN_MBER_NO; //심사관리자회원번호 (임시직 (SJH))
                ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_WRITR_JDGMN_ADMIN_REQ, StcCommVari.NTCN_SETUP_WRITR_JDGMN_ADMIN); //알림유형 조회
                cn = ntcnTyOutDto.getCnTmpl().replace("{mberNm}", mberInfoService.getMberInfoByMberNo(gnrlMberNo).getNcnm()); //회원번호로 회원정보 조회 및 회원명 변경
                trgetNo = mberNo;
            }
            writrInfoService.createMberNtcn(ntcnTagetMberNo, cn, trgetNo, mberNo, null, ntcnTyOutDto);
        }

        return ResponseEntity.ok(ApiResponse.success("작가 등록에 성공했습니다.", null));
    }

    /**
     * 작가정보, 경력정보, URL정보, 장르 정보, 작가 프로필 파일 내역, 대표 작품 파일 내역 조회 및 리턴
     * @param session
     * @return
     */
    @GetMapping("/get")
    public ResponseEntity<ApiResponse<WritrInfoBindingOutDto>> getWritrInfoByGnrlMberNo(HttpSession session) {
        /******************************
         * 세션 정보 취득
         ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto)session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }
        String mberNo = mberInfoOutDto.getMberNo();
        
        /******************************
         * 회원번호로 작가 정보가 있는지 확인
         ******************************/
        WritrInfoOutDto writrInfoOutDto = writrInfoService.getWritrInfoByGnrlMberNo(mberNo);

        if(writrInfoOutDto == null) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }

        String writrMberNo = writrInfoOutDto.getMberNo();
        String writrFileNo = writrInfoOutDto.getWritrFileNo();
        String reprsntPrdctFileNo = writrInfoOutDto.getReprsntPrdctFileNo();

        /******************************
         * 경력 정보 리스트 조회
         ******************************/
        List<WritrCareerOutDto> writrCareerOutDtoList = writrCareerService.getListWritrCareerByMberNo(writrMberNo);

        /******************************
         * 작가URL 정보 리스트 조회
         ******************************/
        List<WritrUrlOutDto> writrUrlOutDtoList = writrUrlService.getListWritrUrlByMberNo(writrMberNo);

        /******************************
         * 장르 정보 리스트 조회
         ******************************/
        List<String> genreCodeList = genreInfoService.getListGenreInfoByMberNo(writrMberNo)
            .stream()
            .map((item) -> item.getGenreCode())
            .toList();

        /******************************
         * 대표 작품 파일 내역 리스트 조회. 단, 대표 작품은 파일 한개만 반영하므로 단 건 조회함.
         ******************************/
        // FileDtlsOutDto reprsntPrdctFileDtlsOutDto = fileDtlsService.getListFileDtlsByFileNo(reprsntPrdctFileNo).get(0);
        FileDtlsOutDto reprsntPrdctFileDtlsOutDto = fileDtlsService.getList(reprsntPrdctFileNo).get(0);

        // StringBuffer sb = new StringBuffer();
        // sb.append("/api/file/");
        // sb.append(reprsntPrdctFileDtlsOutDto.getFileNo());
        // sb.append("/");
        // sb.append(reprsntPrdctFileDtlsOutDto.getSn());

        // reprsntPrdctFileDtlsOutDto.setFileUrl(sb.toString());

        /******************************
         * 작가 프로필 파일 내역 리스트 조회. 단, 작가 프로필 사진은 파일 한개만 반영하므로 단 건 조회함.
         ******************************/
        FileDtlsOutDto writrFileDtlsOutDto = fileDtlsService.getList(writrFileNo).get(0);

        // sb.setLength(0);
        // sb.append("/api/file/");
        // sb.append(writrFileDtlsOutDto.getFileNo());
        // sb.append("/");
        // sb.append(writrFileDtlsOutDto.getSn());

        // writrFileDtlsOutDto.setFileUrl(sb.toString());

        return ResponseEntity.ok(ApiResponse.success(WritrInfoBindingOutDto
            .builder()
                .writrInfoOutDto(writrInfoOutDto)
                .writrCareerOutDtoList(writrCareerOutDtoList)
                .writrUrlOutDtoList(writrUrlOutDtoList)
                .genreCodeList(genreCodeList)
                .writrFileDtlsOutDto(writrFileDtlsOutDto)
                .reprsntPrdctFileDtlsOutDto(reprsntPrdctFileDtlsOutDto)
            .build()));
    }

    /**
     * 프로필 완료 시 작가정보 및 작품 리스트 제공
     * @param session
     * @return
     */
    @GetMapping("/profile/get")
    public ResponseEntity<ApiResponse<WritrPrdctInfoBindingOutDto>> getProfile(HttpSession session) {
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
        WritrInfoOutDto writrInfoOutDto = writrInfoService.getWritrInfoByMberNo(mberNo, null);

        if(writrInfoOutDto == null) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }

        String writrFileNo = writrInfoOutDto.getWritrFileNo();

        /******************************
         * 작가 프로필 파일 내역 리스트 조회. 단, 작가 프로필 사진은 파일 한개만 반영하므로 단 건 조회함.
         ******************************/
        FileDtlsOutDto writrFileDtlsOutDto = fileDtlsService.getList(writrFileNo).get(0);
        // StringBuffer sb = new StringBuffer();
        // sb.setLength(0);
        // sb.append("/api/file/");
        // sb.append(writrFileDtlsOutDto.getFileNo());
        // sb.append("/");
        // sb.append(writrFileDtlsOutDto.getSn());

        // writrFileDtlsOutDto.setFileUrl(sb.toString());

        List<PrdctListOutDto> prdctListOutDtoList = prdctListService.getListPrdctListByMberNo(mberNo)
            .stream()
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(PrdctListOutDto::getRegistDt).reversed())
            .limit(prdctListMaxCnt)
            .toList();

        List<FileDtlsOutDto> prdctFileDtlsOutDtoList = new ArrayList<>();
        for(PrdctListOutDto prdctListOutDto: prdctListOutDtoList) {
            FileDtlsOutDto fileDtlsOutDto = fileDtlsService.getList(prdctListOutDto.getPrdctFileNo()).get(0);
            // sb = new StringBuffer();
            // sb.setLength(0);
            // sb.append("/api/file/");
            // sb.append(fileDtlsOutDto.getFileNo());
            // sb.append("/");
            // sb.append(fileDtlsOutDto.getSn());

            // fileDtlsOutDto.setFileUrl(sb.toString());
            
            prdctFileDtlsOutDtoList.add(fileDtlsOutDto);
        }

        /******************************
         * 작가URL 정보 리스트 중 최초 등록건 조회
         ******************************/
        WritrUrlOutDto writrUrlOutDto = writrUrlService.getListWritrUrlByMberNo(mberNo).stream().findFirst().orElse(null);

        return ResponseEntity.ok(ApiResponse.success(WritrPrdctInfoBindingOutDto
                .builder()
                    .writrInfoOutDto(writrInfoOutDto)
                    .writrFileDtlsOutDto(writrFileDtlsOutDto)
                    .prdctFileDtlsOutDtoList(prdctFileDtlsOutDtoList)
                    .writrUrlOutDto(writrUrlOutDto)
                .build()
        ));
    }

    /**
     * 작가 프로필 정보 조회
     * 1. 작가 정보
     * 2. 작풀 활동 정보
     * 3. 작가 URL 정보
     * 4. 작품 리스트 정보
     * 5. 작품 파일 정보
     * 6. 작가 좋아여 건수
     */
    @PostMapping("/profile/me")
    public ResponseEntity<ApiResponse<WritrProfileBindingOutDto>> getProfleMeInfo(@RequestBody WritrInfoInDto writrInfoInDto, HttpSession session) {
        if(writrInfoInDto == null) {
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
        String gnrlMberNo = artistService.getMberNo(mberInfoOutDto.getMberNo(), mberInfoOutDto.getMberSbscrbTyCode());

        String mberNo = writrInfoInDto.getMberNo();

        /******************************
         * 작가 정보 조회
         ******************************/
        WritrInfoOutDto writrInfoOutDto = writrInfoService.getWritrInfoByMberNo(mberNo, null);

        FileDtlsOutDto writrFileDtlsOutDto = null;
        if(writrInfoOutDto.getWritrFileNo() != null && !writrInfoOutDto.getWritrFileNo().isEmpty()) {
            /******************************
             * 파일 내역 리스트 조회
             ******************************/
            writrFileDtlsOutDto = fileDtlsService.getList(writrInfoOutDto.getWritrFileNo()).get(0);
            // StringBuffer sb = new StringBuffer();
            // sb.append("/api/file/");
            // sb.append(writrFileDtlsOutDto.getFileNo());
            // sb.append("/");
            // sb.append(writrFileDtlsOutDto.getSn());
    
            // writrFileDtlsOutDto.setFileUrl(sb.toString());
        }

        /******************************
         * 작품활동 리스트 조회
         ******************************/
        List<PrdctActOutDto> prdctActOutDtoList = new ArrayList<>(
            prdctActService.getListPrdctActByMberNo(mberNo).stream()
                .sorted(
                    Comparator.comparing(PrdctActOutDto::getActBgnde) //활동 시작일 오름차순 정렬
                            .thenComparing(PrdctActOutDto::getActEndde) //시작일이 같으면 종료일 오름차순 정렬
                            .reversed()
                )
                .collect(Collectors.toMap(
                    dto -> dto.getActBgnde().getYear(), //연도별 그룹화
                    dto -> dto, //DTO 전체 데이터 유지
                    (first, second) -> first, //동일 연도의 첫 번째 데이터 유지
                    LinkedHashMap::new //정렬된 데이터 순서 유지
                ))
                .values() //DTO 데이터만 추출
                .stream()
                .limit(prdctActMaxCnt)
                .collect(Collectors.toList())
        );

        /******************************
         * 작가URL 정보 리스트 조회
         ******************************/
        List<WritrUrlOutDto> writrUrlOutDtoList = writrUrlService.getListWritrUrlByMberNo(mberNo);

        /******************************
         * 회원번호로 작품목록 리스트 조회
         ******************************/
        List<PrdctListOutDto> prdctListOutDtoList = prdctListService.getListPrdctListByMberNo(mberNo)
            .stream()
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(PrdctListOutDto::getRegistDt).reversed())
            .limit(prdctListMaxCnt)
            .toList();

        List<FileDtlsOutDto> prdctFileDtlsOutDtoList = new ArrayList<>();
        for(PrdctListOutDto prdctListOutDto: prdctListOutDtoList) {
            /******************************
             * 파일 내역 리스트 조회
             ******************************/
            FileDtlsOutDto fileDtlsOutDto = fileDtlsService.getList(prdctListOutDto.getPrdctFileNo()).get(0);
            // StringBuffer sb = new StringBuffer();
            // sb.append("/api/file/");
            // sb.append(fileDtlsOutDto.getFileNo());
            // sb.append("/");
            // sb.append(fileDtlsOutDto.getSn());

            // fileDtlsOutDto.setFileUrl(sb.toString());
            
            prdctFileDtlsOutDtoList.add(fileDtlsOutDto);

            /******************************
             * 사용자반응처리내역 작가 좋아요 조회
             ******************************/
            UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = userRespnsProcessDtlsService.getUserRespnsProcessDtlsByTrgetMberNoAndEtc(prdctListOutDto.getMberNo(), StcCommVari.HEART_PROCESS_ARTW, StcCommVari.USER_RESPNS_LIKE, prdctListOutDto.getPrdctListNo(), prdctListOutDto.getPrdctNo(), gnrlMberNo);
            if(userRespnsProcessDtlsOutDto != null) {
                prdctListOutDto.setProcessDtlsNo(userRespnsProcessDtlsOutDto.getProcessDtlsNo());
            }
        }

        /******************************
         * 사용자반응처리내역 작가 좋아요 건수 조회
         ******************************/
        int artsLikeCnt = userRespnsProcessDtlsService.getArtsLikeCntByTrgetMberNoAndEtc(mberNo, StcCommVari.HEART_PROCESS_ARTW, StcCommVari.USER_RESPNS_LIKE, mberNo);

        return ResponseEntity.ok(ApiResponse.success("프로필 정보 조회에 성공했습니다.", WritrProfileBindingOutDto
                .builder()
                    .writrInfoOutDto(writrInfoOutDto)
                    .prdctActOutDtoList(prdctActOutDtoList)
                    .writrUrlOutDtoList(writrUrlOutDtoList)
                    .prdctListOutDtoList(prdctListOutDtoList)
                    .prdctFileDtlsOutDtoList(prdctFileDtlsOutDtoList)
                    .writrFileDtlsOutDto(writrFileDtlsOutDto)
                    .artsLikeCnt(artsLikeCnt)
                .build()));
    }

    /**
     * 작가 정보 변경
     * @param writrInfoBindingDto
     * @param reprsntPrdctFile
     * @param writrFile
     * @param session
     * @return
     */
    @PutMapping(value="/change", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<ApiResponse<Void>> writrInfoChange(
        @RequestPart("writrInfoBindingDto") WritrInfoBindingDto writrInfoBindingDto,
        @RequestPart(value = "reprsntPrdctFile", required = false) MultipartFile reprsntPrdctFile,
        @RequestPart(value = "writrFile", required = false) MultipartFile writrFile,
        HttpSession session) {

        if(writrInfoBindingDto == null || writrInfoBindingDto.getWritrCareerInDtoList() == null || writrInfoBindingDto.getWritrInfoInDto() == null ||  writrInfoBindingDto.getWritrUrlInDtoList() == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        WritrInfoInDto writrInfoInDto = writrInfoBindingDto.getWritrInfoInDto();
        List<WritrCareerInDto> writrCareerInDtoList = writrInfoBindingDto.getWritrCareerInDtoList();
        List<WritrUrlInDto> writrUrlInDtoList = writrInfoBindingDto.getWritrUrlInDtoList();
        String mberNo = writrInfoInDto.getMberNo();

        /******************************
         * 세션 정보 취득
         ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto)session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }
        String gnrlMberNo = mberInfoOutDto.getMberNo();

        /**
         * 변경하고자 하는 작가의 일반회원번호와 로그인한 회원번호가 일치하는지 확인
         */
        if(!ObjectUtils.nullSafeEquals(writrInfoInDto.getGnrlMberNo(), gnrlMberNo)) {
            throw new CustomException(ErrorCode.MEMBER_WRITR_NO_CONFLICT);
        }

        writrInfoInDto.setChangeMberNo(mberInfoOutDto.getMberNo());

        /******************************
         * 작가정보변경
         ******************************/
        writrInfoService.chgWritrBassInfoByMberNo(writrInfoInDto);

        /******************************
         * 작가 URL 삭제
         ******************************/
        writrUrlService.delWritrUrlByMberNo(mberNo);

        /******************************
         * 작가 URL 등록 및 URL 번호 조회
        ******************************/
        writrUrlInDtoList.stream().forEach((dto) -> {
            dto.setMberNo(mberNo);
            dto.setCreatMberNo(mberInfoOutDto.getMberNo());
            dto.setChangeMberNo(mberInfoOutDto.getMberNo());
        });

        writrUrlService.creatListWritrUrl(writrUrlInDtoList);

        /******************************
         * 작가경력 삭제
         ******************************/
        writrCareerService.delWritrCareerByMberNo(mberNo);

        /******************************
         * 작가경력 등록 및 경력번호 조회
        ******************************/
        writrCareerInDtoList.stream().forEach((dto) -> {
            dto.setMberNo(mberNo);
            dto.setCreatMberNo(mberInfoOutDto.getMberNo());
            dto.setChangeMberNo(mberInfoOutDto.getMberNo());
        });

        /******************************
         * 작가경력 등록 및 경력번호 조회
        ******************************/
        writrCareerService.createWritrCarrer(writrCareerInDtoList);

        /******************************
         * 장르 정보 회원번호로 삭제
        ******************************/
        genreInfoService.delListGenreInfo(mberNo);

        /******************************
         * 장르 정보 리스트 등록
        ******************************/
        if(writrInfoBindingDto.getGenres() != null && writrInfoBindingDto.getGenres().size() > 0) {
            List<String> genres = writrInfoBindingDto.getGenres();
            genreInfoService.createListGenreInfo(IntStream.range(0, genres.size())
                .mapToObj(i -> {
                    String genreCode = genres.get(i);

                    return GenreInfoInDto
                            .builder()
                                .sn(i + 1)
                                .mberNo(mberNo)
                                .genreCode(genreCode)
                                .creatMberNo(mberInfoOutDto.getMberNo())
                                .changeMberNo(mberInfoOutDto.getMberNo())
                            .build();
                }).toList());
        }

        String reprsntPrdctFileNo = "";
        if(reprsntPrdctFile != null) {
            /******************************
             * 대표 작품 파일 내역 리스트 조회. 단, 대표 작품은 파일 한개만 반영하므로 단 건 조회함.
             * 기존 파일 삭제 처리
             ******************************/
            FileDtlsOutDto reprsntPrdctFileDtlsOutDto = fileDtlsService.getListFileDtlsByFileNo(writrInfoInDto.getReprsntPrdctFileNo()).get(0);
            fileDtlsService.delFileDtls(reprsntPrdctFileDtlsOutDto);
    
            /******************************
             * 대표 작품 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
            ******************************/
            List<FileDtlsInDto> reprsntDtoList = new ArrayList<>();
            FileDtlsInDto reprsntDto = fileDtlsService.getFileDtls(reprsntPrdctFile, mberNo, FileUploadType.ARTWORK.name(), 1, null, null);
            reprsntDtoList.add(reprsntDto);
            reprsntPrdctFileNo = fileDtlsService.createListFileDtls(reprsntDtoList);
        }

        String writrFileNo = "";
        if(writrFile != null) {
            /******************************
            * 작가 프로필 파일 내역 리스트 조회. 단, 작가 프로필 사진은 파일 한개만 반영하므로 단 건 조회함.
            * 기존 파일 삭제 처리
            ******************************/
            FileDtlsOutDto writrFileDtlsOutDto = fileDtlsService.getListFileDtlsByFileNo(writrInfoInDto.getWritrFileNo()).get(0);
            fileDtlsService.delFileDtls(writrFileDtlsOutDto);

            //기존파일번호로 사용여부를 'N'으로 처리 필요(SJH)
    
            /******************************
             * 작가 프로필 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
             ******************************/
            List<FileDtlsInDto> writrDtoList = new ArrayList<>();
            FileDtlsInDto writrDto = fileDtlsService.getFileDtls(writrFile, mberNo, FileUploadType.ARTIST_PROFILE.name(), 1, null, null);
            writrDtoList.add(writrDto);
            writrFileNo = fileDtlsService.createListFileDtls(writrDtoList);
        }
        
        /******************************
         * 작가 파일 번호 및 대표 작품 파일 번호 변경
         ******************************/
        writrInfoService.chgWritrInfoByMberNo(WritrInfoInDto
            .builder()
                .mberNo(mberNo)
                .writrFileNo(writrFileNo)
                .reprsntPrdctFileNo(reprsntPrdctFileNo)
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build());

        return ResponseEntity.ok(ApiResponse.success("작가 정보 변경에 성공했습니다.", null));
    }

    /**
     * 대표 작품 변경
     * @param writrInfoInDto
     * @param reprsntPrdctFile
     * @param session
     * @return
     */
    @PostMapping("/profile/prdct/change")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> reprsntPrdctChange(
        @RequestPart("writrInfoInDto") WritrInfoInDto writrInfoInDto,
        @RequestPart(value = "reprsntPrdctFile", required = false) MultipartFile reprsntPrdctFile,
        HttpSession session
    ) {
        if(writrInfoInDto == null) {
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

        writrInfoInDto.setMberNo(mberNo);
        writrInfoInDto.setChangeMberNo(mberInfoOutDto.getMberNo());

        /******************************
         * 작가정보변경
         ******************************/
        writrInfoService.chgWritrBassInfoByMberNo(writrInfoInDto);

        String reprsntPrdctFileNo = "";
        if(reprsntPrdctFile != null && !reprsntPrdctFile.isEmpty()) {
            /******************************
             * 대표 작품 파일 내역 리스트 조회. 단, 대표 작품은 파일 한개만 반영하므로 단 건 조회함.
             * 기존 파일 삭제 처리
             ******************************/
            FileDtlsOutDto reprsntPrdctFileDtlsOutDto = fileDtlsService.getListFileDtlsByFileNo(writrInfoInDto.getReprsntPrdctFileNo()).get(0);
            fileDtlsService.delFileDtls(reprsntPrdctFileDtlsOutDto);

            /******************************
             * 파일번호로 사용여부 'N' 변경
             ******************************/
            fileDtlsService.chgFileDtlsByFileNo(mberInfoOutDto.getMberNo(), writrInfoInDto.getReprsntPrdctFileNo());
    
            /******************************
             * 대표 작품 파일 확장자 및 컨텐트 유형 검증, 업로드할 위치 설정 및 위치 생성, 파일 업로드 처리
            ******************************/
            List<FileDtlsInDto> reprsntDtoList = new ArrayList<>();
            FileDtlsInDto reprsntDto = fileDtlsService.getFileDtls(reprsntPrdctFile, mberNo, FileUploadType.ARTWORK.name(), 1, null, null);
            reprsntDtoList.add(reprsntDto);
            reprsntPrdctFileNo = fileDtlsService.createListFileDtls(reprsntDtoList);
        }

        /******************************
         * 작가 파일 번호 및 대표 작품 파일 번호 변경
         ******************************/
        writrInfoService.chgWritrInfoByMberNo(WritrInfoInDto
            .builder()
                .mberNo(mberNo)
                .reprsntPrdctFileNo(reprsntPrdctFileNo)
                .changeMberNo(mberInfoOutDto.getMberNo())
            .build());

        return ResponseEntity.ok(ApiResponse.success("대표 작품 변경에 성공했습니다.", null));
    }

    /**
     * 심사할 작가 정보 조회 및 심사상태별 건수 조회
     * @param nm
     * @param jdgmnSttusCode
     * @return
     */
    @GetMapping("/jdgmn")
    public ResponseEntity<ApiResponse<WritrJdgmnInfoBindingOutDto>> getListWritrJdgmnInfoByNm(
        @RequestParam Integer page,
        @RequestParam Integer size, 
        @RequestParam String nm,
        @RequestParam String jdgmnSttusCode) {

        Integer offset = (page - 1) * size;

        /******************************
         * 작가를 심사할 정보 조회 및 심사상태별 건수 조회
         ******************************/
        List<WritrJdgmnInfoBindingDto> writrJdgmnInfoBindingDtoList = writrInfoService.getListWritrJdgmnInfoByNm(size, offset, nm, StcCommVari.WRITR_STTUS_ACTV, jdgmnSttusCode);

        WritrJdgmnInfoBindingOutDto writrJdgmnInfoBindingOutDto = new WritrJdgmnInfoBindingOutDto();
        if(writrJdgmnInfoBindingDtoList.size() > 0) {
            /**
             * 각 심사 상태에 따라 건수가 있는 경우와 없는 경우가 있기 때문에
             * 건수가 있는 심사 상태인 경우에만 리스트가 화면에 전달되도록 함.
             */
            if(writrJdgmnInfoBindingDtoList.get(0).getMberNo() != null) {
                for(WritrJdgmnInfoBindingDto writrJdgmnInfoBindingDto: writrJdgmnInfoBindingDtoList) {
                    /**
                     * 작가 프로필 사진을 api를 통해 화면에 출력하기 위해 처리
                     */
                    StringBuffer sb = new StringBuffer();
                    sb.append("/api/file/");
                    sb.append(writrJdgmnInfoBindingDto.getWritrFileNo());
                    sb.append("/");
                    sb.append(writrJdgmnInfoBindingDto.getWritrSn());
                    writrJdgmnInfoBindingDto.setWritrFileUrl(sb.toString());

                    /**
                     * 대표 작품 사진을 api를 통해 화면에 출력하기 위해 처리
                     */
                    sb.setLength(0);
                    sb.append("/api/file/");
                    sb.append(writrJdgmnInfoBindingDto.getReprsntPrdctFileNo());
                    sb.append("/");
                    sb.append(writrJdgmnInfoBindingDto.getReprsntPrdctSn());
                    writrJdgmnInfoBindingDto.setReprsntPrdctFileUrl(sb.toString());

                }

                writrJdgmnInfoBindingOutDto.setWritrJdgmnInfoList(writrJdgmnInfoBindingDtoList);
            }
            writrJdgmnInfoBindingOutDto.setWritrJdgmnInfoCnt(WritrJdgmnInfoCntDto
                .builder()
                    .ALL(writrJdgmnInfoBindingDtoList.get(0).getAllCnt())
                    .PEND(writrJdgmnInfoBindingDtoList.get(0).getPend())
                    .REVW(writrJdgmnInfoBindingDtoList.get(0).getRevw())
                    .CMPL(writrJdgmnInfoBindingDtoList.get(0).getCmpl())
                    .REJT(writrJdgmnInfoBindingDtoList.get(0).getRejt())
                    .RCHG(writrJdgmnInfoBindingDtoList.get(0).getRchg())
                .build());
        }

        return ResponseEntity.ok(ApiResponse.success(writrJdgmnInfoBindingOutDto));
    }

    /**
     * 작가정보, 경력정보, URL정보, 작가 프로필 파일 내역, 대표 작품 파일 내역 조회 및 리턴
     * @param session
     * @return
     */
    @GetMapping("/jdgmn/detail")
    public ResponseEntity<ApiResponse<WritrInfoBindingOutDto>> getWritrInfoByGnrlMberNo(@RequestParam String mberNo) {
        /******************************
         * 작가 정보 조회
         ******************************/
        WritrInfoOutDto writrInfoOutDto = writrInfoService.getWritrInfoByMberNo(mberNo, StcCommVari.WRITR_STTUS_ACTV);

        String writrFileNo = writrInfoOutDto.getWritrFileNo();
        String reprsntPrdctFileNo = writrInfoOutDto.getReprsntPrdctFileNo();

        /******************************
         * 경력 정보 리스트 조회
         ******************************/
        List<WritrCareerOutDto> writrCareerOutDtoList = writrCareerService.getListWritrCareerByMberNo(mberNo);

        /******************************
         * 작가URL 정보 리스트 조회
         ******************************/
        List<WritrUrlOutDto> writrUrlOutDtoList = writrUrlService.getListWritrUrlByMberNo(mberNo);

        /******************************
         * 심사체크리스트 조회
         ******************************/
        List<JdgmnCeckDetailOutDto> jdgmnCeckDetailOutDtoList = jdgmnCeckDetailService.getListJdgmnCeckDetailByJdgmnNo(writrInfoOutDto.getJdgmnNo());

        /******************************
         * 대표 작품 파일 내역 리스트 조회. 단, 대표 작품은 파일 한개만 반영하므로 단 건 조회함.
         ******************************/
        FileDtlsOutDto reprsntPrdctFileDtlsOutDto = fileDtlsService.getList(reprsntPrdctFileNo).get(0);

        // StringBuffer sb = new StringBuffer();
        // sb.append("/api/file/");
        // sb.append(reprsntPrdctFileDtlsOutDto.getFileNo());
        // sb.append("/");
        // sb.append(reprsntPrdctFileDtlsOutDto.getSn());

        // reprsntPrdctFileDtlsOutDto.setFileUrl(sb.toString());

        /******************************
         * 작가 프로필 파일 내역 리스트 조회. 단, 작가 프로필 사진은 파일 한개만 반영하므로 단 건 조회함.
         ******************************/
        FileDtlsOutDto writrFileDtlsOutDto = fileDtlsService.getList(writrFileNo).get(0);

        // sb.setLength(0);
        // sb.append("/api/file/");
        // sb.append(writrFileDtlsOutDto.getFileNo());
        // sb.append("/");
        // sb.append(writrFileDtlsOutDto.getSn());

        // writrFileDtlsOutDto.setFileUrl(sb.toString());

        return ResponseEntity.ok(ApiResponse.success(WritrInfoBindingOutDto
            .builder()
                .writrInfoOutDto(writrInfoOutDto)
                .writrCareerOutDtoList(writrCareerOutDtoList)
                .writrUrlOutDtoList(writrUrlOutDtoList)
                .writrFileDtlsOutDto(writrFileDtlsOutDto)
                .reprsntPrdctFileDtlsOutDto(reprsntPrdctFileDtlsOutDto)
                .jdgmnCeckDetailOutDtoList(jdgmnCeckDetailOutDtoList)
            .build()));
    }

    /**
     * 작가 심사 변경 처리
     * @param changeJdgmnSttusCode
     * @param writrInfoInDto
     */
    @PostMapping("/jdgmn/change")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> writrJdgmnChange(@RequestBody WritrInfoBindingDto writrInfoBindingDto, HttpSession session) {
        if(writrInfoBindingDto == null ||
        writrInfoBindingDto.getChangeJdgmnSttusCode() == null ||
        writrInfoBindingDto.getWritrInfoInDto() == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }
        
        /******************************
         * 세션 정보 취득
         ******************************/
        MberInfoOutDto mberInfoOutDto = (MberInfoOutDto)session.getAttribute("loginMember");
        if(mberInfoOutDto == null) {
            throw new CustomException(ErrorCode.SESSION_ERROR);
        }

        String mberSbscrbTyCode = mberInfoOutDto.getMberSbscrbTyCode();
        /**
         * 심사 권한이 있는지 확인
         */
        if(ObjectUtils.nullSafeEquals(StcCommVari.MBER_SBSCRB_TY_ADMN, mberSbscrbTyCode)) {
            throw new CustomException(ErrorCode.JDGMN_ROLE_NOT_FOUND);
        }

        String loginMberNo = mberInfoOutDto.getMberNo();

        String changeJdgmnSttusCode = writrInfoBindingDto.getChangeJdgmnSttusCode();
        WritrInfoInDto writrInfoInDto = writrInfoBindingDto.getWritrInfoInDto();
        writrInfoInDto.setChangeMberNo(loginMberNo);

        String jdgmnNo = writrInfoInDto.getJdgmnNo();

        if(ObjectUtils.nullSafeEquals(changeJdgmnSttusCode, StcCommVari.JDGMN_STTUS_CHNG)) {
            /******************************
             * 작가 심사 정보 변경
             * 임시 저장 일때에는 심사상태코드를 "PEND" 로 조회 및 반영하고, 작가심사변경이력은 반영하지 않음.
             ******************************/
            writrInfoInDto.setJdgmnSttusCode(StcCommVari.JDGMN_STTUS_PEND);
            writrInfoService.chgWritrJdgmnInfoByMberNo(StcCommVari.JDGMN_STTUS_PEND, writrInfoInDto);

            List<JdgmnCeckDetailInDto> jdgmnCeckDetailInDtoList = writrInfoBindingDto.getJdgmnCeckDetailInDtoList();
            for(JdgmnCeckDetailInDto jdgmnCeckDetailInDto: jdgmnCeckDetailInDtoList) {
                jdgmnCeckDetailInDto.setCreatMberNo(loginMberNo);
                jdgmnCeckDetailInDto.setChangeMberNo(loginMberNo);
            }

            writrInfoInDto.setWritrFileNo(null);
            writrInfoInDto.setReprsntPrdctFileNo(null);

            if(jdgmnNo != null && !ObjectUtils.nullSafeEquals("", jdgmnNo)) {
                /******************************
                * 심사체크상세 삭제
                ******************************/
                jdgmnCeckDetailService.delListJdgmnCeckDetailByJdgmnNo(jdgmnNo);
            }

            /******************************
            * 심사체크상세 등록 및 심사번호 조회
            ******************************/
            if(jdgmnCeckDetailInDtoList.size() > 0) {
                writrInfoInDto.setJdgmnNo(jdgmnCeckDetailService.createListJdgmnCeckDetail(jdgmnCeckDetailInDtoList));
            }

            /******************************
            * 심사번호 변경
            ******************************/
            writrInfoService.chgWritrInfoByMberNo(writrInfoInDto);

            return ResponseEntity.ok(ApiResponse.success("작가 심사 저장했습니다.", null));
        } else {
            /******************************
             * 작가 심사 정보 변경
             ******************************/
            writrInfoService.chgWritrJdgmnInfoByMberNo(changeJdgmnSttusCode, writrInfoInDto);

            /******************************
             * 작가심사변경이력 변경
             ******************************/
            writrJdgmnChangeHistService.chgWritrJdgmnChangeHist(WritrJdgmnChangeHistInDto
                .builder()
                    .mberNo(writrInfoInDto.getMberNo())
                    .jdgmnSttusCode(writrInfoInDto.getJdgmnSttusCode())
                    .changeMberNo(loginMberNo) //작사 심사한 회원번호
                .build()
            );
    
            /******************************
             * 작가심사변경이력 등록
             ******************************/
            writrJdgmnChangeHistService.createWritrJdgmnChangeHist(WritrJdgmnChangeHistInDto
                .builder()
                    .mberNo(writrInfoInDto.getMberNo()) //작가회원번호
                    .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                    .jdgmnSttusCode(changeJdgmnSttusCode)
                    .creatMberNo(loginMberNo)
                    .changeMberNo(loginMberNo)
                .build()
            );
        }

        /******************************
         * 알림유형 조회
         ******************************/
        NtcnTyOutDto ntcnTyOutDto;
        String ntcnTagetMberNo = "";
        String mberNo = writrInfoInDto.getGnrlMberNo(); //일반회원번호
        String cn = "";
        String trgetNo = writrInfoInDto.getMberNo();

        if(ObjectUtils.nullSafeEquals(changeJdgmnSttusCode, StcCommVari.JDGMN_STTUS_REVW)) /* 리뷰 */ {
            ntcnTagetMberNo = writrInfoInDto.getGnrlMberNo(); //일반회원번호
            ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_WRITR_JDGMN_REVW, StcCommVari.NTCN_SETUP_WRITR_JDGMN); //알림유형 조회
            cn = ntcnTyOutDto.getCnTmpl().replace("{mberNm}", mberInfoService.getMberInfoByMberNo(mberNo).getNcnm()); //회원번호로 회원정보 조회 및 회원명 변경
        } else if(ObjectUtils.nullSafeEquals(changeJdgmnSttusCode, StcCommVari.JDGMN_STTUS_CMPL)) /* 승인 완료 */ {
            ntcnTagetMberNo = writrInfoInDto.getGnrlMberNo(); //일반회원번호
            ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_WRITR_JDGMN_CMPL, StcCommVari.NTCN_SETUP_WRITR_JDGMN); //알림유형 조회
            cn = ntcnTyOutDto.getCnTmpl().replace("{mberNm}", mberInfoService.getMberInfoByMberNo(mberNo).getNcnm()); //회원번호로 회원정보 조회 및 회원명 변경

            List<JdgmnCeckDetailInDto> jdgmnCeckDetailInDtoList = writrInfoBindingDto.getJdgmnCeckDetailInDtoList();
            for(JdgmnCeckDetailInDto jdgmnCeckDetailInDto: jdgmnCeckDetailInDtoList) {
                jdgmnCeckDetailInDto.setCreatMberNo(loginMberNo);
                jdgmnCeckDetailInDto.setChangeMberNo(loginMberNo);
            }

            writrInfoInDto.setWritrFileNo(null);
            writrInfoInDto.setReprsntPrdctFileNo(null);

            if(jdgmnNo != null && !ObjectUtils.nullSafeEquals("", jdgmnNo)) {
                /******************************
                * 심사체크상세 삭제
                ******************************/
                jdgmnCeckDetailService.delListJdgmnCeckDetailByJdgmnNo(jdgmnNo);
            }

            /******************************
            * 심사체크상세 등록 및 심사번호 조회
            ******************************/
            if(jdgmnCeckDetailInDtoList.size() > 0) {
                writrInfoInDto.setJdgmnNo(jdgmnCeckDetailService.createListJdgmnCeckDetail(jdgmnCeckDetailInDtoList));
            }

            /******************************
            * 심사번호 변경
            ******************************/
            writrInfoService.chgWritrInfoByMberNo(writrInfoInDto);

            /******************************
            * 회원가입유형 변경 (작가 회원으로 승인이 난 경우 변경 처리함. )
            ******************************/
            mberInfoService.changeMberInfoSbscrbTyByMberNo(mberNo, loginMberNo, StcCommVari.MBER_SBSCRB_TY_ARTS);

            /******************************
             * 회원번호 조건으로 회원역할 조회
            ******************************/
            MberRoleOutDto mberRoleOutDto = mberRoleService.getMberRoleByMberNo(mberNo);

            /******************************
             * 회원역할 종료일자 만료 처리
            ******************************/
            mberRoleService.chgMberRoleByMberNoAndRoleId(MberRoleInDto
                .builder()
                    .changeMberNo(loginMberNo)
                    .mberNo(mberNo)
                    .roleId(mberRoleOutDto.getRoleId())
                .build());

            /******************************
             * 역할정보 조회
             ******************************/
            RoleInfoOutDto roleInfoOutDto = roleInfoService.getRoleInfo(RoleInfoInDto
                .builder()
                    .bassRoleCode(StcCommVari.MBER_SBSCRB_TY_ARTS)
                .build())
                ;

            if(roleInfoOutDto == null) {
                throw new CustomException(ErrorCode.ROLE_INFO_NOT_FOUND);
            }

            /******************************
            * 회원역할 등록 (작가 회원으로 승인이 난 경우 등록 처리함.)
            ******************************/
            mberRoleService.createMberRole(MberRoleInDto
                .builder()
                    .mberNo(trgetNo)
                    .roleId(roleInfoOutDto.getRoleId())
                    .alwncMberNo(loginMberNo)
                    .endDt(LocalDateTime.of(9999, 12, 31, 23, 59, 59))
                    .creatMberNo(loginMberNo)
                    .changeMberNo(loginMberNo)
                .build()
            );

            /******************************
             * 회원알림설정 등록
             ******************************/
            mberNtcnSetupService.createMberNtcnSetup(MberNtcnSetupInDto
                .builder()
                    .mberNo(trgetNo)
                    .allRecptnAt("Y")
                    .aplctnRecptnAt("Y")
                    .emailRecptnAt("Y")
                    .smsRecptnAt("N")
                    .ntcnTimeLmttAt("Y")
                    .ntcnBeginTime("090000")
                    .ntcnEndTime("220000")
                    .creatMberNo(loginMberNo)
                    .changeMberNo(loginMberNo)
                .build()
            );

            /******************************
             * 회원알림항목설정 등록
             ******************************/
            mberNtcnIemSetupService.createListMberNtcnIemSetup(MberNtcnIemSetupInDto
                .builder()
                    .mberNo(trgetNo)
                    .aplctnRecptnAt("Y")
                    .emailRecptnAt("Y")
                    .smsRecptnAt("N")
                    .creatMberNo(loginMberNo)
                    .changeMberNo(loginMberNo)
                .build()
                ,roleInfoOutDto.getRoleId()
            );
        } else if(ObjectUtils.nullSafeEquals(changeJdgmnSttusCode, StcCommVari.JDGMN_STTUS_REJT)) /* 승인 거절 */ {
            ntcnTagetMberNo = writrInfoInDto.getGnrlMberNo(); //일반회원번호
            ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_WRITR_JDGMN_REJT, StcCommVari.NTCN_SETUP_WRITR_JDGMN); //알림유형 조회
            cn = ntcnTyOutDto.getCnTmpl();

            List<JdgmnCeckDetailInDto> jdgmnCeckDetailInDtoList = writrInfoBindingDto.getJdgmnCeckDetailInDtoList();
            for(JdgmnCeckDetailInDto jdgmnCeckDetailInDto: jdgmnCeckDetailInDtoList) {
                jdgmnCeckDetailInDto.setCreatMberNo(loginMberNo);
                jdgmnCeckDetailInDto.setChangeMberNo(loginMberNo);
            }

            writrInfoInDto.setWritrFileNo(null);
            writrInfoInDto.setReprsntPrdctFileNo(null);

            if(jdgmnNo != null && !ObjectUtils.nullSafeEquals("", jdgmnNo)) {
                /******************************
                * 심사체크상세 삭제
                ******************************/
                jdgmnCeckDetailService.delListJdgmnCeckDetailByJdgmnNo(jdgmnNo);
            }

            /******************************
            * 심사체크상세 등록 및 심사번호 조회
            ******************************/
            if(jdgmnCeckDetailInDtoList.size() > 0) {
                writrInfoInDto.setJdgmnNo(jdgmnCeckDetailService.createListJdgmnCeckDetail(jdgmnCeckDetailInDtoList));
            }

            /******************************
            * 심사번호 변경
            ******************************/
            writrInfoService.chgWritrInfoByMberNo(writrInfoInDto);

            /******************************
             * 작가상태변경이력 등록
             ******************************/
            writrSttusChangeHistService.changeWritrSttusChangeHistByMberNo(trgetNo, loginMberNo);

            /******************************
             * 작가상태변경이력 등록
             ******************************/
            writrSttusChangeHistService.createWritrSttusChangeHist(WritrSttusChangeHistInDto
                .builder()
                    .mberNo(trgetNo)
                    .writrSttusCode(StcCommVari.WRITR_STTUS_REJT)
                    .writrChangeResnCode(null)
                    .resnDetail(null)
                    .creatMberNo(loginMberNo)
                    .changeMberNo(loginMberNo)
                .build());

        } else if(ObjectUtils.nullSafeEquals(changeJdgmnSttusCode, StcCommVari.JDGMN_STTUS_RCHG)) /* 수정 요청 */ {
            ntcnTagetMberNo = writrInfoInDto.getGnrlMberNo(); //일반회원번호
            ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_WRITR_JDGMN_RCHG, StcCommVari.NTCN_SETUP_WRITR_JDGMN); //알림유형 조회
            cn = ntcnTyOutDto.getCnTmpl();

            List<JdgmnCeckDetailInDto> jdgmnCeckDetailInDtoList = writrInfoBindingDto.getJdgmnCeckDetailInDtoList();
            for(JdgmnCeckDetailInDto jdgmnCeckDetailInDto: jdgmnCeckDetailInDtoList) {
                jdgmnCeckDetailInDto.setCreatMberNo(loginMberNo);
                jdgmnCeckDetailInDto.setChangeMberNo(loginMberNo);
            }

            writrInfoInDto.setWritrFileNo(null);
            writrInfoInDto.setReprsntPrdctFileNo(null);

            if(jdgmnNo != null && !ObjectUtils.nullSafeEquals("", jdgmnNo)) {
                /******************************
                * 심사체크상세 삭제
                ******************************/
                jdgmnCeckDetailService.delListJdgmnCeckDetailByJdgmnNo(jdgmnNo);
            }

            /******************************
            * 심사체크상세 등록 및 심사번호 조회
            ******************************/
            if(jdgmnCeckDetailInDtoList.size() > 0) {
                writrInfoInDto.setJdgmnNo(jdgmnCeckDetailService.createListJdgmnCeckDetail(jdgmnCeckDetailInDtoList));
            }

            /******************************
            * 심사번호 변경
            ******************************/
            writrInfoService.chgWritrInfoByMberNo(writrInfoInDto);

        } else if (ObjectUtils.nullSafeEquals(changeJdgmnSttusCode, StcCommVari.JDGMN_STTUS_RE_PEND)) /* 재접수 */ {
            String[] list = {"APPLICANT", "ADMIN"};
            for(String str: list) {
                if(ObjectUtils.nullSafeEquals(str, "APPLICANT")) {
                    ntcnTagetMberNo = writrInfoInDto.getGnrlMberNo(); //일반회원번호
                    ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_WRITR_JDGMN_RE_PEND, StcCommVari.NTCN_SETUP_WRITR_JDGMN); //알림유형 조회
                    cn = ntcnTyOutDto.getCnTmpl();
                } else {
                    ntcnTagetMberNo = loginMberNo; //심사관리자회원번호
                    ntcnTyOutDto = ntcnTyService.getNtcnTyByNtcnTyCode(StcCommVari.NTCN_TY_WRITR_JDGMN_ADMIN_RE_REQ, StcCommVari.NTCN_SETUP_WRITR_JDGMN_ADMIN); //알림유형 조회
                    cn = ntcnTyOutDto.getCnTmpl().replace("{mberNm}", mberInfoService.getMberInfoByMberNo(mberNo).getNcnm()); //회원번호로 회원정보 조회 및 회원명 변경
                }
                writrInfoService.createMberNtcn(ntcnTagetMberNo, cn, trgetNo, loginMberNo, null, ntcnTyOutDto);
            }

            return ResponseEntity.ok(ApiResponse.success("작가 심사 변경 완료했습니다.", null));
        } else {
            throw new CustomException(ErrorCode.WRITR_JDGMN_STTUS_NO);
        }

        /******************************
         * 회원알림 등록
         ******************************/
        writrInfoService.createMberNtcn(ntcnTagetMberNo, cn, trgetNo, loginMberNo, null, ntcnTyOutDto);

        return ResponseEntity.ok(ApiResponse.success("작가 심사 변경 완료했습니다.", null));
    }

    /**
     * 작품 전체 리스트 조회
     * 1. 작품 목록 리스트 조회 및 작품 좋아요 여부
     * 2. 작품 리스트 건수 조회
     * 3. 사용자반응처리내역 작가 좋아요 건수 조회
     * 4. 사용자반응처리내역 작가 팔로우 건수 조회
     * 5. 사용자반응처리내역 팔로우 여부 확인
     * @param mberNo
     * @param page
     * @param size
     * @param session
     * @return
     */
    @GetMapping("/prdct/all")
    public ResponseEntity<ApiResponse<WritrPrdctEtcBindingOutDto>> getArtistPrdctList(
        @RequestParam String mberNo,
        @RequestParam Integer page,
        @RequestParam Integer size,
        @RequestParam String sortType,
        HttpSession session
    ) {
        if(mberNo == null) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        Integer offset = (page - 1) * size;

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

        /******************************
         * 작품 목록 리스트 조회 및 작품 좋아요 여부
         ******************************/
        List<PrdctListOutDto> prdctListOutDtoList = prdctListService.getListPrdctListSizeByMberNo(mberNo, size, offset, sortType);
        for(PrdctListOutDto prdctListOutDto: prdctListOutDtoList) {
            UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = userRespnsProcessDtlsService.getUserRespnsProcessDtlsByTrgetMberNoAndEtc(prdctListOutDto.getMberNo(), StcCommVari.HEART_PROCESS_ARTW, StcCommVari.USER_RESPNS_LIKE, prdctListOutDto.getPrdctListNo(), prdctListOutDto.getPrdctNo(), loginMberNo);
            String processDtlsNo = null;
            if(userRespnsProcessDtlsOutDto != null) {
                processDtlsNo = userRespnsProcessDtlsOutDto.getProcessDtlsNo();
            }

            prdctListOutDto.setLikeAt(userRespnsProcessDtlsOutDto == null ? "N" : "Y");
            prdctListOutDto.setFileUrl(fileDtlsService.getList(prdctListOutDto.getPrdctFileNo()).get(0).getFileUrl());
            prdctListOutDto.setProcessDtlsNo(processDtlsNo);
        }

        /******************************
         * 작품 리스트 건수 조회
         ******************************/
        int prdctCo = prdctListService.getCntPrdctListByMberNo(mberNo);

        /******************************
         * 사용자반응처리내역 작가 좋아요 건수 조회
         ******************************/
        int likeCo = userRespnsProcessDtlsService.getArtsLikeCntByTrgetMberNoAndEtc(mberNo, StcCommVari.HEART_PROCESS_ARTW, StcCommVari.USER_RESPNS_LIKE, mberNo);

        /******************************
         * 사용자반응처리내역 작가 팔로우 건수 조회
         ******************************/
        int flwwCo = userRespnsProcessDtlsService.getArtsLikeCntByTrgetMberNoAndEtc(mberNo, StcCommVari.HEART_PROCESS_ARTS, StcCommVari.USER_RESPNS_FLLW, mberNo);

        /******************************
         * 사용자반응처리내역 팔로우 여부 확인
         ******************************/
        UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = userRespnsProcessDtlsService.getCntUserRespnsProcessDtlsByMberNoAndEtc(UserRespnsProcessDtlsInDto
            .builder()
                .mberNo(loginMberNo)
                .trgetMberNo(mberNo)
                .heartProcessCode(StcCommVari.HEART_PROCESS_ARTS)
                .userRespnsCode(StcCommVari.USER_RESPNS_FLLW)
            .build()
        );

        String flwwAt = userRespnsProcessDtlsOutDto == null ? "N" : "Y";

        return ResponseEntity.ok(ApiResponse.success("작품 전체 리스트 조회 완료했습니다.", WritrPrdctEtcBindingOutDto
                .builder()
                    .prdctCo(prdctCo)
                    .likeCo(likeCo)
                    .flwwCo(flwwCo)
                    .flwwAt(flwwAt)
                    .prdctListOutDtoList(prdctListOutDtoList)
                    .userRespnsProcessDtlsOutDto(userRespnsProcessDtlsOutDto)
                .build()));
    }
}
