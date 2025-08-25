package com.yueshu.system.dto.convert;

import com.yueshu.system.dto.SysUserDTO;
import com.yueshu.system.entity.SysUserDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserConverter {
    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

    // 方法声明（不需要实现）
    SysUserDTO toDTO(SysUserDO userDO);

    SysUserDO fromDTO(SysUserDTO userDTO);
}
