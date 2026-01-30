package com.jwt.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 业务 API 控制器
 * 提供 /api 前缀的业务查询接口
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    /**
     * 处理用户查询请求
     * @return 响应实体，返回查询提示信息
     */
    @GetMapping("/query")
    public ResponseEntity<?> query() {
        // 返回查询结果提示
        return ResponseEntity.ok("查询用户...");
    }
}