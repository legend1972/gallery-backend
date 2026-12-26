package com.gallery.api.artist.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.artist.dto.GenreInfoBindingDto;
import com.gallery.api.artist.dto.in.GenreInfoInDto;
import com.gallery.api.artist.dto.out.GenreInfoOutDto;
import com.gallery.api.artist.mapper.GenreInfoMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GenreInfoService {
    private final GenreInfoMapper genreInfoMapper;

    /**
     * 장르 정보 리스트 조회
     * @param mberNo
     * @return
     */
    public List<GenreInfoOutDto> getListGenreInfoByMberNo(String mberNo) {
        return genreInfoMapper.selectListGenreInfoByMberNo(mberNo)
            .stream()
            .map((genreInfo) -> {
                GenreInfoOutDto outDto = new GenreInfoOutDto();
                BeanUtils.copyProperties(genreInfo, outDto);

                return outDto;
            }).toList();
    }

    /**
     * 장르 정보 리스트 등록
     * @param genreInfoInDtoList
     */
    public void createListGenreInfo(List<GenreInfoInDto> genreInfoInDtoList) {
        genreInfoMapper.insertListGenreInfo(GenreInfoBindingDto
            .builder()
                .genreList(genreInfoInDtoList)
            .build());
    }

    /**
     * 장르 정보 회원번호로 삭제
     * @param mberNo
     * @return
     */
    public int delListGenreInfo(String mberNo) {
        return genreInfoMapper.deleteListGenreInfo(mberNo);
    }
}
