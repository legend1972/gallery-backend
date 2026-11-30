package com.gallery.api.etc.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.gallery.api.etc.dto.TagBindingDto;
import com.gallery.api.etc.dto.in.TagInDto;
import com.gallery.api.etc.dto.out.TagOutDto;
import com.gallery.api.etc.entity.TagEntity;
import com.gallery.api.etc.mapper.TagMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagMapper tagMapper;

    /**
     * 태그 조회
     * @param tagInDto
     * @return
     */
    public TagOutDto getTagByKey(TagInDto tagInDto) {
        TagEntity tagEntity = tagMapper.selectTagByKey(TagEntity
            .builder()
                .tagNo(tagInDto.getTagNo())
                .sn(tagInDto.getSn())
            .build());
        
        if(tagEntity == null) {
            return null;
        }
        return TagOutDto
                .builder()
                    .tagNo(tagEntity.getTagNo())
                    .sn(tagEntity.getSn())
                    .tagNm(tagEntity.getTagNm())
                    .creatMberNo(tagEntity.getCreatMberNo())
                    .creatDt(tagEntity.getCreatDt())
                    .changeMberNo(tagEntity.getChangeMberNo())
                    .changeDt(tagEntity.getChangeDt())
                .build();
    }

    /**
     * 태그 리스트 조회
     * @param tagNo
     * @return
     */
    public List<TagOutDto> getListTagByTagNo(String tagNo) {
        return tagMapper.selectListTagByTagNo(tagNo)
                    .stream()
                    .map((tag) -> {
                        TagOutDto outDto = new TagOutDto();
                        BeanUtils.copyProperties(tag, outDto);

                        return outDto;
                    }).toList();
    }

    /**
     * 태그 등록 및 태그번호 조회
     * @param tagInDtoList
     * @return
     */
    public String createTag(List<TagInDto> tagInDtoList) {
        TagBindingDto tagBindingDto = TagBindingDto
            .builder()
                .tagInDtoList(tagInDtoList)
            .build();

        tagMapper.insertTag(tagBindingDto);

        return tagBindingDto.getTagNo();
    }

    /**
     * 태그 삭제
     * @param tagNo
     * @return
     */
    public int delTagByTagNo(String tagNo) {
        return tagMapper.deleteTagByTagNo(tagNo);
    }
}
