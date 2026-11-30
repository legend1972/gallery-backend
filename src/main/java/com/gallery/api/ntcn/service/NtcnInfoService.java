package com.gallery.api.ntcn.service;

import org.apache.ibatis.annotations.Param;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.ntcn.dto.in.NtcnInfoInDto;
import com.gallery.api.ntcn.entity.NtcnInfoEntity;
import com.gallery.api.ntcn.mapper.NtcnInfoMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NtcnInfoService {
    private final NtcnInfoMapper ntcnInfoMapper;

    /**
     * 알림정보 등록
     * @param ntcnInfoInDto
     */
    public void createNtcnInfo(NtcnInfoInDto ntcnInfoInDto) {
        NtcnInfoEntity ntcnInfoEntity = new NtcnInfoEntity();

        BeanUtils.copyProperties(ntcnInfoInDto, ntcnInfoEntity);

        ntcnInfoMapper.insertNtcnInfo(ntcnInfoEntity);
    }

    /**
     * 알림정보 삭제
     * @param changeMberNo
     * @param trgetMberNo
     * @param prdctListNo
     * @param prdctNo
     * @param mberNo
     * @return
     */
    public int chgNtcnInfoByTrgetMberNo(String changeMberNo, String trgetMberNo, String prdctListNo, String prdctNo, String mberNo) {
        return ntcnInfoMapper.updateNtcnInfoByTrgetMberNo(changeMberNo, trgetMberNo, prdctListNo, prdctNo, mberNo);
    }
}
