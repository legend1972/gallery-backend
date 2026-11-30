package com.gallery.api.etc.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.etc.dto.TagBindingDto;
import com.gallery.api.etc.entity.TagEntity;

@Mapper
public interface TagMapper {
    TagEntity selectTagByKey(TagEntity tagEntity);

    List<TagEntity> selectListTagByTagNo(@Param("tagNo") String tagNo);

    int insertTag(TagBindingDto tagBindingDto);

    int deleteTagByTagNo(@Param("tagNo") String tagNo);
}
