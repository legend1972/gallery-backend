package com.gallery.api.prdct.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.prdct.dto.in.PrdctActInDto;
import com.gallery.api.prdct.dto.out.PrdctActOutDto;
import com.gallery.api.prdct.entity.PrdctActEntity;
import com.gallery.api.prdct.mapper.PrdctActMapper;

import lombok.RequiredArgsConstructor;

/**
 * 작품활동서비스
 * PrdctActService
 */
@Service
@RequiredArgsConstructor
public class PrdctActService {
    /**
     * 작품활동Mapper
     */
    public final PrdctActMapper prdctActMapper;

    /**
     * 작품활동등록 및 작품활동번호 조회
     * @param prdctActInDto
     * @return
     */
    public String createPrdctAct(PrdctActInDto prdctActInDto) {
        PrdctActEntity prdctActEntity = PrdctActEntity
            .builder()
                .prdctSn(prdctActInDto.getPrdctSn())
                .mberNo(prdctActInDto.getMberNo())
                .actTyCode(prdctActInDto.getActTyCode())
                .actNm(prdctActInDto.getActNm())
                .actBgnde(prdctActInDto.getActBgnde())
                .actEndde(prdctActInDto.getActEndde())
                .actPlace(prdctActInDto.getActPlace())
                .reprsntPrdctFileNo(prdctActInDto.getReprsntPrdctFileNo())
                .actIntrcn(prdctActInDto.getActIntrcn())
                .othbcAt(prdctActInDto.getOthbcAt())
                .actTyFileNo(prdctActInDto.getActTyFileNo())
                .useAt(prdctActInDto.getUseAt())
                .creatMberNo(prdctActInDto.getCreatMberNo())
                .changeMberNo(prdctActInDto.getChangeMberNo())
            .build();

        prdctActMapper.insertPrdctAct(prdctActEntity);

        return prdctActEntity.getPrdctActNo();
    }

    /**
     * 다음작품순번 및 작품활동번호 조회
     * @param mberNo
     * @param useAt
     * @return
     */
    public PrdctActOutDto getNextPrdctSnByMberNo(String mberNo) {
        PrdctActEntity prdctActEntity = prdctActMapper.selectNextPrdctSnByMberNo(mberNo);
        if(prdctActEntity == null) {
            return null;
        }

        return PrdctActOutDto
                .builder()
                    .prdctActNo(prdctActEntity.getPrdctActNo())
                    .prdctSn(prdctActEntity.getPrdctSn())
                .build();
    }

    /**
     * 작품활동등록
     * @param prdctActInDto
     */
    public void createNextPrdctAct(PrdctActInDto prdctActInDto) {
        prdctActMapper.insertNextPrdctAct(PrdctActEntity
            .builder()
                .prdctActNo(prdctActInDto.getPrdctActNo())
                .prdctSn(prdctActInDto.getPrdctSn())
                .mberNo(prdctActInDto.getMberNo())
                .actTyCode(prdctActInDto.getActTyCode())
                .actNm(prdctActInDto.getActNm())
                .actBgnde(prdctActInDto.getActBgnde())
                .actEndde(prdctActInDto.getActEndde())
                .actPlace(prdctActInDto.getActPlace())
                .reprsntPrdctFileNo(prdctActInDto.getReprsntPrdctFileNo())
                .actIntrcn(prdctActInDto.getActIntrcn())
                .othbcAt(prdctActInDto.getOthbcAt())
                .actTyFileNo(prdctActInDto.getActTyFileNo())
                .useAt(prdctActInDto.getUseAt())
                .creatMberNo(prdctActInDto.getCreatMberNo())
                .changeMberNo(prdctActInDto.getChangeMberNo())
            .build());
    }

    /**
     * 작품활동 변경
     * @param prdctActInDto
     */
    public void changePrdctActByKey(PrdctActInDto prdctActInDto) {
        prdctActMapper.updatePrdctActByKey(PrdctActEntity
            .builder()
                .prdctActNo(prdctActInDto.getPrdctActNo())
                .prdctSn(prdctActInDto.getPrdctSn())
                .mberNo(prdctActInDto.getMberNo())
                .actTyCode(prdctActInDto.getActTyCode())
                .actNm(prdctActInDto.getActNm())
                .actBgnde(prdctActInDto.getActBgnde())
                .actEndde(prdctActInDto.getActEndde())
                .actPlace(prdctActInDto.getActPlace())
                .reprsntPrdctFileNo(prdctActInDto.getReprsntPrdctFileNo())
                .actIntrcn(prdctActInDto.getActIntrcn())
                .othbcAt(prdctActInDto.getOthbcAt())
                .actTyFileNo(prdctActInDto.getActTyFileNo())
                .useAt(prdctActInDto.getUseAt())
                .changeMberNo(prdctActInDto.getChangeMberNo())
            .build());
    }

