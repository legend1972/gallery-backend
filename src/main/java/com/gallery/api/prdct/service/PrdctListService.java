package com.gallery.api.prdct.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.prdct.dto.in.PrdctListInDto;
import com.gallery.api.prdct.dto.out.PrdctListOutDto;
import com.gallery.api.prdct.entity.PrdctListEntity;
import com.gallery.api.prdct.mapper.PrdctListMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PrdctListService {
    private final PrdctListMapper prdctListMapper;

    /**
     * 작품목록조회
     */
    public PrdctListOutDto getPrdctByKey(PrdctListInDto prdctListInDto) {
        PrdctListEntity prdctListEntity = prdctListMapper.selectPrdctListByKey(PrdctListEntity
            .builder()
                .prdctListNo(prdctListInDto.getPrdctListNo())
                .prdctNo(prdctListInDto.getPrdctNo())
                .mberNo(prdctListInDto.getMberNo())
            .build());
        
        if(prdctListEntity == null) {
            return  null;
        }

        return PrdctListOutDto
                .builder()
                    .prdctListNo(prdctListEntity.getPrdctListNo())
                    .prdctNo(prdctListEntity.getPrdctNo())
                    .mberNo(prdctListEntity.getMberNo())
                    .registDt(prdctListEntity.getRegistDt())
                    .prdctFileNo(prdctListEntity.getPrdctFileNo())
                    .sj(prdctListEntity.getSj())
                    .mnfctYear(prdctListEntity.getMnfctYear())
                    .ctgryCode(prdctListEntity.getCtgryCode())
                    .mgBegin(prdctListEntity.getMgBegin())
                    .mgEnd(prdctListEntity.getMgEnd())
                    .unitCode(prdctListEntity.getUnitCode())
                    .mnfctTechnic(prdctListEntity.getMnfctTechnic())
                    .matrl(prdctListEntity.getMatrl())
                    .mgDc(prdctListEntity.getMgDc())
                    .prdctDc(prdctListEntity.getPrdctDc())
                    .tagNo(prdctListEntity.getTagNo())
                    .othbcAt(prdctListEntity.getOthbcAt())
                    .reprsntAt(prdctListEntity.getReprsntAt())
                    .useAt(prdctListEntity.getUseAt())
                    .creatMberNo(prdctListEntity.getCreatMberNo())
                    .creatDt(prdctListEntity.getCreatDt())
                    .changeMberNo(prdctListEntity.getChangeMberNo())
                    .changeDt(prdctListEntity.getChangeDt())
                    .newAt(prdctListEntity.getNewAt())
                .build();
    }

    /**
     * 회원번호로 작품목록 리스트 조회
     * @param mberNo
     * @return
     */
    public List<PrdctListOutDto> getListPrdctListByMberNo(String mberNo) {
        return prdctListMapper.selectListPrdctListByMberNo(mberNo)
                .stream()
                .map((prdctList) -> {
                    PrdctListOutDto outDto = new PrdctListOutDto();
                    BeanUtils.copyProperties(prdctList, outDto);
                    return outDto;
                }).toList();
    }

    /**
     * 작품목록 등록 및 작품목록번호, 작품번호 조회
     * @param prdctListInDto
     * @return
     */
    public Map<String, String> createPrdctList(PrdctListInDto prdctListInDto) {
        PrdctListEntity prdctListEntity = PrdctListEntity
            .builder()
                .mberNo(prdctListInDto.getMberNo())
                .registDt(prdctListInDto.getRegistDt())
                .prdctFileNo(prdctListInDto.getPrdctFileNo())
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
                .tagNo(prdctListInDto.getTagNo())
                .othbcAt(prdctListInDto.getOthbcAt())
                .reprsntAt(prdctListInDto.getReprsntAt())
                .useAt(prdctListInDto.getUseAt())
                .creatMberNo(prdctListInDto.getCreatMberNo())
                .changeMberNo(prdctListInDto.getChangeMberNo())
            .build();

        prdctListMapper.insertPrdctList(prdctListEntity);

        Map<String, String> map = new HashMap<>();
        map.put("prdctListNo", prdctListEntity.getPrdctListNo());
        map.put("prdctNo", prdctListEntity.getPrdctNo());

        return map;
    }

    /**
     * 작품목록 변경
     * @param prdctListInDto
     * @return
     */
    public int chgPrdctListByKey(PrdctListInDto prdctListInDto) {

        return prdctListMapper.updatePrdctListByKey(PrdctListEntity
                .builder()
                    .prdctListNo(prdctListInDto.getPrdctListNo())
                    .prdctNo(prdctListInDto.getPrdctNo())
                    .mberNo(prdctListInDto.getMberNo())
                    .registDt(prdctListInDto.getRegistDt())
                    .prdctFileNo(prdctListInDto.getPrdctFileNo())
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
                    .tagNo(prdctListInDto.getTagNo())
                    .othbcAt(prdctListInDto.getOthbcAt())
                    .reprsntAt(prdctListInDto.getReprsntAt())
                    .useAt(prdctListInDto.getUseAt())
                    .creatMberNo(prdctListInDto.getCreatMberNo())
                    .changeMberNo(prdctListInDto.getChangeMberNo())
                .build());
    }

    /**
     * 작품 목록 리스트 조회
     * @param mberNo
     * @param size
     * @param offset
     * @return
     */
    public List<PrdctListOutDto> getListPrdctListSizeByMberNo(String mberNo, Integer size, Integer offset, String sortType) {
        return prdctListMapper.selectListPrdctListSizeByMberNo(mberNo, size, offset, sortType)
            .stream()
            .map(item -> {
                PrdctListOutDto outDto = new PrdctListOutDto();
                BeanUtils.copyProperties(item, outDto);

                return outDto;
            })
            .toList();
    }

    /**
     * 작품 리스트 건수 조회
     * @param mberNo
     * @return
     */
    public int getCntPrdctListByMberNo(String mberNo) {
        return prdctListMapper.selectCntPrdctListByMberNo(mberNo);
    }
}
