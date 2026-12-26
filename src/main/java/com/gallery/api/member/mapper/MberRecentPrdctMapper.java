package com.gallery.api.member.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.gallery.api.member.entity.MberRecentPrdctEntity;

@Mapper
public interface MberRecentPrdctMapper {
    MberRecentPrdctEntity selectMberRecentPrdctByUniqueKey(MberRecentPrdctEntity mberRecentPrdctEntity);

    int insertMberRecentPrdct(MberRecentPrdctEntity mberRecentPrdctEntity);

    int updateMberRecentPrdctByUniqueKey(MberRecentPrdctEntity mberRecentPrdctEntity);
}
