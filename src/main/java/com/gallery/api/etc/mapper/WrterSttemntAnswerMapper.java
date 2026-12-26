package com.gallery.api.etc.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.gallery.api.etc.entity.WrterSttemntAnswerEntity;

@Mapper
public interface WrterSttemntAnswerMapper {
    int insertWrterSttemntAnswer(WrterSttemntAnswerEntity wrterSttemntAnswerEntity);
}
