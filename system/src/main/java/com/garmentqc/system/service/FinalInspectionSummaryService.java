package com.garmentqc.system.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.garmentqc.system.enums.DefectSeverity;
import com.garmentqc.system.enums.FinalInspectionResult;
import com.garmentqc.system.model.FinalInspection;
import com.garmentqc.system.model.FinalInspectionDefect;
import com.garmentqc.system.model.FinalInspectionStyle;
import com.garmentqc.system.model.FinalInspectionStyleColor;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FinalInspectionSummaryService {

    private static final String FONT_NAME = "Arial";

    private static final String REPORT_TITLE = "SUMMARY 1ST FINAL INSPECTION QA BUYER/FCA DRESS BLOUSE 2";

    private static final DateTimeFormatter PERIOD_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);
    private static final int COLUMN_COUNT = 18;

    private static final int COL_STYLE = 2;
    private static final int COL_PO = 3;
    private static final int COL_COLOR = 4;
    private static final int COL_RELEASE = 10;
    private static final int COL_REJECT = 11;
    private static final int COL_DEFECT_AREA = 15;
    private static final int COL_DEFECT_TYPE = 16;
    private static final int COL_DEFECT_QTY = 17;

    private static final int HEADER_ROW_1 = 2;
    private static final int HEADER_ROW_2 = 3;
    private static final int FIRST_DATA_ROW = 4;

    private static final int[][] BUYER_COLORS = {
            { 252, 228, 214 },
            { 189, 238, 232 },
            { 197, 224, 179 },
            { 255, 242, 204 },
            { 217, 210, 233 },
            { 221, 235, 247 }
    };

    private static final XSSFColor BORDER_COLOR = rgb(140, 140, 140);

    public byte[] generateReportExcel(
            List<FinalInspection> inspections,
            LocalDate startDate,
            LocalDate endDate) throws IOException {

        try (Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            workbook.getFontAt(0).setFontName(FONT_NAME);
            workbook.getFontAt(0).setFontHeightInPoints((short) 10);

            Sheet sheet = workbook.createSheet("Final Inspection");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle subtitleStyle = createSubtitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyle(workbook, 189, 215, 238);
            CellStyle releaseHeaderStyle = createHeaderStyle(workbook, 146, 208, 80);
            CellStyle rejectHeaderStyle = createHeaderStyle(workbook, 255, 124, 128);
            CellStyle detailTopStyle = createHeaderStyle(workbook, 255, 217, 102);
            CellStyle detailSubStyle = createHeaderStyle(workbook, 255, 235, 156);
            CellStyle defectTopStyle = createHeaderStyle(workbook, 180, 167, 214);
            CellStyle defectSubStyle = createHeaderStyle(workbook, 217, 210, 233);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle centerTextStyle = createCenterTextStyle(workbook);
            CellStyle numberStyle = createNumberStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);
            CellStyle percentStyle = createPercentStyle(workbook);
            CellStyle totalStyle = createTotalStyle(workbook);
            CellStyle totalNumberStyle = createTotalNumberStyle(workbook);
            CellStyle totalPercentStyle = createTotalPercentStyle(workbook);

            List<CellStyle> buyerStyles = new ArrayList<>();
            for (int[] c : BUYER_COLORS) {
                buyerStyles.add(createBuyerStyle(workbook, c[0], c[1], c[2]));
            }

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(26);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(REPORT_TITLE);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, COLUMN_COUNT - 1));

            Row periodRow = sheet.createRow(1);
            periodRow.setHeightInPoints(20);
            Cell periodCell = periodRow.createCell(0);
            periodCell.setCellValue("Period: " + formatDate(startDate) + " to " + formatDate(endDate));
            periodCell.setCellStyle(subtitleStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, COLUMN_COUNT - 1));

            String[] headers = {
                    "BUYER",
                    "NO",
                    "STYLE",
                    "PO",
                    "COLOR",
                    "QTY ORDER",
                    "QTY READY",
                    "DELIVERY DATE",
                    "INSPECTION DATE",
                    "INSPECTED BY"
            };

            Row headerRow1 = sheet.createRow(HEADER_ROW_1);
            Row headerRow2 = sheet.createRow(HEADER_ROW_2);
            headerRow1.setHeightInPoints(22);
            headerRow2.setHeightInPoints(22);

            for (int i = 0; i < COLUMN_COUNT; i++) {
                Cell c1 = headerRow1.createCell(i);
                Cell c2 = headerRow2.createCell(i);
                c1.setCellStyle(headerStyle);
                c2.setCellStyle(headerStyle);

                if (i >= COL_STYLE && i <= COL_COLOR) {
                    c1.setCellStyle(detailTopStyle);
                    c2.setCellStyle(detailSubStyle);
                } else if (i >= COL_DEFECT_AREA) {
                    c1.setCellStyle(defectTopStyle);
                    c2.setCellStyle(defectSubStyle);
                }

                if (i == COL_STYLE) {
                    c1.setCellValue("DETAIL");
                    c2.setCellValue("STYLE");
                } else if (i == COL_PO) {
                    c2.setCellValue("PO");
                } else if (i == COL_COLOR) {
                    c2.setCellValue("COLOR");
                } else if (i == COL_RELEASE) {
                    c1.setCellValue("RESULT");
                    c2.setCellValue("RELEASE");
                    c2.setCellStyle(releaseHeaderStyle);
                } else if (i == COL_REJECT) {
                    c2.setCellValue("REJECT");
                    c2.setCellStyle(rejectHeaderStyle);
                } else if (i == COL_DEFECT_AREA) {
                    c1.setCellValue("DETAIL DEFECTS");
                    c2.setCellValue("DEFECT AREA");
                } else if (i == COL_DEFECT_TYPE) {
                    c2.setCellValue("DEFECT TYPE");
                } else if (i == COL_DEFECT_QTY) {
                    c2.setCellValue("QTY");
                } else {
                    String label;
                    if (i < headers.length) {
                        label = headers[i];
                    } else if (i == 12) {
                        label = "QTY INSPECT";
                    } else if (i == 13) {
                        label = "MAJOR DEFECT";
                    } else {
                        label = "% DEFECT";
                    }
                    c1.setCellValue(label);
                    sheet.addMergedRegion(
                            new CellRangeAddress(HEADER_ROW_1, HEADER_ROW_2, i, i));
                }
            }
            sheet.addMergedRegion(
                    new CellRangeAddress(HEADER_ROW_1, HEADER_ROW_1, COL_STYLE, COL_COLOR));
            sheet.addMergedRegion(
                    new CellRangeAddress(HEADER_ROW_1, HEADER_ROW_1, COL_RELEASE, COL_REJECT));
            sheet.addMergedRegion(
                    new CellRangeAddress(HEADER_ROW_1, HEADER_ROW_1, COL_DEFECT_AREA, COL_DEFECT_QTY));

            List<FinalInspection> sortedInspections = new ArrayList<>(inspections);

            sortedInspections.sort(
                    Comparator
                            .comparing(
                                    (FinalInspection fi) -> fi.getBuyer() != null
                                            ? fi.getBuyer().getName()
                                            : "",
                                    String.CASE_INSENSITIVE_ORDER)
                            .thenComparing(
                                    FinalInspection::getInspectionDate,
                                    Comparator.nullsLast(Comparator.naturalOrder())));

            int rowIndex = FIRST_DATA_ROW;
            String previousBuyer = null;
            int buyerNumber = 0;
            int buyerGroupIndex = -1;
            int buyerGroupStartRow = FIRST_DATA_ROW;
            CellStyle currentBuyerStyle = buyerStyles.get(0);

            long grandTotalOrder = 0;
            long grandTotalReady = 0;
            long grandTotalInspected = 0;
            long grandTotalMajor = 0;
            long grandTotalRelease = 0;
            long grandTotalReject = 0;

            for (FinalInspection inspection : sortedInspections) {

                String buyerName = inspection.getBuyer() != null
                        ? inspection.getBuyer().getName()
                        : "-";

                boolean newBuyer = !buyerName.equals(previousBuyer);

                if (newBuyer) {
                    mergeBuyerGroup(sheet, buyerGroupStartRow, rowIndex - 1);

                    buyerNumber = 1;
                    previousBuyer = buyerName;
                    buyerGroupIndex++;
                    buyerGroupStartRow = rowIndex;
                    currentBuyerStyle = buyerStyles.get(buyerGroupIndex % buyerStyles.size());
                } else {
                    buyerNumber++;
                }

                long qtyOrder = 0;
                long qtyReady = 0;

                List<String> styleDetails = new ArrayList<>();
                List<String> colorDetails = new ArrayList<>();

                if (inspection.getStyles() != null) {
                    for (FinalInspectionStyle inspectionStyle : inspection.getStyles()) {

                        if (inspectionStyle.getStyle() != null) {
                            styleDetails.add(
                                    inspectionStyle.getStyle().getStyleCode());
                        }

                        if (inspectionStyle.getColors() != null) {
                            for (FinalInspectionStyleColor color : inspectionStyle.getColors()) {

                                qtyOrder += color.getQtyOrder() != null
                                        ? color.getQtyOrder()
                                        : 0;

                                qtyReady += color.getQtyReady() != null
                                        ? color.getQtyReady()
                                        : 0;

                                if (color.getStyleColor() != null) {
                                    colorDetails.add(
                                            color.getStyleColor().getColorName());
                                }
                            }
                        }
                    }
                }

                String styleText = String.join("\n", styleDetails);
                String poText = nullSafe(inspection.getPoNumber());
                String colorText = String.join("\n", colorDetails);

                long totalMajor = 0;
                List<String> defectAreas = new ArrayList<>();
                List<String> defectNames = new ArrayList<>();
                List<String> defectQtys = new ArrayList<>();

                if (inspection.getDefects() != null) {
                    for (FinalInspectionDefect defect : inspection.getDefects()) {

                        if (defect.getSeverity() != DefectSeverity.MAJOR) {
                            continue;
                        }

                        String defectName = defect.getDefectType() != null
                                ? defect.getDefectType().getName()
                                : "Unknown defect";

                        int quantity = defect.getQuantity() != null
                                ? defect.getQuantity()
                                : 0;

                        totalMajor += quantity;

                        defectAreas.add(resolveDefectArea(defect));
                        defectNames.add(defectName);
                        defectQtys.add(String.valueOf(quantity));
                    }
                }

                long totalInspected = inspection.getTotalInspected() != null
                        ? inspection.getTotalInspected()
                        : 0;

                double defectPercentage = totalInspected > 0
                        ? (double) totalMajor / totalInspected
                        : 0;

                boolean isRelease = inspection.getInspectionResult() == FinalInspectionResult.SHIPMENT_RELEASE;
                boolean isReject = inspection.getInspectionResult() == FinalInspectionResult.SHIPMENT_REJECT;

                Row row = sheet.createRow(rowIndex++);
                row.setHeightInPoints(calculateRowHeight(
                        countLines(styleText),
                        countLines(colorText),
                        defectNames.size()));

                createTextCell(row, 0, newBuyer ? buyerName : "", currentBuyerStyle);
                createNumberCell(row, 1, buyerNumber, numberStyle);
                createTextCell(row, COL_STYLE, styleText, centerTextStyle);
                createTextCell(row, COL_PO, poText, centerTextStyle);
                createTextCell(row, COL_COLOR, colorText, centerTextStyle);
                createNumberCell(row, 5, qtyOrder, numberStyle);
                createNumberCell(row, 6, qtyReady, numberStyle);
                createDateCell(row, 7, inspection.getDeliveryDate(), dateStyle);
                createDateCell(row, 8, inspection.getInspectionDate(), dateStyle);
                createTextCell(row, 9, nullSafe(inspection.getInspectedBy()), numberStyle);

                if (isRelease) {
                    createNumberCell(row, COL_RELEASE, 1, numberStyle);
                } else {
                    createTextCell(row, COL_RELEASE, "", numberStyle);
                }

                if (isReject) {
                    createNumberCell(row, COL_REJECT, 1, numberStyle);
                } else {
                    createTextCell(row, COL_REJECT, "", numberStyle);
                }

                createNumberCell(row, 12, totalInspected, numberStyle);
                createNumberCell(row, 13, totalMajor, numberStyle);
                createDecimalCell(row, 14, defectPercentage, percentStyle);

                createTextCell(row, COL_DEFECT_AREA, String.join("\n", defectAreas), dataStyle);
                createTextCell(row, COL_DEFECT_TYPE, String.join("\n", defectNames), dataStyle);
                createTextCell(row, COL_DEFECT_QTY, String.join("\n", defectQtys), numberStyle);

                grandTotalOrder += qtyOrder;
                grandTotalReady += qtyReady;
                grandTotalInspected += totalInspected;
                grandTotalMajor += totalMajor;
                if (isRelease) {
                    grandTotalRelease++;
                }
                if (isReject) {
                    grandTotalReject++;
                }
            }

            mergeBuyerGroup(sheet, buyerGroupStartRow, rowIndex - 1);

            Row totalRow = sheet.createRow(rowIndex);
            totalRow.setHeightInPoints(26);

            double grandTotalPercentage = grandTotalInspected > 0
                    ? (double) grandTotalMajor / grandTotalInspected
                    : 0;

            for (int i = 0; i < COLUMN_COUNT; i++) {
                createTextCell(totalRow, i, "", totalStyle);
            }

            createTextCell(totalRow, 0, "TOTAL", totalStyle);
            createNumberCell(totalRow, 5, grandTotalOrder, totalNumberStyle);
            createNumberCell(totalRow, 6, grandTotalReady, totalNumberStyle);
            createNumberCell(totalRow, COL_RELEASE, grandTotalRelease, totalNumberStyle);
            createNumberCell(totalRow, COL_REJECT, grandTotalReject, totalNumberStyle);
            createNumberCell(totalRow, 12, grandTotalInspected, totalNumberStyle);
            createNumberCell(totalRow, 13, grandTotalMajor, totalNumberStyle);
            createDecimalCell(totalRow, 14, grandTotalPercentage, totalPercentStyle);

            sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, 0, COL_COLOR));

            int[] columnWidths = {
                    22, 6, 16, 24, 14, 12, 12, 15, 17, 16,
                    10, 10, 12, 13, 11, 18, 30, 8
            };

            for (int i = 0; i < columnWidths.length; i++) {
                sheet.setColumnWidth(i, columnWidths[i] * 256);
            }

            sheet.createFreezePane(0, FIRST_DATA_ROW);

            workbook.setPrintArea(0, 0, COLUMN_COUNT - 1, 0, rowIndex);
            sheet.getPrintSetup().setPaperSize(PrintSetup.A3_PAPERSIZE);
            sheet.getPrintSetup().setLandscape(true);
            sheet.setFitToPage(true);
            sheet.getPrintSetup().setFitWidth((short) 1);
            sheet.getPrintSetup().setFitHeight((short) 0);
            sheet.setHorizontallyCenter(true);
            sheet.setMargin(Sheet.LeftMargin, 0.3);
            sheet.setMargin(Sheet.RightMargin, 0.3);
            sheet.setMargin(Sheet.TopMargin, 0.5);
            sheet.setMargin(Sheet.BottomMargin, 0.5);
            sheet.setRepeatingRows(new CellRangeAddress(HEADER_ROW_1, HEADER_ROW_2, -1, -1));

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private static XSSFColor rgb(int r, int g, int b) {
        return new XSSFColor(new byte[] { (byte) r, (byte) g, (byte) b }, null);
    }

    private String resolveDefectArea(FinalInspectionDefect defect) {
        if (defect.getDefectType() == null
                || defect.getDefectType().getDefectArea() == null) {
            return "-";
        }

        return nullSafe(defect.getDefectType()
                .getDefectArea()
                .getName());
    }

    private String formatDate(LocalDate date) {
        return date != null ? date.format(PERIOD_FORMAT) : "-";
    }

    private float calculateRowHeight(int styleLines, int colorLines, int defectLines) {
        int lines = Math.max(1, Math.max(styleLines, Math.max(colorLines, defectLines)));
        return Math.max(32f, lines * 14f + 8f);
    }

    private int countLines(String text) {
        if (text == null || text.isEmpty()) {
            return 1;
        }
        return text.split("\n", -1).length;
    }

    private void mergeBuyerGroup(Sheet sheet, int startRow, int endRow) {
        if (endRow > startRow) {
            sheet.addMergedRegion(new CellRangeAddress(startRow, endRow, 0, 0));
        }
    }

    private Font createFont(Workbook workbook, boolean bold, int size) {
        Font font = workbook.createFont();
        font.setFontName(FONT_NAME);
        font.setBold(bold);
        font.setFontHeightInPoints((short) size);
        return font;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFont(createFont(workbook, false, 14));
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }

    private CellStyle createSubtitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFont(createFont(workbook, false, 11));
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }

    private CellStyle createHeaderStyle(Workbook workbook, int r, int g, int b) {
        XSSFCellStyle style = (XSSFCellStyle) workbook.createCellStyle();

        style.setFont(createFont(workbook, true, 10));
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);

        style.setFillForegroundColor(rgb(r, g, b));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        applyBorders(style);

        return style;
    }

    private CellStyle createBuyerStyle(Workbook workbook, int r, int g, int b) {
        XSSFCellStyle style = (XSSFCellStyle) workbook.createCellStyle();

        style.setFont(createFont(workbook, true, 10));
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);

        style.setFillForegroundColor(rgb(r, g, b));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        applyBorders(style);

        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        XSSFCellStyle style = (XSSFCellStyle) workbook.createCellStyle();

        style.setFont(createFont(workbook, false, 10));
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setIndention((short) 1);
        style.setWrapText(true);

        applyBorders(style);

        return style;
    }

    private CellStyle createCenterTextStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setIndention((short) 0);

        return style;
    }

    private CellStyle createNumberStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setIndention((short) 0);
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));

        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setIndention((short) 0);
        style.setDataFormat(workbook.createDataFormat().getFormat("dd-mmm-yyyy"));

        return style;
    }

    private CellStyle createPercentStyle(Workbook workbook) {
        CellStyle style = createNumberStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("0.00%"));

        return style;
    }

    private CellStyle createTotalStyle(Workbook workbook) {
        XSSFCellStyle style = (XSSFCellStyle) workbook.createCellStyle();

        style.setFont(createFont(workbook, true, 10));
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(rgb(189, 215, 238));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        applyBorders(style);

        return style;
    }

    private CellStyle createTotalNumberStyle(Workbook workbook) {
        CellStyle style = createTotalStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));

        return style;
    }

    private CellStyle createTotalPercentStyle(Workbook workbook) {
        CellStyle style = createTotalNumberStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("0.00%"));

        return style;
    }

    private void applyBorders(XSSFCellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        style.setTopBorderColor(BORDER_COLOR);
        style.setBottomBorderColor(BORDER_COLOR);
        style.setLeftBorderColor(BORDER_COLOR);
        style.setRightBorderColor(BORDER_COLOR);
    }

    private void createTextCell(
            Row row,
            int column,
            String value,
            CellStyle style) {

        Cell cell = row.createCell(column);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private void createNumberCell(
            Row row,
            int column,
            long value,
            CellStyle style) {

        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void createDecimalCell(
            Row row,
            int column,
            double value,
            CellStyle style) {

        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void createDateCell(
            Row row,
            int column,
            LocalDate value,
            CellStyle style) {

        Cell cell = row.createCell(column);

        if (value != null) {
            cell.setCellValue(Date.valueOf(value));
        }

        cell.setCellStyle(style);
    }

    private String nullSafe(String value) {
        return value != null ? value : "-";
    }
}