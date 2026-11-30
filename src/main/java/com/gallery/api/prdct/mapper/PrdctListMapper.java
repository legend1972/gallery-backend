package com.gallery.api.prdct.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.prdct.entity.PrdctListEntity;

@Mapper
public interface PrdctListMapper {
    PrdctListEntity selectPrdctListByKey(PrdctListEntity prdctListEntity);

    List<PrdctListEntity> selectListPrdctListByMberNo(@Param("mberNo") String mberNo);

    int insertPrdctList(PrdctListEntity prdctListEntity);

    int updatePrdctListByKey(PrdctListEntity prdctListEntity);
}
