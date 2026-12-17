package com.example.springai.controller;

import com.example.springai.tools.GetChatHistoryTools;
import com.example.springai.tools.TimeTools;
import com.example.springai.tools.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
//工具调用
//查订单：用户问“我上周买的鞋子发货没？” -> AI 提取时间、商品，调用 queryOrder(userId, time) 查 MySQL，回答“您的鞋子已发货，单号是...”。
//
//查考勤/请假：用户问“我这个月还剩几天年假？” -> AI 调用 getLeaveBalance(userId) 查 HR 系统。
//
//智能 BI 报表：老板问“这个季度华东区的销售额是多少？” -> AI 调用 getSalesData(region, quarter) 查数据仓库。


//public class WeatherController {
//    @Autowired
//    @Qualifier("toolchainClient")  //指定工具那个
//    ChatClient chatClient;
//
//    @GetMapping("getWeather")
//    public String getWeather(@RequestParam String city){
//        return chatClient.prompt()
//                .user(city)
//                .call()
//                .content();
//    }
//}

public class ToolsController {
    private final ChatClient chatClient1;
    private final ChatClient chatClient2;

    public ToolsController(ChatClient.Builder builder, WeatherTools weatherTools, TimeTools timeTools, GetChatHistoryTools getChatHistoryTools) {

        this.chatClient1 = builder
                .defaultTools(weatherTools,timeTools)
                .build();
        this.chatClient2 = builder
                .defaultTools(getChatHistoryTools)
                .build();
    }

    //现在几点了？顺便帮我查下北京的天气
    @GetMapping("/getWeather")
    public String getWeather(@RequestParam String message){
        return chatClient1.prompt()
                .user(message   )
                .call()
                .content();
    }
    //“帮我查一下会话 1234 最近聊了什么，总结一下。”
    @GetMapping("/getChatHistory")
    public String getChatHistory(@RequestParam Long conversationId){
        return chatClient2.prompt()
                .system("你是一个专业的聊天记录分析助手。请根据工具查询到的历史记录，客观地总结用户最近在聊什么话题。不要推荐任何商品，直接给出总结即可。")
                .user("请帮我查询一下会话 ID 为 " + conversationId + " 的最近聊天记录，并总结。")
                .call()
                .content();
    }
}

