package com.gallery.api.prdct.dto.in;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsttAuspcChangeInDto {
    private String insttAuspcNo;
    private Integer sn;
    private InsttAuspcInDto changedFields;
}
