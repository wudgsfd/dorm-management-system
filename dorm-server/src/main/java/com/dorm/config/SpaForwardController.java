package com.dorm.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 打包为单体 jar 后，前端 history 路由刷新时兜底转发到 index.html。
 * 开发环境由 Vite 处理，不影响 /api 下的接口。
 */
@Controller
public class SpaForwardController {

    @GetMapping({"/", "/{path:[^\\.]*}"})
    public String forward() {
        return "forward:/index.html";
    }
}
