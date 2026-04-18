package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class PricingSpecialPriceImportDTO {
    @NotEmpty
    @Valid
    private List<PricingSpecialPriceImportRowDTO> rows;
}

