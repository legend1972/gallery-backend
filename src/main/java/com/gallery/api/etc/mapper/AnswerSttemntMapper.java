package com.gallery.api.etc.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.gallery.api.etc.entity.AnswerSttemntEntity;

@Mapper
public interface AnswerSttemntMapper {
    int insertAnswerSttemnt(AnswerSttemntEntity answerSttemntEntity);
}
