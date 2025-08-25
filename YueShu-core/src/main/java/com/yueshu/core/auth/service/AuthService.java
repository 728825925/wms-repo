package com.yueshu.core.auth.service;

import com.yueshu.system.dto.LoginDTO;
import com.yueshu.system.vo.TokenVO;

public interface AuthService {
    TokenVO login(LoginDTO loginDTO);
}
