package com.yueshu.busi.customer.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.busi.customer.enumclass.CustomerLevel;
import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.customer.enumclass.StoreType;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.annotation.MetaTypeConstants;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_customer")
public class CustomerDO extends BaseDO<CustomerDO> {

    @TableField("shop_name")
    @Meta(label = "店铺名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String shopName;

    @TableField("store_type")
    @Meta(label = "店铺类型", dictCode = "store_type", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private StoreType storeType;

    @TableField("customer_level")
    @Meta(label = "客户等级", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private CustomerLevel customerLevel;

    @TableField("settlement_type")
    @Meta(label = "结算方式", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private SettlementType settlementType;

    @TableField("area_size")
    @Meta(label = "占地面积(㎡)", visible = true, isAddForm = true, isEditForm = true)
    private BigDecimal areaSize;

    @TableField("contact_person")
    @Meta(label = "联系人", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private String contactPerson;

    @TableField("contact_phone")
    @Meta(label = "联系电话", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private String contactPhone;

    @TableField("province_code")
    @Meta(label = "省编码")
    private String provinceCode;

    @TableField("province_name")
    @Meta(label = "省名称", visible = true)
    private String provinceName;

    @TableField("city_code")
    @Meta(label = "市编码")
    private String cityCode;

    @TableField("city_name")
    @Meta(label = "市名称", visible = true)
    private String cityName;

    @TableField("district_code")
    @Meta(label = "区县编码", type = MetaTypeConstants.CASCADER_ADDRESS, isSearchCondition = true, isAddForm = true, isEditForm = true, addRequired = true, editRequired = true)
    private String districtCode;

    @TableField("district_name")
    @Meta(label = "区县名称", visible = true)
    private String districtName;

    @TableField("address")
    @Meta(label = "地址", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String address;

    @TableField("longitude")
    @Meta(label = "经度", visible = true)
    private BigDecimal longitude;

    @TableField("latitude")
    @Meta(label = "纬度", visible = true)
    private BigDecimal latitude;

    @TableField("business_license_no")
    @Meta(label = "营业执照号", visible = true, isAddForm = true, isEditForm = true)
    private String businessLicenseNo;
}
