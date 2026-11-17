package com.gallery.api.prdct.dto;

import java.util.List;

import com.gallery.api.file.dto.in.FileDetailInDto;
import com.gallery.api.file.dto.in.FileDtlsInDto;
import com.gallery.api.prdct.dto.in.InsttAuspcChangeInDto;
import com.gallery.api.prdct.dto.in.InsttAuspcInDto;
import com.gallery.api.prdct.dto.in.PrdctActInDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrdctActEtcChangeBindingInDto {
    private String prdctActNo;
    private Integer prdctSn;
    private PrdctActInDto prdctActInDto;
    private List<InsttAuspcInDto> aditInsttAuspcList;
    private List<InsttAuspcChangeInDto> changeInsttAuspcList;
    private List<InsttAuspcInDto> deleteInsttAuspcList;
    private List<FileDetailInDto> fileDetailInDtoList;
    private List<FileDtlsInDto> deleteFiles;
    private List<FileDtlsInDto> changeImageTyCode;
}
