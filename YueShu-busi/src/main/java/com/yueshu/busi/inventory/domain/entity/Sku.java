package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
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
@TableName("busi_pms_sku")
public class Sku extends BaseDO<Sku> {

    @TableField("product_id")
    @Meta(label = "商品(SPU)", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long productId;

    @TableField("sku_code")
    @Meta(label = "SKU编码", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String skuCode;

    @TableField("bar_code")
    @Meta(label = "条形码", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private String barCode;

    @TableField("specs")
    @Meta(label = "规格JSON", visible = true, isAddForm = true, isEditForm = true)
    private String specs;

    @TableField("stock_quantity")
    @Meta(label = "库存数量", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Integer stockQuantity;

    @TableField("sale_price")
    @Meta(label = "售价", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private BigDecimal salePrice;

    @TableField("cost_price")
    @Meta(label = "成本价", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private BigDecimal costPrice;

    @TableField("base_unit")
    @Meta(label = "基础单位", visible = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String baseUnit;

    @TableField("unit_weight")
    @Meta(label = "单件重量(kg)", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private BigDecimal unitWeight;

    @TableField("unit_volume")
    @Meta(label = "单件体积(m³)", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private BigDecimal unitVolume;

    @TableField("main_file_record_id")
    @Meta(label = "主图文件ID")
    private Long mainFileRecordId;

    @TableField("main_image_url")
    @Meta(label = "主图路径")
    private String mainImageUrl;
}
