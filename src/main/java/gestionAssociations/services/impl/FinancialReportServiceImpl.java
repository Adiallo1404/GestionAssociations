package gestionAssociations.services.impl;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import gestionAssociations.dto.CurrencyFinancialSummaryDto;
import gestionAssociations.dto.FinancialSummaryDto;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.FinancialReportService;
import gestionAssociations.services.FinancialSummaryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FinancialReportServiceImpl
        implements FinancialReportService {

    static final Color PRIMARY_COLOR = new Color(31, 41, 75);
    static final Color SECONDARY_COLOR = new Color(109, 76, 195);
    static final Color LIGHT_COLOR = new Color(241, 245, 249);

    static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    FinancialSummaryService financialSummaryService;
    SecurityUtils securityUtils;

    @Override
    public byte[] generatePdf(Long associationId) {

        FinancialSummaryDto summary = getAuthorizedSummary(
                associationId
        );

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        Document document = new Document(
                PageSize.A4, 36, 36, 36, 36
        );

        try {

            PdfWriter.getInstance(document, output);

            document.addTitle("POTTAL AI - Financial Report");
            document.addAuthor("POTTAL AI");
            document.open();

            Font titleFont = new Font(
                    Font.HELVETICA, 22, Font.BOLD,
                    PRIMARY_COLOR
            );

            Font sectionFont = new Font(
                    Font.HELVETICA, 13, Font.BOLD,
                    SECONDARY_COLOR
            );

            Font bodyFont = new Font(
                    Font.HELVETICA, 10, Font.NORMAL,
                    PRIMARY_COLOR
            );

            Paragraph title = new Paragraph(
                    "POTTAL AI", titleFont
            );

            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph(
                    "Rapport financier multidevise",
                    sectionFont
            );

            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            document.add(new Paragraph(
                    "Association : " + summary.getAssociationName(),
                    bodyFont
            ));

            document.add(new Paragraph(
                    "Devise de référence : "
                            + summary.getReferenceCurrency(),
                    bodyFont
            ));

            document.add(new Paragraph(
                    "Date de calcul : "
                            + formatDate(summary),
                    bodyFont
            ));

            document.add(new Paragraph(
                    "Consolidation : "
                            + consolidationStatus(summary),
                    bodyFont
            ));

            addSection(
                    document,
                    "1. Synthèse financière",
                    sectionFont
            );

            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(100);
            summaryTable.setWidths(new float[]{65, 35});

            addPdfHeader(summaryTable, "Indicateur");
            addPdfHeader(summaryTable, "Valeur");
            summaryTable.setHeaderRows(1);

            for (ReportLine line : buildSummaryLines(summary)) {

                addPdfCell(summaryTable, line.label(), false);
                addPdfCell(summaryTable, line.value(), true);
            }

            document.add(summaryTable);

            addSection(
                    document,
                    "2. Répartition par devise",
                    sectionFont
            );

            if (summary.getCurrencyBreakdown() != null) {

                for (CurrencyFinancialSummaryDto currency
                        : summary.getCurrencyBreakdown()) {

                    Paragraph currencyTitle = new Paragraph(
                            currency.getCurrency(),
                            sectionFont
                    );

                    currencyTitle.setSpacingBefore(10);
                    currencyTitle.setSpacingAfter(5);

                    document.add(currencyTitle);

                    PdfPTable currencyTable = new PdfPTable(2);
                    currencyTable.setWidthPercentage(100);
                    currencyTable.setWidths(
                            new float[]{65, 35}
                    );

                    addPdfHeader(currencyTable, "Indicateur");
                    addPdfHeader(currencyTable, "Valeur");
                    currencyTable.setHeaderRows(1);

                    for (ReportLine line
                            : buildCurrencyLines(currency)) {

                        addPdfCell(
                                currencyTable,
                                line.label(),
                                false
                        );

                        addPdfCell(
                                currencyTable,
                                line.value(),
                                true
                        );
                    }

                    document.add(currencyTable);
                }
            }

            addSection(
                    document,
                    "3. Avertissements et qualité des données",
                    sectionFont
            );

            for (String warning : buildWarnings(summary)) {

                Paragraph paragraph = new Paragraph(
                        "- " + warning,
                        bodyFont
                );

                paragraph.setSpacingAfter(5);
                document.add(paragraph);
            }

            Paragraph footer = new Paragraph(
                    "POTTAL AI - v3.0 - AD MD",
                    bodyFont
            );

            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(20);

            document.add(footer);

        } catch (Exception exception) {

            log.error(
                    "PDF report generation failed - associationId: {}",
                    associationId,
                    exception
            );

            throw new IllegalStateException(
                    "Unable to generate financial PDF report",
                    exception
            );

        } finally {

            if (document.isOpen()) {
                document.close();
            }
        }

        log.info(
                "Financial PDF generated - associationId: {}",
                associationId
        );

        return output.toByteArray();
    }

    @Override
    public byte[] generateExcel(Long associationId) {

        FinancialSummaryDto summary = getAuthorizedSummary(
                associationId
        );

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle bodyStyle = createBodyStyle(workbook);

            Sheet summarySheet = workbook.createSheet("Synthèse");

            int rowIndex = 0;

            writeRow(
                    summarySheet,
                    rowIndex++,
                    "POTTAL AI",
                    "Rapport financier multidevise",
                    headerStyle
            );

            writeRow(
                    summarySheet,
                    rowIndex++,
                    "Association",
                    summary.getAssociationName(),
                    bodyStyle
            );

            writeRow(
                    summarySheet,
                    rowIndex++,
                    "Devise de référence",
                    summary.getReferenceCurrency(),
                    bodyStyle
            );

            writeRow(
                    summarySheet,
                    rowIndex++,
                    "Date de calcul",
                    formatDate(summary),
                    bodyStyle
            );

            writeRow(
                    summarySheet,
                    rowIndex++,
                    "Consolidation",
                    consolidationStatus(summary),
                    bodyStyle
            );

            rowIndex++;

            writeRow(
                    summarySheet,
                    rowIndex++,
                    "Indicateur",
                    "Valeur",
                    headerStyle
            );

            for (ReportLine line : buildSummaryLines(summary)) {

                writeRow(
                        summarySheet,
                        rowIndex++,
                        line.label(),
                        line.value(),
                        bodyStyle
                );
            }

            configureSheet(summarySheet);

            Sheet currencySheet =
                    workbook.createSheet("Devises");

            int currencyRow = 0;

            if (summary.getCurrencyBreakdown() != null) {

                for (CurrencyFinancialSummaryDto currency
                        : summary.getCurrencyBreakdown()) {

                    writeRow(
                            currencySheet,
                            currencyRow++,
                            "Devise",
                            currency.getCurrency(),
                            headerStyle
                    );

                    for (ReportLine line
                            : buildCurrencyLines(currency)) {

                        writeRow(
                                currencySheet,
                                currencyRow++,
                                line.label(),
                                line.value(),
                                bodyStyle
                        );
                    }

                    currencyRow++;
                }
            }

            configureSheet(currencySheet);

            Sheet warningSheet =
                    workbook.createSheet("Avertissements");

            Row warningHeader = warningSheet.createRow(0);

            Cell header = warningHeader.createCell(0);
            header.setCellValue("Qualité des données");
            header.setCellStyle(headerStyle);

            int warningRow = 1;

            for (String warning : buildWarnings(summary)) {

                Row row = warningSheet.createRow(warningRow++);

                Cell cell = row.createCell(0);
                cell.setCellValue(warning);
                cell.setCellStyle(bodyStyle);

                row.setHeightInPoints(45);
            }

            warningSheet.setColumnWidth(0, 110 * 256);
            warningSheet.createFreezePane(0, 1);

            workbook.write(output);

            log.info(
                    "Financial Excel generated - associationId: {}",
                    associationId
            );

            return output.toByteArray();

        } catch (IOException exception) {

            log.error(
                    "Excel report generation failed - associationId: {}",
                    associationId,
                    exception
            );

            throw new IllegalStateException(
                    "Unable to generate financial Excel report",
                    exception
            );
        }
    }

    private FinancialSummaryDto getAuthorizedSummary(
            Long associationId) {

        securityUtils.checkAssociationAdminAccess(
                associationId
        );

        return financialSummaryService.getFinancialSummary(
                associationId
        );
    }

    private List<ReportLine> buildSummaryLines(
            FinancialSummaryDto summary) {

        String currency = summary.getReferenceCurrency();

        return List.of(

                new ReportLine(
                        "Paiements bruts enregistrés",
                        formatAmount(
                                summary.getTotalGrossPayments(),
                                currency
                        )
                ),

                new ReportLine(
                        "Frais de transfert",
                        formatAmount(
                                summary.getTotalTransferFees(),
                                currency
                        )
                ),

                new ReportLine(
                        "Montants nets reçus",
                        formatAmount(
                                summary.getTotalNetPayments(),
                                currency
                        )
                ),

                new ReportLine(
                        "Cotisations restant à payer",
                        formatAmount(
                                summary.getTotalOutstandingContributions(),
                                currency
                        )
                ),

                new ReportLine(
                        "Budget total des projets",
                        formatAmount(
                                summary.getTotalProjectBudget(),
                                currency
                        )
                ),

                new ReportLine(
                        "Dépenses des projets",
                        formatAmount(
                                summary.getTotalProjectExpenses(),
                                currency
                        )
                ),

                new ReportLine(
                        "Budget restant",
                        formatAmount(
                                summary.getRemainingProjectBudget(),
                                currency
                        )
                ),

                new ReportLine(
                        "Budget consommé",
                        formatAmount(
                                summary.getBudgetConsumptionPercentage(),
                                "%"
                        )
                ),

                new ReportLine(
                        "Nombre de cotisations",
                        String.valueOf(
                                summary.getTotalContributions()
                        )
                ),

                new ReportLine(
                        "Cotisations payées",
                        String.valueOf(
                                summary.getPaidContributions()
                        )
                ),

                new ReportLine(
                        "Cotisations en attente",
                        String.valueOf(
                                summary.getPendingContributions()
                        )
                ),

                new ReportLine(
                        "Cotisations en retard",
                        String.valueOf(
                                summary.getOverdueContributions()
                        )
                ),

                new ReportLine(
                        "Cotisations annulées",
                        String.valueOf(
                                summary.getCancelledContributions()
                        )
                ),

                new ReportLine(
                        "Cotisations partiellement payées",
                        String.valueOf(
                                summary.getPartiallyPaidContributions()
                        )
                ),

                new ReportLine(
                        "Cotisations payées sans historique",
                        String.valueOf(
                                summary.getLegacyPaidContributions()
                        )
                ),

                new ReportLine(
                        "Paiements enregistrés",
                        String.valueOf(
                                summary.getTotalPayments()
                        )
                ),

                new ReportLine(
                        "Nombre de projets",
                        String.valueOf(
                                summary.getTotalProjects()
                        )
                )
        );
    }

    private List<ReportLine> buildCurrencyLines(
            CurrencyFinancialSummaryDto summary) {

        String currency = summary.getCurrency();

        return List.of(

                new ReportLine(
                        "Paiements en devise originale",
                        formatAmount(
                                summary.getTotalOriginalPayments(),
                                currency
                        )
                ),

                new ReportLine(
                        "Cotisations restantes",
                        formatAmount(
                                summary.getTotalOutstandingContributions(),
                                currency
                        )
                ),

                new ReportLine(
                        "Budget des projets",
                        formatAmount(
                                summary.getTotalProjectBudget(),
                                currency
                        )
                ),

                new ReportLine(
                        "Dépenses",
                        formatAmount(
                                summary.getTotalProjectExpenses(),
                                currency
                        )
                ),

                new ReportLine(
                        "Budget restant",
                        formatAmount(
                                summary.getRemainingProjectBudget(),
                                currency
                        )
                ),

                new ReportLine(
                        "Taux de conversion",
                        formatAmount(
                                summary.getExchangeRate(),
                                ""
                        )
                ),

                new ReportLine(
                        "Source du taux",
                        summary.getExchangeRateSource() != null
                                ? summary.getExchangeRateSource()
                                : "Non disponible"
                ),

                new ReportLine(
                        "Date du taux",
                        summary.getExchangeRateEffectiveAt() != null
                                ? summary.getExchangeRateEffectiveAt()
                                .format(DATE_FORMAT)
                                : "Non disponible"
                ),

                new ReportLine(
                        "Conversion disponible",
                        summary.isConversionAvailable()
                                ? "Oui"
                                : "Non"
                )
        );
    }

    private List<String> buildWarnings(
            FinancialSummaryDto summary) {

        List<String> warnings = new ArrayList<>();

        if (summary.getWarnings() != null) {
            warnings.addAll(summary.getWarnings());
        }

        warnings.add(
                "Les montants encaissés reposent uniquement "
                        + "sur les paiements enregistrés."
        );

        warnings.add(
                "Les conversions des budgets et des cotisations "
                        + "restantes sont indicatives."
        );

        warnings.add(
                "Le budget restant des projets ne représente "
                        + "pas le solde de trésorerie."
        );

        return warnings;
    }

    private String formatAmount(
            BigDecimal amount,
            String currency) {

        if (amount == null) {
            return "Non disponible";
        }

        String value = amount.stripTrailingZeros()
                .toPlainString();

        return currency == null || currency.isBlank()
                ? value
                : value + " " + currency;
    }

    private String formatDate(FinancialSummaryDto summary) {

        return summary.getCalculatedAt() != null
                ? summary.getCalculatedAt().format(DATE_FORMAT)
                : "Non disponible";
    }

    private String consolidationStatus(
            FinancialSummaryDto summary) {

        return summary.isConsolidationComplete()
                ? "Complète"
                : "Incomplète - voir les avertissements";
    }

    private void addSection(
            Document document,
            String title,
            Font font) {

        Paragraph paragraph = new Paragraph(title, font);

        paragraph.setSpacingBefore(18);
        paragraph.setSpacingAfter(8);

        document.add(paragraph);
    }

    private void addPdfHeader(
            PdfPTable table,
            String value) {

        Font font = new Font(
                Font.HELVETICA,
                10,
                Font.BOLD,
                Color.WHITE
        );

        PdfPCell cell = new PdfPCell(
                new Phrase(value, font)
        );

        cell.setBackgroundColor(PRIMARY_COLOR);
        cell.setPadding(8);
        cell.setBorderColor(PRIMARY_COLOR);

        table.addCell(cell);
    }

    private void addPdfCell(
            PdfPTable table,
            String value,
            boolean rightAligned) {

        Font font = new Font(
                Font.HELVETICA,
                9,
                Font.NORMAL,
                PRIMARY_COLOR
        );

        PdfPCell cell = new PdfPCell(
                new Phrase(value, font)
        );

        cell.setPadding(7);
        cell.setBackgroundColor(LIGHT_COLOR);
        cell.setBorderColor(Color.WHITE);

        cell.setHorizontalAlignment(
                rightAligned
                        ? Element.ALIGN_RIGHT
                        : Element.ALIGN_LEFT
        );

        table.addCell(cell);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {

        CellStyle style = workbook.createCellStyle();

        org.apache.poi.ss.usermodel.Font font =
                workbook.createFont();

        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());

        style.setFont(font);

        style.setFillForegroundColor(
                IndexedColors.DARK_BLUE.getIndex()
        );

        style.setFillPattern(
                FillPatternType.SOLID_FOREGROUND
        );

        style.setVerticalAlignment(
                VerticalAlignment.CENTER
        );

        style.setWrapText(true);

        return style;
    }

    private CellStyle createBodyStyle(Workbook workbook) {

        CellStyle style = workbook.createCellStyle();

        style.setVerticalAlignment(
                VerticalAlignment.CENTER
        );

        style.setWrapText(true);

        return style;
    }

    private void writeRow(
            Sheet sheet,
            int index,
            String label,
            String value,
            CellStyle style) {

        Row row = sheet.createRow(index);

        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(style);

        Cell valueCell = row.createCell(1);
        valueCell.setCellValue(value);
        valueCell.setCellStyle(style);

        row.setHeightInPoints(30);
    }

    private void configureSheet(Sheet sheet) {

        sheet.setColumnWidth(0, 48 * 256);
        sheet.setColumnWidth(1, 45 * 256);
        sheet.createFreezePane(0, 1);
    }

    private record ReportLine(
            String label,
            String value
    ) {
    }
}