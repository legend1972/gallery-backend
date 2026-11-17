package com.gallery.api.prdct.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.gallery.api.prdct.dto.in.InsttAuspcInDto;
import com.gallery.api.prdct.dto.out.InsttAuspcOutDto;
import com.gallery.api.prdct.entity.InsttAuspcEntity;
import com.gallery.api.prdct.mapper.InsttAuspcMapper;

import lombok.RequiredArgsConstructor;

/**
 * 기관주최서비스
 * InsttAuspcService
 */
@Service
@RequiredArgsConstructor
public class InsttAuspcService {
    private final InsttAuspcMapper insttAuspcMapper;

    /**
     * 기관주최등록 및 기관주최번호 조회
     * @param insttAuspcInDto
     * @return
     */
    public String createInsttAuspc(InsttAuspcInDto insttAuspcInDto) {
        InsttAuspcEntity insttAuspcEntity = InsttAuspcEntity
            .builder()
                .sn(insttAuspcInDto.getSn())
                .prdctActNo(insttAuspcInDto.getPrdctActNo())
                .prdctSn(insttAuspcInDto.getPrdctSn())
                .mberNo(insttAuspcInDto.getMberNo())
                .insttAuspcNm(insttAuspcInDto.getInsttAuspcNm())
                .roleCode(insttAuspcInDto.getRoleCode())
                .partcptnBgnde(insttAuspcInDto.getPartcptnBgnde())
                .partcptnEndde(insttAuspcInDto.getPartcptnEndde())
                .insttAuspcIntrcn(insttAuspcInDto.getInsttAuspcIntrcn())
                .reprsntFileNo(insttAuspcInDto.getReprsntFileNo())
                .adres(insttAuspcInDto.getAdres())
                .telno(insttAuspcInDto.getTelno())
                .hmpg(insttAuspcInDto.getHmpg())
                .useAt(insttAuspcInDto.getUseAt())
                .creatMberNo(insttAuspcInDto.getCreatMberNo())
                .changeMberNo(insttAuspcInDto.getChangeMberNo())
            .build();
        
        insttAuspcMapper.insertInsttAuspc(insttAuspcEntity);

        return insttAuspcEntity.getInsttAuspcNo();
    }

    /**
     * 다음순번 및 기관주최번호 조회
     * @param prdctActNo
     * @param prdctSn
     * @param mberNo
     * @return
     */
    public InsttAuspcOutDto getNextSnByMberNo(String prdctActNo, Integer prdctSn, String mberNo) {
        InsttAuspcEntity insttAuspcEntity = insttAuspcMapper.selectNextSnByMberNo(InsttAuspcEntity
            .builder()
                .prdctActNo(prdctActNo)
                .prdctSn(prdctSn)
                .mberNo(mberNo)
            .build()
        );
        if(insttAuspcEntity == null) {
            return null;
        }

        return InsttAuspcOutDto
                .builder()
                    .insttAuspcNo(insttAuspcEntity.getInsttAuspcNo())
                    .sn(insttAuspcEntity.getSn())
                .build();
    }

    /**
     * 기관주최등록
     * @param insttAuspcInDto
     */
    public void createNextInsttAuspc(InsttAuspcInDto insttAuspcInDto) {
        insttAuspcMapper.insertNextInsttAuspc(InsttAuspcEntity
            .builder()
                .insttAuspcNo(insttAuspcInDto.getInsttAuspcNo())
                .sn(insttAuspcInDto.getSn())
                .prdctActNo(insttAuspcInDto.getPrdctActNo())
                .prdctSn(insttAuspcInDto.getPrdctSn())
                .mberNo(insttAuspcInDto.getMberNo())
                .insttAuspcNm(insttAuspcInDto.getInsttAuspcNm())
                .roleCode(insttAuspcInDto.getRoleCode())
                .partcptnBgnde(insttAuspcInDto.getPartcptnBgnde())
                .partcptnEndde(insttAuspcInDto.getPartcptnEndde())
                .insttAuspcIntrcn(insttAuspcInDto.getInsttAuspcIntrcn())
                .reprsntFileNo(insttAuspcInDto.getReprsntFileNo())
                .adres(insttAuspcInDto.getAdres())
                .telno(insttAuspcInDto.getTelno())
                .hmpg(insttAuspcInDto.getHmpg())
                .useAt(insttAuspcInDto.getUseAt())
                .creatMberNo(insttAuspcInDto.getCreatMberNo())
                .changeMberNo(insttAuspcInDto.getChangeMberNo())
            .build());
    }

