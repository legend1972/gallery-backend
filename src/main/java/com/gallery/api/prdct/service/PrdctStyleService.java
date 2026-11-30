package com.gallery.api.prdct.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.prdct.dto.PrdctStyleBindingDto;
import com.gallery.api.prdct.dto.in.PrdctStyleInDto;
import com.gallery.api.prdct.dto.out.PrdctStyleOutDto;
import com.gallery.api.prdct.entity.PrdctStyleEntity;
import com.gallery.api.prdct.mapper.PrdctStyleMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PrdctStyleService {
    private final PrdctStyleMapper prdctStyleMapper;

    /**
     * 작품스타일 조회
     * @param prdctStyleInDto
     * @return
     */
    public PrdctStyleOutDto getPrdctStyleByKey(PrdctStyleInDto prdctStyleInDto) {
        PrdctStyleEntity prdctStyleEntity = prdctStyleMapper.selectPrdctStyleByKey(PrdctStyleEntity
            .builder()
                .prdctStyleNo(prdctStyleInDto.getPrdctStyleNo())
                .sn(prdctStyleInDto.getSn())
            .build());

        if(prdctStyleEntity == null) {
            return null;
        }

        PrdctStyleOutDto outDto = new PrdctStyleOutDto();
        BeanUtils.copyProperties(prdctStyleEntity, outDto);

        return outDto;
    }

    /**
     * 작품스타일 리스트 조회
     * @param prdctListNo
     * @param prdctNo
     * @param mberNo
     * @return
     */
    public List<PrdctStyleOutDto> getListPrdctStyleByFkey(String prdctListNo, String prdctNo, String mberNo) {
        return prdctStyleMapper.selectListPrdctStyleByFkey(prdctListNo, prdctNo, mberNo)
                .stream()
                .map((prdctStyle) -> {
                    PrdctStyleOutDto outDto = new PrdctStyleOutDto();
                    BeanUtils.copyProperties(prdctStyle, outDto);
                    return outDto;
                })
                .toList();
    }

    /**
     * 작품스타일 리스트 등록
     * @param prdctStyleInDtoList
     */
    public void createPrdctStyle(List<PrdctStyleInDto> prdctStyleInDtoList) {
        PrdctStyleBindingDto prdctStyleBindingDto = PrdctStyleBindingDto
            .builder()
                .prdctStyleInDtoList(prdctStyleInDtoList)
            .build();
    
        prdctStyleMapper.insertPrdctStyle(prdctStyleBindingDto);
    }

    /**
     * 작품스타일 리스트 삭제
     * @param prdctListNo
     * @param prdctNo
     * @param mberNo
     */
    public void delListPrdctStyleByKey(String prdctListNo, String prdctNo, String mberNo) {
        prdctStyleMapper.deleteListPrdctStyleByKey(prdctListNo, prdctNo, mberNo);
    }
}
