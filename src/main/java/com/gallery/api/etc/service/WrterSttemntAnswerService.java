package com.gallery.api.etc.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.etc.dto.in.WrterSttemntAnswerInDto;
import com.gallery.api.etc.entity.WrterSttemntAnswerEntity;
import com.gallery.api.etc.mapper.WrterSttemntAnswerMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WrterSttemntAnswerService {
    private final WrterSttemntAnswerMapper wrterSttemntAnswerMapper;

    /**
     * 작성자신고댓글 등록
     * @param inDto
     */
    public void createWrterSttemntAnswer(WrterSttemntAnswerInDto inDto) {
        WrterSttemntAnswerEntity wrterSttemntAnswerEntity = new WrterSttemntAnswerEntity();
        BeanUtils.copyProperties(inDto, wrterSttemntAnswerEntity);

        wrterSttemntAnswerMapper.insertWrterSttemntAnswer(wrterSttemntAnswerEntity);
    }
}
