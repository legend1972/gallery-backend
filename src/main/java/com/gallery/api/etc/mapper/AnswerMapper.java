package com.gallery.api.etc.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.etc.entity.AnswerEntity;
import com.gallery.api.prdct.entity.UserRespnsProcessDtlsEntity;

@Mapper
public interface AnswerMapper {
    // List<AnswerEntity> selectListAnswerByPrdctListNoAndEtc(@Param("mberNo") String mberNo, @Param("prdctListNo") String prdctListNo, @Param("prdctNo") String prdctNo, @Param("answerSttusCode") String answerSttusCode);
    List<AnswerEntity> selectListAnswerByPrdctListNoAndEtc(@Param("dto") AnswerEntity answerEntity, @Param("dto2") UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity);

    int insertAnswer(AnswerEntity answerEntity);

    AnswerEntity selectAnswerByAnswerNo(String answerNo);

    int updateAnswerByAnswerNo(AnswerEntity answerEntity);

    List<AnswerEntity> selectListAnswerByAnswerMberNoAndEtc(@Param("answerMberNo") String answerMberNo, @Param("answerSttusCode") String answerSttusCode);
}
