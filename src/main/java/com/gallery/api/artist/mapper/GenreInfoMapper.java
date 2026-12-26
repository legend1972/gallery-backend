package com.gallery.api.artist.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.gallery.api.artist.dto.GenreInfoBindingDto;
import com.gallery.api.artist.entity.GenreInfoEntity;

@Mapper
public interface GenreInfoMapper {
    List<GenreInfoEntity> selectListGenreInfoByMberNo(@Param("mberNo") String mberNo);

    int insertListGenreInfo(GenreInfoBindingDto genreInfoBindingDto);

    int deleteListGenreInfo(@Param("mberNo") String mberNo);
}
