package com.gallery.api.prdct.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.prdct.entity.UserRespnsProcessDtlsEntity;

@Mapper
public interface UserRespnsProcessDtlsMapper {
    int selectCntByTrgetMberNoAndEtc(@Param("trgetMberNo") String trgetMberNo
                                    , @Param("heartProcessCode") String heartProcessCode
                                    , @Param("userRespnsCode") String userRespnsCode
                                    , @Param("prdctListNo") String prdctListNo
                                    , @Param("prdctNo") String prdctNo
                                    , @Param("mberNo") String mberNo);
    
    int selectArtsLikeCntByTrgetMberNoAndEtc(@Param("trgetMberNo") String trgetMberNo
                                    , @Param("heartProcessCode") String heartProcessCode
                                    , @Param("userRespnsCode") String userRespnsCode
                                    , @Param("mberNo") String mberNo);
    
    int insertUserRespnsProcessDtls(UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity);

    int updateUserRespnsProcessDtls(@Param("processDtlsNo") String processDtlsNo
                                    , @Param("changeMberNo") String changeMberNo);

    UserRespnsProcessDtlsEntity selectUserRespnsProcessDtlsByTrgetMberNoAndEtc(@Param("trgetMberNo") String trgetMberNo
                                    , @Param("heartProcessCode") String heartProcessCode
                                    , @Param("userRespnsCode") String userRespnsCode
                                    , @Param("prdctListNo") String prdctListNo
                                    , @Param("prdctNo") String prdctNo
                                    , @Param("mberNo") String mberNo);

    int selectAnswerLikeCntByTrgetMberNoAndEtc(@Param("trgetMberNo") String trgetMberNo
                                    , @Param("heartProcessCode") String heartProcessCode
                                    , @Param("userRespnsCode") String userRespnsCode
                                    , @Param("answerNo") String answerNo);
    
    UserRespnsProcessDtlsEntity selectAnswerLikeAtByTrgetMberNoAndEtc(@Param("mberNo") String mberNo
                                    , @Param("heartProcessCode") String heartProcessCode
                                    , @Param("userRespnsCode") String userRespnsCode
                                    , @Param("answerNo") String answerNo);
    
    int updateListUserRespnsProcessDtls(@Param("dto") UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity, String answerNo);

    UserRespnsProcessDtlsEntity selectCntUserRespnsProcessDtlsByMberNoAndEtc(UserRespnsProcessDtlsEntity userRespnsProcessDtlsEntity);
}
