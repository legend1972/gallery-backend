package com.gallery.api.ntcn.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.ntcn.entity.NtcnTyEntity;

@Mapper
public interface NtcnTyMapper {
    NtcnTyEntity selectNtcnTyByNtcnTyCode(@Param("ntcnTyCode") String ntcnTyCode, @Param("ntcnSetupCode") String ntcnSetupCode);

    List<NtcnTyEntity> selectListNtcnTyByCode(@Param("ntcnCtgryCode") String ntcnCtgryCode, @Param("eventTyCode") String eventTyCode);
}
