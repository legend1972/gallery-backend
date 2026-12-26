package com.gallery.api.etc.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.etc.dto.in.AnswerInDto;
import com.gallery.api.etc.dto.out.AnswerOutDto;
import com.gallery.api.etc.entity.AnswerEntity;
import com.gallery.api.etc.mapper.AnswerMapper;
import com.gallery.api.prdct.dto.in.UserRespnsProcessDtlsInDto;
import com.gallery.api.prdct.entity.UserRespnsProcessDtlsEntity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AnswerService {
    private final AnswerMapper answerMapper;

    /**
     * 댓글 리스트 조회
     * @param mberNo
     * @param prdctListNo
     * @param prdctNo
     * @param answerSttusCode
     * @return
     */
    public List<AnswerOutDto> getListAnswerByPrdctListNoAndEtc(AnswerInDto answerInDto, UserRespnsProcessDtlsInDto userRespnsProcessDtlsInDto) {
        return answerMapper.selectListAnswerByPrdctListNoAndEtc(
            AnswerEntity
                .builder()
                    .mberNo(answerInDto.getMberNo())
                    .prdctListNo(answerInDto.getPrdctListNo())
                    .prdctNo(answerInDto.getPrdctNo())
                    .answerSttusCode(answerInDto.getAnswerSttusCode())
                .build(),
            UserRespnsProcessDtlsEntity
                .builder()
                    .mberNo(userRespnsProcessDtlsInDto.getMberNo())
                    .userRespnsCode(userRespnsProcessDtlsInDto.getUserRespnsCode())
                    .heartProcessCode(userRespnsProcessDtlsInDto.getHeartProcessCode())
                .build())
            .stream()
            .map((item) -> {
                AnswerOutDto outDto = new AnswerOutDto();
                BeanUtils.copyProperties(item, outDto);

                return outDto;
            })
            .toList();
    }

    /**
     * 댓글 등록
     * @param answerInDto
     */
    public void createAnswer(AnswerInDto answerInDto) {
        AnswerEntity outDto = new AnswerEntity();
        BeanUtils.copyProperties(answerInDto, outDto);

        answerMapper.insertAnswer(outDto);
    }

    /**
     * 댓글 번호로 댓글 조회
     * @param answerNo
     * @return
     */
    public AnswerOutDto getAnswerByAnswerNo(String answerNo) {
        AnswerEntity answerEntity = answerMapper.selectAnswerByAnswerNo(answerNo);
        if(answerEntity == null) {
            return null;
        }

        AnswerOutDto outDto = new AnswerOutDto();
        BeanUtils.copyProperties(answerEntity, outDto);

        return outDto;
    }

    /**
     * 댓글 번호로 댓글 변경
     * @param answerInDto
     * @return
     */
    public int chgAnswerByAnswerNo(AnswerInDto answerInDto) {
        AnswerEntity answerEntity = new AnswerEntity();
        BeanUtils.copyProperties(answerInDto, answerEntity);
        
        return answerMapper.updateAnswerByAnswerNo(answerEntity);
    }

    /**
     * 댓글 리스트 조회
     * @param answerMberNo
     * @param answerSttusCode
     * @return
     */
    public List<AnswerOutDto> getListAnswerByAnswerMberNoAndEtc(String answerMberNo, String answerSttusCode) {
        return answerMapper.selectListAnswerByAnswerMberNoAndEtc(answerMberNo, answerSttusCode)
                .stream()
                .map((item) -> {
                    AnswerOutDto outDto = new AnswerOutDto();
                    BeanUtils.copyProperties(item, outDto);
                    return outDto;
                })
                .toList();
    }
}
