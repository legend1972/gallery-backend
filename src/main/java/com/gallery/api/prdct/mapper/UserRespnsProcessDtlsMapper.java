package com.gallery.api.prdct.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserRespnsProcessDtlsMapper {
    int selectCntByTrgetMberNoAndEtc(@Param("trgetMberNo") String trgetMberNo
                                    , @Param("heartProcessCode") String heartProcessCode
                                    , @Param("userRespnsCode") String userRespnsCode
                                    , @Param("prdctListNo") String prdctListNo
                                    , @Param("prdctNo") String prdctNo
                                    , @Param("mberNo") String mberNo);
}
