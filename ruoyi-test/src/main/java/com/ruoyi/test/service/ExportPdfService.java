package com.ruoyi.test.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;

import java.util.List;

public interface ExportPdfService {

    void printFnskuLabels(PdfDocument pdfDocument, Document document, List<String> labelPdfVos);
}