    /**
     * 작품활동 조회
     * @param prdctActInDto
     * @return
     */
    public PrdctActOutDto getPrdctActByPrdctActNoAndSnAndMberNo(PrdctActInDto prdctActInDto) {
        PrdctActEntity prdctActEntity = prdctActMapper.selectPrdctActByPrdctActNoAndSnAndMberNo(PrdctActEntity
            .builder()
                .prdctActNo(prdctActInDto.getPrdctActNo())
                .prdctSn(prdctActInDto.getPrdctSn())
                .mberNo(prdctActInDto.getMberNo())
            .build());
        
        if(prdctActEntity == null) {
            return null;
        }

        return PrdctActOutDto
                .builder()
                    .prdctActNo(prdctActEntity.getPrdctActNo())
                    .prdctSn(prdctActEntity.getPrdctSn())
                    .mberNo(prdctActEntity.getMberNo())
                    .actTyCode(prdctActEntity.getActTyCode())
                    .actNm(prdctActEntity.getActNm())
                    .actBgnde(prdctActEntity.getActBgnde())
                    .actEndde(prdctActEntity.getActEndde())
                    .actPlace(prdctActEntity.getActPlace())
                    .reprsntPrdctFileNo(prdctActEntity.getReprsntPrdctFileNo())
                    .actIntrcn(prdctActEntity.getActIntrcn())
                    .othbcAt(prdctActEntity.getOthbcAt())
                    .actTyFileNo(prdctActEntity.getActTyFileNo())
                    .useAt(prdctActEntity.getUseAt())
                    .creatMberNo(prdctActEntity.getCreatMberNo())
                    .changeMberNo(prdctActEntity.getChangeMberNo())
                .build();
    }

    /**
     * 작품활동 리스트 조회
     */
    public List<PrdctActOutDto> getListPrdctActByMberNo(String mberNo) {
        List<PrdctActOutDto> prdctActOutDtoList = new ArrayList<>();

        List<PrdctActEntity> prdctActEntityList = prdctActMapper.selectListPrdctActByMberNo(mberNo);
        for(PrdctActEntity prdctActEntity : prdctActEntityList) {
            prdctActOutDtoList.add(PrdctActOutDto
                .builder()
                    .prdctActNo(prdctActEntity.getPrdctActNo())
                    .prdctSn(prdctActEntity.getPrdctSn())
                    .mberNo(prdctActEntity.getMberNo())
                    .actTyCode(prdctActEntity.getActTyCode())
                    .actNm(prdctActEntity.getActNm())
                    .actBgnde(prdctActEntity.getActBgnde())
                    .actEndde(prdctActEntity.getActEndde())
                    .actPlace(prdctActEntity.getActPlace())
                    .reprsntPrdctFileNo(prdctActEntity.getReprsntPrdctFileNo())
                    .actIntrcn(prdctActEntity.getActIntrcn())
                    .othbcAt(prdctActEntity.getOthbcAt())
                    .actTyFileNo(prdctActEntity.getActTyFileNo())
                    .useAt(prdctActEntity.getUseAt())
                    .creatMberNo(prdctActEntity.getCreatMberNo())
                    .changeMberNo(prdctActEntity.getChangeMberNo())
                .build());
        }

        return prdctActOutDtoList;
    }

    /**
     * 그룹코드, 상위코드, 회원번호로 작품 활동 내역 리스트 조회
     * @param groupCode
     * @param rm
     * @param mberNo
     * @return
     */
    public List<PrdctActOutDto> getListPrdctActByCodeAndMberNo(String groupCode, String rm, String mberNo) {
        return prdctActMapper.selectListPrdctActByCodeAndMberNo(groupCode, rm, mberNo)
            .stream()
            .map(prdctAct -> {
                PrdctActOutDto outDto = new PrdctActOutDto();
                BeanUtils.copyProperties(prdctAct, outDto);

                return outDto;
            }).toList();
    }
}
