package com.gallery.api.prdct.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.prdct.dto.PrdctStyleBindingDto;
import com.gallery.api.prdct.entity.PrdctStyleEntity;

@Mapper
public interface PrdctStyleMapper {
    PrdctStyleEntity selectPrdctStyleByKey(PrdctStyleEntity prdctStyleEntity);

    List<PrdctStyleEntity> selectListPrdctStyleByFkey(@Param("prdctListNo") String prdctListNo, @Param("prdctNo") String prdctNo, @Param("mberNo") String mberNo);

    int insertPrdctStyle(PrdctStyleBindingDto prdctStyleBindingDto);

    int deleteListPrdctStyleByKey(@Param("prdctListNo") String prdctListNo, @Param("prdctNo") String prdctNo, @Param("mberNo") String mberNo);
}
