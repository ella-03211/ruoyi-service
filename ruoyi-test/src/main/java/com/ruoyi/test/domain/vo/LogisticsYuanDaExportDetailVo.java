package com.ruoyi.test.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class LogisticsYuanDaExportDetailVo {
    // 包装信息
    @ExcelProperty(value = "箱数", index = 0)
    private Integer boxQuantity;

    @ExcelProperty(value = "起始箱号", index = 1)
    private Integer startBoxNumber;

    @ExcelProperty(value = "结束箱号", index = 2)
    private Integer endBoxNumber;

    // 材积信息（多级表头）
    @ExcelProperty(value = {"材积/每箱（cm）", "长"}, index = 3)
    private Double length;

    @ExcelProperty(value = {" ", "宽"}, index = 4)
    private Double width;

    @ExcelProperty(value = {" ", "高"}, index = 5)
    private Double height;

    // 重量信息
    @ExcelProperty(value = "重量\n(KG)", index = 6)
    private Double weight;
}
