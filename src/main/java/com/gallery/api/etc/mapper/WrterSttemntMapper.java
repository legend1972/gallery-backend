package com.gallery.api.etc.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.gallery.api.etc.entity.WrterSttemntEntity;

@Mapper
public interface WrterSttemntMapper {
    int insertWrterSttemnt(WrterSttemntEntity wrterSttemntEntity);
}
