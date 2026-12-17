package com.example.springai.dto;

// 定义 AI 返回的数据结构
public record IdCardInfo(
        String name,            // 姓名
        String gender,          // 性别
        String ethnicity,       // 民族
        String birthDate,       // 出生日期
        String address,         // 住址
        String idNumber,        // 公民身份号码
        String issuingAuthority // 签发机关
) {}