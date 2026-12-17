package com.example.springai.dto;

import java.util.List;

public record Invoice(
        String invoiceCode,      // 发票代码
        String invoiceNumber,    // 发票号码
        String date,             // 开票日期
        String buyerName,        // 购买方名称
        String buyerTaxId,       // 购买方纳税人识别号
        String sellerName,       // 销售方名称
        String sellerTaxId,      // 销售方纳税人识别号
        double totalAmount,      // 价税合计金额
        List<InvoiceItem> items  // 发票明细列表
) {
    // 嵌套的明细类
    public record InvoiceItem(
            String name,         // 货物或应税劳务名称
            double quantity,     // 数量
            double price,        // 单价
            double amount        // 金额
    ) {}
}