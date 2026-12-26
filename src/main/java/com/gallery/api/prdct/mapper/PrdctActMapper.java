package com.gallery.api.prdct.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.prdct.entity.PrdctActEntity;

/**
 * 작품활동Mapper
 * PrdctActMapper
 */
@Mapper
public interface PrdctActMapper {
    int insertPrdctAct(PrdctActEntity prdctActEntity);

    PrdctActEntity selectNextPrdctSnByMberNo(@Param("mberNo") String mberNo);

    int insertNextPrdctAct(PrdctActEntity prdctActEntity);

    int updatePrdctActByKey(PrdctActEntity prdctActEntity);

    PrdctActEntity selectPrdctActByPrdctActNoAndSnAndMberNo(PrdctActEntity prdctActEntity);

    List<PrdctActEntity> selectListPrdctActByMberNo(@Param("mberNo") String mberNo);

    List<PrdctActEntity> selectListPrdctActByCodeAndMberNo(@Param("groupCode") String groupCode, @Param("rm") String rm, @Param("mberNo") String mberNo);
}
