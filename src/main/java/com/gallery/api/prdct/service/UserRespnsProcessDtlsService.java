package com.gallery.api.prdct.service;

import org.springframework.stereotype.Service;

import com.gallery.api.prdct.mapper.UserRespnsProcessDtlsMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserRespnsProcessDtlsService {
    private final UserRespnsProcessDtlsMapper userRespnsProcessDtlsMapper;

    /**
     * 사용자반응처리내역 건수 조회
     * @param trgetMberNo
     * @param heartProcessCode
     * @param userRespnsCode
     * @return
     */
    public int getCntByTrgetMberNoAndEtc(String trgetMberNo, String heartProcessCode, String userRespnsCode, String prdctListNo, String prdctNo, String mberNo) {
        return userRespnsProcessDtlsMapper.selectCntByTrgetMberNoAndEtc(trgetMberNo, heartProcessCode, userRespnsCode, prdctListNo, prdctNo, mberNo);
    }
}
