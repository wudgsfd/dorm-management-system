package com.dorm.controller;

import com.dorm.common.BusinessException;
import com.dorm.common.R;
import com.dorm.common.SecurityUtils;
import com.dorm.dto.LoginDTO;
import com.dorm.entity.SysUser;
import com.dorm.security.JwtUtils;
import com.dorm.security.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public R<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        SysUser user = loginUser.getUser();
        String token = jwtUtils.createToken(user.getId(), user.getUsername(), user.getRoleCode());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        SysUser safe = new SysUser();
        safe.setId(user.getId());
        safe.setUsername(user.getUsername());
        safe.setRealName(user.getRealName());
        safe.setPhone(user.getPhone());
        safe.setRoleCode(user.getRoleCode());
        data.put("user", safe);
        return R.ok(data);
    }

    @GetMapping("/info")
    public R<Map<String, Object>> info() {
        LoginUser loginUser = SecurityUtils.getCurrentUser();
        if (loginUser == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        SysUser user = loginUser.getUser();
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("roleCode", user.getRoleCode());
        data.put("permissions", loginUser.getAuthorities());
        return R.ok(data);
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok();
    }
}
