package com.gallery.api.etc.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.etc.dto.in.WrterSttemntInDto;
import com.gallery.api.etc.entity.WrterSttemntEntity;
import com.gallery.api.etc.mapper.WrterSttemntMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WrterSttemntService {
    private final WrterSttemntMapper wrterSttemntMapper;

    /**
     * 작성자신고 등록 및 작성자신고번호 조회
     * @param inDto
     * @return
     */
    public String createWrterSttemnt(WrterSttemntInDto inDto) {
        WrterSttemntEntity wrterSttemntEntity = new WrterSttemntEntity();
        BeanUtils.copyProperties(inDto, wrterSttemntEntity);

        wrterSttemntMapper.insertWrterSttemnt(wrterSttemntEntity);

        return wrterSttemntEntity.getWrterSttemntNo();
    }
}
