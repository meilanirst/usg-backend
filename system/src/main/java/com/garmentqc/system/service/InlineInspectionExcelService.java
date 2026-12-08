package com.garmentqc.system.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.garmentqc.system.dto.InlineInspectionResponse;
import com.garmentqc.system.dto.InlineInspectionResponse.AccessoryResponse;
import com.garmentqc.system.dto.InlineInspectionResponse.WorkmanshipCommentResponse;
import com.garmentqc.system.model.Accessory;
import com.garmentqc.system.repository.AccessoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InlineInspectionExcelService {

    private final AccessoryRepository accessoryRepository;

    private static final String DARK_GREEN = "C6D7CA";
    private static final String TITLE_GREEN = "A8C8B2";
    private static final String LIGHT_GREEN = "C6D7CA";
    private static final String PALE_GREEN = "EAF1EC";
    private static final String WHITE = "FFFFFF";

    private static final int LAST_COL = 11;

    private static final List<String> STATUS_V = List.of(
            "V", "OK", "PASS", "PASSED", "YES", "Y", "TRUE",
            "CHECKED", "AVAILABLE", "COMPLETE");

    private static final List<String> STATUS_X = List.of(
            "X", "NG", "NOT_OK", "NOT OK", "FAIL", "FAILED", "NO", "N",
            "FALSE", "MISSING", "NOT_AVAILABLE");

    public byte[] generate(InlineInspectionResponse data) throws IOException {

        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Inline QA Inspection");
            Styles s = new Styles(workbook);

            int[] widths = { 8, 20, 14, 14, 14, 14, 8, 20, 14, 14, 14, 14 };
            for (int i = 0; i <= LAST_COL; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }
            sheet.setDefaultRowHeightInPoints(20);

            int row = 0;

            block(sheet, row, row, 0, LAST_COL,
                    "NO. DOC : 005 / BAG / USG / UNG / QA / FORM / PRE & FINAL INSPECTION / 08 / 2018",
                    s.docNo);
            row++;

            block(sheet, row, row, 0, LAST_COL, "PT. UNGARAN SARI GARMENTS", s.company);
            sheet.getRow(row).setHeightInPoints(34);
            row++;

            block(sheet, row, row, 0, LAST_COL, "IN-LINE QA INSPECTION REPORT", s.title);
            sheet.getRow(row).setHeightInPoints(26);
            row++;

            infoRow(sheet, row++, "DATE", value(data.inspectionDate()), s.normal,
                    "BUYER", value(data.buyerName()), s.normal, s);
            String purpose = data.purpose() == null
                    ? "INLINE SEWING"
                    : data.purpose().getLabel();

            infoRow(sheet, row++, "PURPOSE", purpose, s.boldLeft,
                    "STYLE", value(data.styleCode()), s.normal, s);
            infoRow(sheet, row++, "LINE", value(data.lineName()), s.normal,
                    "COLOR", value(data.colorName()), s.normal, s);
            infoRow(sheet, row++, "SPECIAL PROCESS", value(data.specialProcess()), s.normal,
                    "QTY ORDER", value(data.qtyOrder()), s.normal, s);

            block(sheet, row, row, 0, 1, "CONTENT FABRIC", s.label);
            block(sheet, row, row, 2, LAST_COL, value(data.contentFabric()), s.normal);
            row += 2;

            String[] productionNames = { "CUTTING", "LOADING", "SEWING", "TRANSFER", "POLYBAG" };
            Integer[] productionValues = data.productionStatus() == null
                    ? new Integer[] { null, null, null, null, null }
                    : new Integer[] {
                            data.productionStatus().cutting(),
                            data.productionStatus().loading(),
                            data.productionStatus().sewing(),
                            data.productionStatus().transfer(),
                            data.productionStatus().polybag()
                    };

            block(sheet, row, row + 1, 0, 1, "PRODUCTION STATUS", s.bar);
            for (int i = 0; i < productionNames.length; i++) {
                int start = 2 + i * 2;
                block(sheet, row, row, start, start + 1, productionNames[i], s.header);
                block(sheet, row + 1, row + 1, start, start + 1, value(productionValues[i]), s.boldCenter);
            }
            sheet.getRow(row + 1).setHeightInPoints(24);
            row += 3;

            block(sheet, row, row, 0, 0, "ACCESSORIES", s.section);
            row++;

            block(sheet, row, row, 0, 0, "NO", s.header);
            block(sheet, row, row, 1, 4, "ACCESSORY", s.header);
            block(sheet, row, row, 5, 5, "STATUS", s.header);
            block(sheet, row, row, 6, 6, "NO", s.header);
            block(sheet, row, row, 7, 10, "ACCESSORY", s.header);
            block(sheet, row, row, 11, 11, "STATUS", s.header);
            row++;

            List<String[]> accessoryItems = buildAccessoryItems(data.accessories());
            int accessoryRows = Math.max(1, (accessoryItems.size() + 1) / 2);

            for (int i = 0; i < accessoryRows; i++) {
                String[] left = i < accessoryItems.size() ? accessoryItems.get(i) : null;
                int rightIdx = i + accessoryRows;
                String[] right = rightIdx < accessoryItems.size() ? accessoryItems.get(rightIdx) : null;

                block(sheet, row, row, 0, 0, left == null ? "" : String.valueOf(i + 1), s.center);
                block(sheet, row, row, 1, 4, left == null ? "" : left[0], s.normal);
                block(sheet, row, row, 5, 5, left == null ? "" : left[1], s.boldCenter);

                block(sheet, row, row, 6, 6, right == null ? "" : String.valueOf(rightIdx + 1), s.center);
                block(sheet, row, row, 7, 10, right == null ? "" : right[0], s.normal);
                block(sheet, row, row, 11, 11, right == null ? "" : right[1], s.boldCenter);
                row++;
            }
            row++;

            block(sheet, row, row, 0, 0, "MEASUREMENT FORM", s.section);
            row++;

            String[] measurementHeaders = {
                    "NO", "DETAIL MEASUREMENT", "SPC", "GBW", "GAI", "DIFF",
                    "NO", "DETAIL MEASUREMENT", "SPC", "GBW", "GAI", "DIFF"
            };
            for (int c = 0; c <= LAST_COL; c++) {
                block(sheet, row, row, c, c, measurementHeaders[c], s.header);
            }
            row++;

            for (int i = 0; i < 15; i++) {
                for (int c = 0; c <= LAST_COL; c++) {
                    boolean noCol = c == 0 || c == 6;
                    block(sheet, row, row, c, c, "", noCol ? s.center : s.normal);
                }
                row++;
            }
            row++;

            block(sheet, row, row, 0, 0, "WORKMANSHIP COMMENT", s.section);
            row++;

            block(sheet, row, row + 1, 0, 0, "NO", s.header);
            block(sheet, row, row, 1, 4, "COMMENTS", s.header);
            block(sheet, row + 1, row + 1, 1, 1, "AREA", s.header);
            block(sheet, row + 1, row + 1, 2, 4, "DEFECT TYPE", s.header);
            block(sheet, row, row + 1, 5, 5, "QTY", s.header);

            block(sheet, row, row + 1, 6, 6, "NO", s.header);
            block(sheet, row, row, 7, 10, "COMMENTS", s.header);
            block(sheet, row + 1, row + 1, 7, 7, "AREA", s.header);
            block(sheet, row + 1, row + 1, 8, 10, "DEFECT TYPE", s.header);
            block(sheet, row, row + 1, 11, 11, "QTY", s.header);
            row += 2;

            List<WorkmanshipCommentResponse> comments = data.workmanshipComments() == null
                    ? List.of()
                    : data.workmanshipComments();

            int totalDefect = comments.stream()
                    .mapToInt(c -> c.quantity() == null ? 0 : c.quantity())
                    .sum();

            int workmanshipRows = Math.max(10, (comments.size() + 1) / 2);

            for (int i = 0; i < workmanshipRows; i++) {
                WorkmanshipCommentResponse left = i < comments.size() ? comments.get(i) : null;
                int rightIdx = i + workmanshipRows;
                WorkmanshipCommentResponse right = rightIdx < comments.size() ? comments.get(rightIdx) : null;

                block(sheet, row, row, 0, 0, left == null ? "" : String.valueOf(i + 1), s.center);
                block(sheet, row, row, 1, 1, left == null ? "" : value(left.defectAreaName()), s.normal);
                block(sheet, row, row, 2, 4, left == null ? "" : value(left.defectName()), s.normal);
                block(sheet, row, row, 5, 5, left == null ? "" : value(left.quantity()), s.center);

                block(sheet, row, row, 6, 6, right == null ? "" : String.valueOf(rightIdx + 1), s.center);
                block(sheet, row, row, 7, 7, right == null ? "" : value(right.defectAreaName()), s.normal);
                block(sheet, row, row, 8, 10, right == null ? "" : value(right.defectName()), s.normal);
                block(sheet, row, row, 11, 11, right == null ? "" : value(right.quantity()), s.center);
                row++;
            }

            int excelRow = row + 1;

            block(sheet, row, row, 0, 4, "TOTAL QTY INSPECT", s.header);
            block(sheet, row, row, 5, 5, value(data.totalQtyInspect()), s.boldCenter);

            block(sheet, row, row, 6, 9, "TOTAL QTY DEFECT", s.header);
            block(sheet, row, row, 10, 10, String.valueOf(totalDefect), s.boldCenter);

            block(sheet, row, row, 11, 11, "", s.percent);
            sheet.getRow(row).getCell(11)
                    .setCellFormula("IFERROR(K" + excelRow + "/F" + excelRow + ",0)");
            sheet.getRow(row).setHeightInPoints(22);
            row += 2;

            block(sheet, row, row, 0, 0, "CORRECTIVE ACTION PLAN", s.section);
            row++;

            block(sheet, row, row, 0, 0, "NO", s.header);
            block(sheet, row, row, 1, 5, "SEWING / FINISHING", s.header);
            block(sheet, row, row, 6, 6, "NO", s.header);
            block(sheet, row, row, 7, 11, "QC SEWING / FINISHING", s.header);
            row++;

            for (int i = 0; i < 13; i++) {
                block(sheet, row, row, 0, 0, "", s.center);
                block(sheet, row, row, 1, 5, "", s.normal);
                block(sheet, row, row, 6, 6, "", s.center);
                block(sheet, row, row, 7, 11, "", s.normal);
                row++;
            }
            row++;

            block(sheet, row, row + 2, 0, 1, "ADDITIONAL COMMENT", s.label);
            block(sheet, row, row + 2, 2, LAST_COL, value(data.additionalComment()), s.topLeft);
            row += 4;

            block(sheet, row, row, 0, 1, "INSPECTION RESULT", s.signTitle);
            block(sheet, row, row, 2, 3, "INSPECTOR", s.signTitle);
            block(sheet, row, row, 4, 9, "QC DEPT", s.signTitle);
            block(sheet, row, row, 10, 11, "SEWING / FINISHING DEPT", s.signTitle);
            sheet.getRow(row).setHeightInPoints(28);
            row++;

            String result = value(data.inspectionResult());
            CellStyle resultStyle;
            if ("REJECT".equalsIgnoreCase(result)) {
                resultStyle = s.reject;
            } else if ("PASS".equalsIgnoreCase(result)) {
                resultStyle = s.release;
            } else {
                resultStyle = s.boldCenter;
            }

            block(sheet, row, row + 1, 0, 1, result, resultStyle);

            String inspector = value(data.inspector());
            block(sheet, row, row + 1, 2, 3, inspector.isEmpty() ? "" : "( " + inspector + " )", s.signName);

            block(sheet, row, row, 4, 5, "QA 100% CHECK", s.signTitle);
            block(sheet, row, row, 6, 7, "SPV QA", s.signTitle);
            block(sheet, row, row, 8, 9, "QA DEPT", s.signTitle);
            block(sheet, row, row, 10, 10, "SPV", s.signTitle);
            block(sheet, row, row, 11, 11, "CHIEF SPV", s.signTitle);
            row++;

            block(sheet, row, row, 4, 5, "", s.normal);
            block(sheet, row, row, 6, 7, "", s.normal);
            block(sheet, row, row, 8, 9, "", s.normal);
            block(sheet, row, row, 10, 10, "", s.normal);
            block(sheet, row, row, 11, 11, "", s.normal);
            sheet.getRow(row).setHeightInPoints(60);

            sheet.setFitToPage(true);
            sheet.setHorizontallyCenter(true);
            PrintSetup printSetup = sheet.getPrintSetup();
            printSetup.setPaperSize(PrintSetup.A4_PAPERSIZE);
            printSetup.setLandscape(false);
            printSetup.setFitWidth((short) 1);
            printSetup.setFitHeight((short) 0);
            sheet.setAutobreaks(true);
            sheet.setMargin(Sheet.LeftMargin, 0.4);
            sheet.setMargin(Sheet.RightMargin, 0.4);
            sheet.setMargin(Sheet.TopMargin, 0.5);
            sheet.setMargin(Sheet.BottomMargin, 0.5);

            workbook.write(output);
            return output.toByteArray();
        }
    }

    private List<String[]> buildAccessoryItems(List<AccessoryResponse> selectedList) {
        List<AccessoryResponse> selectedAccessories = selectedList == null ? List.of() : selectedList;

        Map<String, AccessoryResponse> selectedById = new HashMap<>();
        for (AccessoryResponse item : selectedAccessories) {
            if (item != null && item.accessoryId() != null) {
                selectedById.put(value(item.accessoryId()), item);
            }
        }

        List<String[]> result = new ArrayList<>();
        Set<String> processedIds = new HashSet<>();

        List<Accessory> masterAccessories = accessoryRepository
                .findByActiveTrueOrderByCategoryAscSortOrderAscNameAsc();

        for (Accessory master : masterAccessories) {
            String id = value(master.getId());
            AccessoryResponse selected = selectedById.get(id);

            result.add(new String[] {
                    value(master.getName()),
                    statusText(selected == null ? null : selected.status())
            });
            processedIds.add(id);
        }

        for (AccessoryResponse selected : selectedAccessories) {
            if (selected == null) {
                continue;
            }
            if (selected.accessoryId() != null
                    && processedIds.contains(value(selected.accessoryId()))) {
                continue;
            }
            result.add(new String[] {
                    value(selected.accessoryName()),
                    statusText(selected.status())
            });
        }

        return result;
    }

    private String statusText(Object status) {
        String text = value(status).trim();
        String key = text.toUpperCase();

        if (STATUS_V.contains(key)) {
            return "V";
        }
        if (STATUS_X.contains(key)) {
            return "X";
        }
        return text;
    }

    private void infoRow(Sheet sheet, int row,
            String label1, String value1, CellStyle valueStyle1,
            String label2, String value2, CellStyle valueStyle2,
            Styles s) {

        block(sheet, row, row, 0, 1, label1, s.label);
        block(sheet, row, row, 2, 5, value1, valueStyle1);
        block(sheet, row, row, 6, 7, label2, s.label);
        block(sheet, row, row, 8, 11, value2, valueStyle2);
    }

    private void block(Sheet sheet, int firstRow, int lastRow,
            int firstCol, int lastCol, String text, CellStyle style) {

        if (firstRow != lastRow || firstCol != lastCol) {
            sheet.addMergedRegion(new CellRangeAddress(firstRow, lastRow, firstCol, lastCol));
        }

        for (int r = firstRow; r <= lastRow; r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                row = sheet.createRow(r);
            }
            for (int c = firstCol; c <= lastCol; c++) {
                Cell cell = row.createCell(c);
                cell.setCellStyle(style);
                if (r == firstRow && c == firstCol) {
                    cell.setCellValue(text == null ? "" : text);
                }
            }
        }
    }

    private String value(Object value) {
        return value == null ? "" : value.toString();
    }

    private static class Styles {
        final XSSFCellStyle docNo, company, title, bar, section, header, label;
        final XSSFCellStyle normal, boldLeft, topLeft, center, boldCenter, percent;
        final XSSFCellStyle signTitle, signName, release, reject;

        Styles(XSSFWorkbook wb) {
            docNo = make(wb, null, true, 8, HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false, null);
            company = make(wb, null, true, 20, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, false, null);
            title = make(wb, TITLE_GREEN, true, 15, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);

            bar = make(wb, DARK_GREEN, true, 10, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);

            section = make(wb, null, true, 10, HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false, null);
            section.setWrapText(false);

            header = make(wb, LIGHT_GREEN, true, 9, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);
            label = make(wb, PALE_GREEN, true, 9, HorizontalAlignment.LEFT, VerticalAlignment.CENTER, true, null);

            normal = make(wb, WHITE, false, 9, HorizontalAlignment.LEFT, VerticalAlignment.CENTER, true, null);
            boldLeft = make(wb, WHITE, true, 9, HorizontalAlignment.LEFT, VerticalAlignment.CENTER, true, null);
            topLeft = make(wb, WHITE, false, 9, HorizontalAlignment.LEFT, VerticalAlignment.CENTER, true, null);
            center = make(wb, WHITE, false, 9, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);
            boldCenter = make(wb, WHITE, true, 10, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);
            percent = make(wb, WHITE, true, 10, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);
            percent.setDataFormat(wb.createDataFormat().getFormat("0.00%"));

            signTitle = make(wb, PALE_GREEN, true, 9, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);
            signName = make(wb, WHITE, false, 9, HorizontalAlignment.CENTER, VerticalAlignment.BOTTOM, true, null);

            release = make(wb, "D9EAD3", true, 22, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);
            reject = make(wb, "F4CCCC", true, 22, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true, null);
        }

        private static XSSFCellStyle make(XSSFWorkbook wb, String fillHex, boolean bold, int size,
                HorizontalAlignment h, VerticalAlignment v, boolean border, String fontHex) {

            XSSFCellStyle style = wb.createCellStyle();

            XSSFFont font = wb.createFont();
            font.setFontName("Arial");
            font.setFontHeightInPoints((short) size);
            font.setBold(bold);
            if (fontHex != null) {
                font.setColor(color(fontHex));
            }
            style.setFont(font);

            style.setAlignment(h);
            style.setVerticalAlignment(v);
            style.setWrapText(true);

            if (fillHex != null) {
                style.setFillForegroundColor(color(fillHex));
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }

            if (border) {
                style.setBorderTop(BorderStyle.THIN);
                style.setBorderBottom(BorderStyle.THIN);
                style.setBorderLeft(BorderStyle.THIN);
                style.setBorderRight(BorderStyle.THIN);
            }

            return style;
        }

        private static XSSFColor color(String hex) {
            return new XSSFColor(java.awt.Color.decode("#" + hex), new DefaultIndexedColorMap());
        }
    }
}