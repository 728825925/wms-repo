package com.yueshu.core.system.service;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.entity.SysColumnConfigDO;

import java.util.List;

public interface SysColumnConfigService {

    void initColumnConfig();

    PageResult<SysColumnConfigDO> listSysColumnConfig(PageQuery<SysColumnConfigDO> query);

    void batchUpdateSysColumnConfig(List<SysColumnConfigDO> sysColumnConfigDOList);
}
