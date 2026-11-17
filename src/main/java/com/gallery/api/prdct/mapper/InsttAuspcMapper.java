package com.gallery.api.prdct.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.gallery.api.prdct.entity.InsttAuspcEntity;

@Mapper
public interface InsttAuspcMapper {
    public int insertInsttAuspc(InsttAuspcEntity insttAuspcEntity);

    public InsttAuspcEntity selectNextSnByMberNo(InsttAuspcEntity insttAuspcEntity);

    public int insertNextInsttAuspc(InsttAuspcEntity insttAuspcEntity);

    public List<InsttAuspcEntity> selectListInsttAuspcByPrdctActNoAndPrdctSnAndMberNo(InsttAuspcEntity insttAuspcEntity);

    public int updateInsttAuspcByInsttAuspcNoAndSn(InsttAuspcEntity insttAuspcEntity);

    public int updateInsttAuspcByKey(InsttAuspcEntity insttAuspcEntity);
}
