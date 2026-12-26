package com.gallery.api.etc.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.etc.dto.in.AnswerSttemntInDto;
import com.gallery.api.etc.entity.AnswerSttemntEntity;
import com.gallery.api.etc.mapper.AnswerSttemntMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AnswerSttemntService {
    private final AnswerSttemntMapper answerSttemntMapper;

    /**
     * 댓글 신고 등록
     * @param answerSttemntInDto
     */
    public void createAnswerSttemnt(AnswerSttemntInDto answerSttemntInDto) {
        AnswerSttemntEntity answerSttemntEntity = new AnswerSttemntEntity();
        BeanUtils.copyProperties(answerSttemntInDto, answerSttemntEntity);

        answerSttemntMapper.insertAnswerSttemnt(answerSttemntEntity);
    }
}
