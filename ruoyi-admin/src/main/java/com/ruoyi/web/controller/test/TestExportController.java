package com.ruoyi.web.controller.test;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.test.service.ExportPdfService;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 参数配置 信息操作处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/test")
@Validated
@RequiredArgsConstructor
public class TestExportController extends BaseController {

    private final ExportPdfService exportPdfService;

    @GetMapping("/fnsku")
    public ResponseEntity<ByteArrayResource> generateFnskuLabel() {
        try {
            // 1. 准备数据（实际应从服务层获取）

            List<String> fnsku= List.of("X00123456789","X001234333","X0012342222","X001234656","X0012343000","X001234565");

            // 2. 生成PDF
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document document = new Document(pdfDocument);

            // 调用标签生成方法
            exportPdfService.printFnskuLabels(pdfDocument, document, fnsku);

            document.close();

            // 3. 准备下载响应
            byte[] pdfBytes = outputStream.toByteArray();
            ByteArrayResource resource = new ByteArrayResource(pdfBytes);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=fnsku_label.pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(pdfBytes.length)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (Exception e) {
            logger.error("报错："+e.getMessage());
            throw new RuntimeException("生成标签失败+e", e);
        }
    }

}
