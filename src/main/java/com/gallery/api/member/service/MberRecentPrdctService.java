package com.gallery.api.member.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.member.dto.in.MberRecentPrdctInDto;
import com.gallery.api.member.dto.out.MberRecentPrdctOutDto;
import com.gallery.api.member.entity.MberRecentPrdctEntity;
import com.gallery.api.member.mapper.MberRecentPrdctMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MberRecentPrdctService {
    private final MberRecentPrdctMapper mberRecentPrdctMapper;

    /**
     * 회원최근작품 조회
     * @param mberRecentPrdctInDto
     * @return
     */
    public MberRecentPrdctOutDto getMberRecentPrdctByUniqueKey(MberRecentPrdctInDto mberRecentPrdctInDto) {
        MberRecentPrdctEntity mberRecentPrdctEntity = mberRecentPrdctMapper.selectMberRecentPrdctByUniqueKey(MberRecentPrdctEntity
            .builder()
                .prdctListNo(mberRecentPrdctInDto.getPrdctListNo())
                .prdctNo(mberRecentPrdctInDto.getPrdctNo())
                .mberNo(mberRecentPrdctInDto.getMberNo())
                .trgetMberNo(mberRecentPrdctInDto.getTrgetMberNo())
            .build());

        if(mberRecentPrdctEntity == null) {
            return null;
        }

        MberRecentPrdctOutDto outDto = new MberRecentPrdctOutDto();
        BeanUtils.copyProperties(mberRecentPrdctEntity, outDto);

        return outDto;
    }

    /**
     * 회원최근작품 등록
     * @param mberRecentPrdctInDto
     */
    public void createMberRecentPrdct(MberRecentPrdctInDto mberRecentPrdctInDto) {
        MberRecentPrdctEntity mberRecentPrdctEntity = new MberRecentPrdctEntity();
        BeanUtils.copyProperties(mberRecentPrdctInDto, mberRecentPrdctEntity);

        mberRecentPrdctMapper.insertMberRecentPrdct(mberRecentPrdctEntity);
    }

    /**
     * 회원최근작품 변경
     * @param mberRecentPrdctInDto
     * @return
     */
    public int chgMberRecentPrdctByUniqueKey(MberRecentPrdctInDto mberRecentPrdctInDto) {
        MberRecentPrdctEntity mberRecentPrdctEntity = new MberRecentPrdctEntity();
        BeanUtils.copyProperties(mberRecentPrdctInDto, mberRecentPrdctEntity);

        return mberRecentPrdctMapper.updateMberRecentPrdctByUniqueKey(mberRecentPrdctEntity);
    }
}
