package com.ruoyi.test.handler;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

public class SmartHeaderMergeHandler implements SheetWriteHandler {

    @Override
    public void afterSheetCreate(WriteWorkbookHolder workbookHolder,
                                 WriteSheetHolder sheetHolder) {
        Sheet sheet = sheetHolder.getSheet();
        Workbook workbook = workbookHolder.getWorkbook();
        int headerRow1 = 23; // 第一行表头
        int headerRow2 = 24; // 第二行表头

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName("微软雅黑");
        font.setFontHeightInPoints((short)12);
        font.setBold(true);
        headerStyle.setFont(font);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setWrapText(true);

        // 获取表头行
        Row row23 = getOrCreateRow(sheet, headerRow1);
        Row row24 = getOrCreateRow(sheet, headerRow2);

        // 1. 处理箱号范围特殊合并（BC列）
        handleBoxNumberRangeHeader(sheet, row23, row24, headerStyle);

        // 2. 自动处理其他表头
        for (int col = 0; col < row23.getLastCellNum(); col++) {
            Cell cell = row23.getCell(col);
            if (cell == null) continue;

            String headerValue = cell.getStringCellValue();

            // 跳过已处理的箱号范围列
            if (col == 1 || col == 2) continue;

            // 处理材积多级表头（不合并23-24行）
            if (headerValue.contains("材积/每箱（cm）")) {
                // 父表头已经由EasyExcel自动创建
                continue;
            }

            // 其他表头合并23-24行
            sheet.addMergedRegion(new CellRangeAddress(
                    headerRow1, headerRow2, col, col
            ));
        }

        // 3. 应用样式
        applyHeaderStyles(row23, row24, headerStyle);
    }

    private void handleBoxNumberRangeHeader(Sheet sheet, Row row23, Row row24, CellStyle style) {
        // 合并BC列表头
        sheet.addMergedRegion(new CellRangeAddress(23, 23, 1, 2));

        // 设置合并后的表头值
        Cell boxRangeHeader = getOrCreateCell(row23, 1);
        boxRangeHeader.setCellValue("箱号范围 (第X箱-第X箱)");
        boxRangeHeader.setCellStyle(style);

        // 清空24行的BC列显示
        getOrCreateCell(row24, 1).setCellValue("");
        getOrCreateCell(row24, 2).setCellValue("");
    }

    private void applyHeaderStyles(Row row23, Row row24, CellStyle style) {
        // 应用样式到23行
        for (Cell cell : row23) {
            cell.setCellStyle(style);
        }

        // 应用样式到24行（除材积子表头外）
        for (int i = 0; i < row24.getLastCellNum(); i++) {
            if (i < 3 || i > 5) { // 排除材积子表头列
                Cell cell = row24.getCell(i);
                if (cell != null) cell.setCellStyle(style);
            }
        }
    }

    private Row getOrCreateRow(Sheet sheet, int rowNum) {
        return sheet.getRow(rowNum) != null ?
                sheet.getRow(rowNum) : sheet.createRow(rowNum);
    }

    private Cell getOrCreateCell(Row row, int col) {
        return row.getCell(col) != null ?
                row.getCell(col) : row.createCell(col);
    }
}