    /**
     * 기관주최 리스트 조회
     * @param insttAuspcInDto
     * @return
     */
    public List<InsttAuspcOutDto> getListInsttAuspcByPrdctActNoAndPrdctSnAndMberNo(InsttAuspcInDto insttAuspcInDto) {
        List<InsttAuspcEntity> insttAuspcEntityList = insttAuspcMapper.selectListInsttAuspcByPrdctActNoAndPrdctSnAndMberNo(InsttAuspcEntity
            .builder()
                .prdctActNo(insttAuspcInDto.getPrdctActNo())
                .prdctSn(insttAuspcInDto.getPrdctSn())
                .mberNo(insttAuspcInDto.getMberNo())
            .build());

        List<InsttAuspcOutDto> list = new ArrayList<>();
        for(InsttAuspcEntity insttAuspcEntity : insttAuspcEntityList) {
            list.add(InsttAuspcOutDto
                        .builder()
                            .insttAuspcNo(insttAuspcEntity.getInsttAuspcNo())
                            .sn(insttAuspcEntity.getSn())
                            .prdctActNo(insttAuspcEntity.getPrdctActNo())
                            .prdctSn(insttAuspcEntity.getPrdctSn())
                            .mberNo(insttAuspcEntity.getMberNo())
                            .insttAuspcNm(insttAuspcEntity.getInsttAuspcNm())
                            .roleCode(insttAuspcEntity.getRoleCode())
                            .partcptnBgnde(insttAuspcEntity.getPartcptnBgnde())
                            .partcptnEndde(insttAuspcEntity.getPartcptnEndde())
                            .insttAuspcIntrcn(insttAuspcEntity.getInsttAuspcIntrcn())
                            .reprsntFileNo(insttAuspcEntity.getReprsntFileNo())
                            .adres(insttAuspcEntity.getAdres())
                            .telno(insttAuspcEntity.getTelno())
                            .hmpg(insttAuspcEntity.getHmpg())
                            .useAt(insttAuspcEntity.getUseAt())
                            .creatMberNo(insttAuspcEntity.getCreatMberNo())
                            .changeMberNo(insttAuspcEntity.getChangeMberNo())
                        .build());
        }

        return list;
    }

    /**
     * 사용여부 'N' 으로 변경
     * @param insttAuspcInDto
     * @return
     */
    public int changeInsttAuspcByInsttAuspcNoAndSn(InsttAuspcInDto insttAuspcInDto) {
        return insttAuspcMapper.updateInsttAuspcByInsttAuspcNoAndSn(InsttAuspcEntity
                .builder()
                    .changeMberNo(insttAuspcInDto.getChangeMberNo())
                    .insttAuspcNo(insttAuspcInDto.getInsttAuspcNo())
                    .sn(insttAuspcInDto.getSn())
                .build());
    }

    /**
     * 기관주최 변경
     * @param insttAuspcInDto
     * @return
     */
    public int changeInsttAuspcByKey(InsttAuspcInDto insttAuspcInDto) {
        return insttAuspcMapper.updateInsttAuspcByKey(InsttAuspcEntity
                .builder()
                    .insttAuspcNo(insttAuspcInDto.getInsttAuspcNo())
                    .sn(insttAuspcInDto.getSn())
                    .prdctActNo(insttAuspcInDto.getPrdctActNo())
                    .prdctSn(insttAuspcInDto.getPrdctSn())
                    .mberNo(insttAuspcInDto.getMberNo())
                    .insttAuspcNm(insttAuspcInDto.getInsttAuspcNm())
                    .roleCode(insttAuspcInDto.getRoleCode())
                    .partcptnBgnde(insttAuspcInDto.getPartcptnBgnde())
                    .partcptnEndde(insttAuspcInDto.getPartcptnEndde())
                    .insttAuspcIntrcn(insttAuspcInDto.getInsttAuspcIntrcn())
                    .reprsntFileNo(insttAuspcInDto.getReprsntFileNo())
                    .adres(insttAuspcInDto.getAdres())
                    .telno(insttAuspcInDto.getTelno())
                    .hmpg(insttAuspcInDto.getHmpg())
                    .useAt(insttAuspcInDto.getUseAt())
                    .changeMberNo(insttAuspcInDto.getChangeMberNo())
                .build());
    }
}
