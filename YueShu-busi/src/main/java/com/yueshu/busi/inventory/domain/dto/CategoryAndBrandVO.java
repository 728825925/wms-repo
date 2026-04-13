package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.inventory.domain.entity.BrandDO;
import com.yueshu.busi.inventory.domain.entity.CategoryDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CategoryAndBrandVO {
    private List<CategoryDO> category;
    private List<BrandDO> brand;
}
