package com.gallery.api.ntcn.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.ntcn.entity.NtcnInfoEntity;

@Mapper
public interface NtcnInfoMapper {
    int insertNtcnInfo(NtcnInfoEntity ntcnInfoEntity);

    int updateNtcnInfoByTrgetMberNo(@Param("changeMberNo") String changeMberNo, @Param("trgetMberNo") String trgetMberNo, @Param("prdctListNo") String prdctListNo, @Param("prdctNo") String prdctNo, @Param("mberNo") String mberNo);
}
