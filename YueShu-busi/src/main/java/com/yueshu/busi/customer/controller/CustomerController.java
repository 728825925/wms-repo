package com.yueshu.busi.customer.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.customer.domain.dto.CustomerCreateDTO;
import com.yueshu.busi.customer.domain.dto.CustomerUpdateDTO;
import com.yueshu.busi.customer.domain.entity.CustomerDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/customer")
public class CustomerController extends BaseController<CustomerDO, CustomerCreateDTO, CustomerUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "customer";
    }

    @Override
    public List<SFunction<CustomerDO, ?>> uniqueField() {
        return List.of(CustomerDO::getContactPhone);
    }
}
