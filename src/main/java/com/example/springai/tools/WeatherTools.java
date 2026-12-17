package com.example.springai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTools {
    @Tool(description = "获取天气")
    public String getWeather(@ToolParam(description = "城市名称，例如：北京、上海") String city) {
        System.out.println("🛠️ [工具被调用了] 正在查询城市：" + city);

        // 模拟去第三方 API 查询天气，或者去数据库查
        if ("北京".equals(city)) {
            return "北京今天天气晴朗，气温 25 度，微风。";
        } else if ("上海".equals(city)) {
            return "上海今天有小雨，气温 18 度，出门记得带伞。";
        }
        return "抱歉，暂不支持查询该城市的天气。";
    }
}
