package com.ruoyi.test.service.impl;

import com.alibaba.excel.util.StringUtils;
import com.itextpdf.barcodes.Barcode128;
import com.itextpdf.io.exceptions.IOException;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.xobject.PdfFormXObject;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.layout.LayoutPosition;
import com.itextpdf.layout.properties.*;
import com.ruoyi.test.service.ExportPdfService;
import org.springframework.stereotype.Service;
import com.itextpdf.layout.properties.Property;

import java.util.List;

@Service
public class ExportPdfServiceImpl implements ExportPdfService {

    @Override
    public void printFnskuLabels(PdfDocument pdfDocument, Document document, List<String> labelPdfVos) {
        // 1. 页面设置
        document.setMargins(0, 0, 0, 0);
        float labelWidthPt = 50 * 2.83465f;  // 50mm → 141.73pt
        float labelHeightPt = 30 * 2.83465f; // 30mm → 85.04pt
        PageSize labelPageSize = new PageSize(labelWidthPt, labelHeightPt);
        pdfDocument.setDefaultPageSize(labelPageSize);

        PdfFont timesNewRomanBold;
        try {
            timesNewRomanBold = PdfFontFactory.createFont(StandardFonts.TIMES_BOLD);
        } catch (Exception e) {
            throw new RuntimeException("无法加载 Times New Roman Bold 字体", e);
        }

        // 2. 处理每个标签
        for (int i = 0; i < labelPdfVos.size(); i++) {
            String fnsku = labelPdfVos.get(i);
            if (StringUtils.isBlank(fnsku)) continue;

            // 3. 主容器（相对定位）
            Div labelDiv = new Div()
                    .setWidth(labelWidthPt)
                    .setHeight(labelHeightPt)
                    .setPadding(0)
                    .setMargin(0);
            labelDiv.setProperty(Property.POSITION, LayoutPosition.RELATIVE);

            // 4. 条形码容器（绝对定位，占50%高度）
            Div barcodeContainer = new Div()
                    .setWidth(labelWidthPt)
                    .setHeight(labelHeightPt * 0.3f)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setPadding(0)
                    .setMargin(0);
            barcodeContainer.setProperty(Property.POSITION, LayoutPosition.ABSOLUTE);
            barcodeContainer.setProperty(Property.TOP, 6);
            barcodeContainer.setProperty(Property.LEFT, 0);

            // 5. 创建条形码（宽80%，高30%）
            Barcode128 code128 = new Barcode128(pdfDocument);
            code128.setCode(fnsku);
            code128.setCodeSet(Barcode128.Barcode128CodeSet.B);
            code128.setBarHeight(labelHeightPt * 0.3f);
            code128.setTextAlignment(Barcode128.ALIGN_CENTER);
            code128.setFont(null);

            Image barcodeImage = new Image(
                    code128.createFormXObject(ColorConstants.BLACK, ColorConstants.BLACK, pdfDocument)
            ).setWidth(UnitValue.createPointValue(labelWidthPt * 0.8f))
                    .setHorizontalAlignment(HorizontalAlignment.CENTER);

            barcodeContainer.add(new Paragraph()
                    .add(barcodeImage)
                    .setMargin(0)
                    .setPadding(0));

            // 6. 文本容器（绝对定位，占40%高度）
            Div textContainer = new Div()
                    .setWidth(labelWidthPt)
                    .setHeight(labelHeightPt * 0.6f)
                    .setPadding(0)
                    .setMargin(0);
            textContainer.setProperty(Property.POSITION, LayoutPosition.ABSOLUTE);
            textContainer.setProperty(Property.TOP, labelHeightPt * 0.38f);
//            textContainer.setProperty(Property.TOP, labelHeightPt * 0.4f);
            textContainer.setProperty(Property.LEFT,0);
            textContainer.setProperty(Property.RIGHT,0);


            // 7. 文本表格布局
            Table textTable = new Table(UnitValue.createPercentArray(new float[]{1}))
                    .setWidth(UnitValue.createPercentValue(100));

            // fnsku
            textTable.addCell(new Cell()
                    .add(new Paragraph(fnsku)
                            .setFontSize(10)
                            .setFont(timesNewRomanBold)  // 使用 Times New Roman Bold
                            .setMargin(0)
                            .setMarginBottom(5)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBorder(Border.NO_BORDER)
                    .setPadding(0));

            // 第二行：NEW（左对齐）
//            textTable.addCell(new Cell()
//                    .add(new Paragraph("lukar Poul...7 x 13 Inch")
//                            .setFontSize(5)
//                            .setBold()
//                            .setMarginLeft(14)
//                            .setTextAlignment(TextAlignment.LEFT))
//                            .setBorder(Border.NO_BORDER)
//                            .setPadding(0));

            textTable.addCell(new Cell()
                    .add(new Paragraph("New")
                            .setFontSize(10)
                            .setFont(timesNewRomanBold)  // 使用 Times New Roman Bold
                            .setMarginLeft(14)
                            .setTextAlignment(TextAlignment.LEFT))
                    .setBorder(Border.NO_BORDER)
                    .setPadding(0));

            // 第三行：Made In China（右对齐）
            textTable.addCell(new Cell()
                    .add(new Paragraph("Made In China")
                            .setFontSize(10)
                            .setFont(timesNewRomanBold)  // 使用 Times New Roman Bold
                            .setMarginRight(14)
                            .setTextAlignment(TextAlignment.RIGHT))
                    .setBorder(Border.NO_BORDER)
                    .setPadding(0));

            textContainer.add(textTable);

            // 8. 组装标签
            labelDiv.add(barcodeContainer);
            labelDiv.add(textContainer);

            // 9. 添加到文档（非首个标签时分页）
            if (i > 0) {
                document.add(new AreaBreak(AreaBreakType.NEXT_PAGE));
            }
            document.add(labelDiv);
        }
    }

//    public void printFnskuLabels(PdfDocument pdfDocument, Document document, List<String> labelPdfVos) {
//        // 1. 页面设置
//        document.setMargins(0, 0, 0, 0);
//        float labelWidthPt = 50 * 2.83465f;  // 50mm → 141.73pt
//        float labelHeightPt = 30 * 2.83465f; // 30mm → 85.04pt
//        PageSize labelPageSize = new PageSize(labelWidthPt, labelHeightPt);
//        pdfDocument.setDefaultPageSize(labelPageSize);
//
//        // 2. 处理每个标签
//        for (int i = 0; i < labelPdfVos.size(); i++) {
//            String fnsku = labelPdfVos.get(i);
//            if (StringUtils.isBlank(fnsku)) continue;
//
//            // 3. 主容器（相对定位）
//            Div labelDiv = new Div()
//                    .setWidth(labelWidthPt)
//                    .setHeight(labelHeightPt)
//                    .setPadding(0)
//                    .setMargin(0);
//            labelDiv.setProperty(Property.POSITION, LayoutPosition.RELATIVE);
//
//            // 4. 条形码容器（绝对定位，占50%高度）
//            Div barcodeContainer = new Div()
//                    .setWidth(labelWidthPt)
//                    .setHeight(labelHeightPt * 0.3f)
////                    .setHeight(labelHeightPt * 0.5f)
//                    .setTextAlignment(TextAlignment.CENTER)
//                    .setPadding(0)
//                    .setMargin(0);
//            barcodeContainer.setProperty(Property.POSITION, LayoutPosition.ABSOLUTE);
//            barcodeContainer.setProperty(Property.TOP, 6);
//            barcodeContainer.setProperty(Property.LEFT, 0);
//
//            // 5. 创建条形码（宽80%，高30%）
//            Barcode128 code128 = new Barcode128(pdfDocument);
//            code128.setCode(fnsku);
//            code128.setCodeSet(Barcode128.Barcode128CodeSet.B);
//            code128.setBarHeight(labelHeightPt * 0.3f);
////            code128.setBaseline(10f);
//            code128.setTextAlignment(Barcode128.ALIGN_CENTER);
//            code128.setFont(null);
////            code128.setSize(10f)
////            Barcode128 code128 = new Barcode128(pdfDocument);
////            code128.setCode(fnsku);
////            code128.setCodeSet(Barcode128.Barcode128CodeSet.B);
////            code128.setBarHeight(labelHeightPt * 0.25f);
////            code128.setBaseline(10f);
////            code128.setTextAlignment(Barcode128.ALIGN_CENTER);
////            code128.setSize(10f);
//
//            Image barcodeImage = new Image(
//                    code128.createFormXObject(ColorConstants.BLACK, ColorConstants.BLACK, pdfDocument)
//            ).setWidth(UnitValue.createPointValue(labelWidthPt * 0.8f))
//                    .setHorizontalAlignment(HorizontalAlignment.CENTER);
//
//            barcodeContainer.add(new Paragraph()
//                    .add(barcodeImage)
//                    .setMargin(0)
//                    .setPadding(0));
//
//            // 6. 文本容器（绝对定位，占40%高度）
//            Div textContainer = new Div()
//                    .setWidth(labelWidthPt)
//                    .setHeight(labelHeightPt * 0.6f)
////                    .setHeight(labelHeightPt * 0.4f)
//                    .setPadding(0)
//                    .setMargin(0);
//            textContainer.setProperty(Property.POSITION, LayoutPosition.ABSOLUTE);
//            textContainer.setProperty(Property.TOP, labelHeightPt * 0.35f);
////            textContainer.setProperty(Property.TOP, labelHeightPt * 0.4f);
//            textContainer.setProperty(Property.LEFT,0);
//            textContainer.setProperty(Property.RIGHT,0);
//
//            // 7. 文本表格布局
//            Table textTable = new Table(UnitValue.createPercentArray(new float[]{1}))
//                    .setWidth(UnitValue.createPercentValue(100));
//
//             // fnsku
//            textTable.addCell(new Cell()
//                    .add(new Paragraph(fnsku)
//                            .setFontSize(10)
//                            .setBold()
//                            .setMargin(0)
//                            .setMarginBottom(6)
//                            .setTextAlignment(TextAlignment.CENTER))
//                    .setBorder(Border.NO_BORDER)
//                    .setPadding(0));
//
//            // 第二行：NEW（左对齐）
////            textTable.addCell(new Cell()
////                    .add(new Paragraph("lukar Poul...7 x 13 Inch")
////                            .setFontSize(5)
////                            .setBold()
////                            .setMarginLeft(14)
////                            .setTextAlignment(TextAlignment.LEFT))
////                            .setBorder(Border.NO_BORDER)
////                            .setPadding(0));
//
//            textTable.addCell(new Cell()
//                    .add(new Paragraph("NEW")
//                            .setFontSize(10)
//                            .setBold()
//                            .setMarginLeft(14)
//                            .setTextAlignment(TextAlignment.LEFT))
//                            .setBorder(Border.NO_BORDER)
//                            .setPadding(0));
//
//            // 第三行：Made In China（右对齐）
//            textTable.addCell(new Cell()
//                    .add(new Paragraph("Made In China")
//                            .setFontSize(10)
//                            .setBold()
//                            .setMarginRight(14)
//                            .setTextAlignment(TextAlignment.RIGHT))
//                    .setBorder(Border.NO_BORDER)
//                    .setPadding(0));
//
//            textContainer.add(textTable);
//
//            // 8. 组装标签
//            labelDiv.add(barcodeContainer);
//            labelDiv.add(textContainer);
//
//            // 9. 添加到文档（非首个标签时分页）
//            if (i > 0) {
//                document.add(new AreaBreak(AreaBreakType.NEXT_PAGE));
//            }
//            document.add(labelDiv);
//        }
//    }

}
