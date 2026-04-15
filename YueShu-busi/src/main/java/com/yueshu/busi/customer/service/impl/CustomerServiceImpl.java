package com.yueshu.busi.customer.service.impl;

import com.yueshu.busi.customer.domain.entity.CustomerDO;
import com.yueshu.busi.customer.mapper.CustomerMapper;
import com.yueshu.busi.customer.service.CustomerService;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl extends BaseServiceImpl<CustomerMapper, CustomerDO> implements CustomerService {
}
