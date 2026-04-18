package com.yueshu.busi.customer.domain.dto;

import com.yueshu.busi.customer.enumclass.CustomerLevel;
import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.customer.enumclass.StoreType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerUpdateDTO {
    @NotNull
    private Long id;
    @NotBlank
    private String shopName;
    @NotNull
    private StoreType storeType;
    private CustomerLevel customerLevel;
    private SettlementType settlementType;
    private BigDecimal areaSize;
    @NotBlank
    private String contactPerson;
    @NotBlank
    private String contactPhone;
    private String provinceCode;
    private String provinceName;
    private String cityCode;
    private String cityName;
    private String districtCode;
    private String districtName;
    @NotBlank
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String businessLicenseNo;
}
