package com.gallery.api.prdct.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;
import com.gallery.api.prdct.dto.out.UserRespnsProcessDtlsOutDto;
import com.gallery.api.prdct.entity.UserRespnsProcessDtlsEntity;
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

    /**
     * 사용자반응처리내역 조회
     * @param trgetMberNo
     * @param heartProcessCode
     * @param userRespnsCode
     * @param prdctListNo
     * @param prdctNo
     * @param mberNo
     * @return
     */
    public UserRespnsProcessDtlsOutDto getUserRespnsProcessDtlsByTrgetMberNoAndEtc(String trgetMberNo, String heartProcessCode, String userRespnsCode, String prdctListNo, String prdctNo, String mberNo) {
        UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity = userRespnsProcessDtlsMapper.selectUserRespnsProcessDtlsByTrgetMberNoAndEtc(trgetMberNo, heartProcessCode, userRespnsCode, prdctListNo, prdctNo, mberNo);
        if(userRespnsProcessDtlsEntity == null) {
            return null;
        }

        UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = new UserRespnsProcessDtlsOutDto();
        BeanUtils.copyProperties(userRespnsProcessDtlsEntity, userRespnsProcessDtlsOutDto);

        return userRespnsProcessDtlsOutDto;
    }

    /**
     * 사용자반응처리내역 작가 좋아요 건수 조회
     * @param trgetMberNo
     * @param heartProcessCode
     * @param userRespnsCode
     * @param mberNo
     * @return
     */
    public int getArtsLikeCntByTrgetMberNoAndEtc(String trgetMberNo, String heartProcessCode, String userRespnsCode, String mberNo) {
        return userRespnsProcessDtlsMapper.selectArtsLikeCntByTrgetMberNoAndEtc(trgetMberNo, heartProcessCode, userRespnsCode, mberNo);
    }

    /**
     * 사용자반응처리내역 등록
     * @param userRespnsProcessDtlsInDto
     */
    public void createUserRespnsProcessDtls(UserRespnsProcessDtlsInDto userRespnsProcessDtlsInDto) {
        UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity = new UserRespnsProcessDtlsEntity();
        BeanUtils.copyProperties(userRespnsProcessDtlsInDto, userRespnsProcessDtlsEntity);

        userRespnsProcessDtlsMapper.insertUserRespnsProcessDtls(userRespnsProcessDtlsEntity);
    }

    /**
     * 사용자반응처리내역 만료 처리
     * @param processDtlsNo
     * @param changeMberNo
     */
    public void changeUserRespnsProcessDtls(String processDtlsNo, String changeMberNo) {
        userRespnsProcessDtlsMapper.updateUserRespnsProcessDtls(processDtlsNo, changeMberNo);
    }

    /**
     * 사용자반응처리내역 댓글 좋아요 건수 조회
     * @param trgetMberNo
     * @param heartProcessCode
     * @param userRespnsCode
     * @param answerNo
     * @return
     */
    public int getAnswerLikeCntByTrgetMberNoAndEtc(String trgetMberNo, String heartProcessCode, String userRespnsCode, String answerNo) {
        return userRespnsProcessDtlsMapper.selectAnswerLikeCntByTrgetMberNoAndEtc(trgetMberNo, heartProcessCode, userRespnsCode, answerNo);
    }

    /**
     * 사용자반응처리내역 댓글 좋아요 조회
     * @param mberNo
     * @param heartProcessCode
     * @param userRespnsCode
     * @param answerNo
     * @return
     */
    public UserRespnsProcessDtlsOutDto getAnswerLikeAtByTrgetMberNoAndEtc(String mberNo, String heartProcessCode, String userRespnsCode, String answerNo) {
        UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity = userRespnsProcessDtlsMapper.selectAnswerLikeAtByTrgetMberNoAndEtc(mberNo, heartProcessCode, userRespnsCode, answerNo);
        if(userRespnsProcessDtlsEntity == null) {
            return null;
        }

        UserRespnsProcessDtlsOutDto outDto = new UserRespnsProcessDtlsOutDto();
        BeanUtils.copyProperties(userRespnsProcessDtlsEntity, outDto);
        return outDto;
    }

    /**
     * 사용자반응처리내역 만료 처리
     * @param inDto
     * @param answerNo
     * @return
     */
    public int chgListUserRespnsProcessDtls(UserRespnsProcessDtlsInDto inDto, String answerNo) {
        UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity = new UserRespnsProcessDtlsEntity();
        BeanUtils.copyProperties(inDto, userRespnsProcessDtlsEntity);
        
        return userRespnsProcessDtlsMapper.updateListUserRespnsProcessDtls(userRespnsProcessDtlsEntity, answerNo);
    }

    /**
     * 사용자반응처리내역 건수 조회
     * @param inDto
     * @return
     */
    public UserRespnsProcessDtlsOutDto getCntUserRespnsProcessDtlsByMberNoAndEtc(UserRespnsProcessDtlsInDto inDto) {
        UserRespnsProcessDtlsEntity outDto = new UserRespnsProcessDtlsEntity();
        BeanUtils.copyProperties(inDto, outDto);

        UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity = userRespnsProcessDtlsMapper.selectCntUserRespnsProcessDtlsByMberNoAndEtc(outDto);
        if(userRespnsProcessDtlsEntity == null) {
            return null;
        }

        UserRespnsProcessDtlsOutDto userRespnsProcessDtlsOutDto = new UserRespnsProcessDtlsOutDto();
        BeanUtils.copyProperties(userRespnsProcessDtlsEntity, userRespnsProcessDtlsOutDto);

        return userRespnsProcessDtlsOutDto;
    }
}
