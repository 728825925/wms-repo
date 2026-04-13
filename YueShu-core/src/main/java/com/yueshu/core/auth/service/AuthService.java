package com.yueshu.core.auth.service;

import com.yueshu.core.system.domain.dto.LoginDTO;
import com.yueshu.core.system.domain.vo.TokenVO;

public interface AuthService {
    TokenVO login(LoginDTO loginDTO);
}
