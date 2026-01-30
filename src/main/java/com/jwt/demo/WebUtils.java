package com.jwt.demo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@Component
public class WebUtils {
    // JSON 序列化/反序列化工具实例
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 向 Http 响应中输出统一格式的错误 JSON 数据
     * @param response HttpServletResponse 响应对象
     * @param error 错误提示信息
     * @throws IOException IO 流操作异常
     * @throws JsonProcessingException JSON 序列化异常
     */
    public static void out(HttpServletResponse response, String error) throws IOException, JsonProcessingException {
        // 设置响应内容类型为 JSON，编码为 UTF-8（防止中文乱码）
        response.setContentType("application/json;charset=utf-8");
        // 构建错误响应数据并写入响应流
        response.getWriter().print(objectMapper.writeValueAsString(Map.of("code", -1, "error", error)));
    }
}
