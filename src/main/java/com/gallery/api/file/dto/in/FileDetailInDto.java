package com.gallery.api.file.dto.in;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileDetailInDto {
    private String fileKey;
    private String trget;
    private String localId;
    private String imageTyCode;
    private String insttAuspcNo;
    private Integer sn;
}
