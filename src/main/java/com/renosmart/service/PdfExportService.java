package com.renosmart.service;

import com.renosmart.model.Project;
import com.renosmart.model.Quotation;
import com.renosmart.model.RenovationService;
import com.renosmart.model.Room;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PdfExportService {

    public void exportQuotationToPdf(
            File destinationFile,
            Quotation quotation,
            Project project,
            RenovationService service,
            String clientOrOwnerName
    ) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDType1Font boldFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font regularFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                float margin = 50;
                float y = 780;

                cs.setNonStrokingColor(31 / 255f, 78 / 255f, 61 / 255f);
                cs.addRect(margin, y - 10, 495, 42);
                cs.fill();

                cs.setNonStrokingColor(1f, 1f, 1f);
                writeLine(cs, boldFont, 16, margin + 12, y + 6, "RenoSmart - Renovation Cost Quotation");

                y -= 45;
                cs.setNonStrokingColor(0f, 0f, 0f);

                String dateStr = new SimpleDateFormat("dd MMM yyyy, HH:mm").format(new Date());
                writeLine(cs, boldFont, 11, margin, y, "Quote ID: " + quotation.getQuoteCode());
                writeLine(cs, regularFont, 11, 350, y, "Date: " + dateStr);

                y -= 20;
                writeLine(cs, regularFont, 11, margin, y, "Prepared For: " + clientOrOwnerName);
                writeLine(cs, regularFont, 11, 350, y, "Project: " + project.getProjectName());

                y -= 20;
                writeLine(cs, regularFont, 11, margin, y,
                        String.format("Target Budget: RM %.2f", project.getBudget()));

                y -= 18;
                drawDivider(cs, margin, y, 545);

                Room room = service.getRoom();
                y -= 24;
                writeLine(cs, boldFont, 12, margin, y, "1. Room & Service Specifications");
                y -= 18;
                writeLine(cs, regularFont, 10.5f, margin + 10, y,
                        String.format("Room: %s (%.2f m x %.2f m x %.2f m)",
                                room.getRoomName(), room.getLengthM(), room.getWidthM(), room.getHeightM()));
                y -= 16;
                writeLine(cs, regularFont, 10.5f, margin + 10, y,
                        String.format("Deductions: Doors %.2f m2 | Windows %.2f m2 | Net Area: %.2f m2",
                                room.getDoorAreaSqm(), room.getWindowAreaSqm(), service.calculateNetArea()));
                y -= 16;
                writeLine(cs, regularFont, 10.5f, margin + 10, y,
                        "Service Type: " + service.getServiceName() + " (" + service.getLayersOrCoats() + " coat(s)/layer)");
                y -= 16;
                writeLine(cs, regularFont, 10.5f, margin + 10, y,
                        String.format("Selected Material: %s @ RM %.2f per unit",
                                service.getMaterial().getMaterialName(), service.getMaterial().getUnitPrice()));

                y -= 20;
                drawDivider(cs, margin, y, 545);

                y -= 24;
                writeLine(cs, boldFont, 12, margin, y, "2. Cost Breakdown");

                y -= 22;
                writeLine(cs, boldFont, 10.5f, margin + 10, y, "Description");
                writeLine(cs, boldFont, 10.5f, 320, y, "Quantity / Rate");
                writeLine(cs, boldFont, 10.5f, 460, y, "Amount (RM)");

                y -= 18;
                writeLine(cs, regularFont, 10.5f, margin + 10, y,
                        "Material: " + service.getMaterial().getMaterialName());
                writeLine(cs, regularFont, 10.5f, 320, y,
                        String.format("%.0f %s x RM %.2f", service.calculateMaterialQuantity(),
                                service.getQuantityUnit(), service.getMaterial().getUnitPrice()));
                writeLine(cs, regularFont, 10.5f, 460, y,
                        String.format("%.2f", quotation.getTotalMaterialCost()));

                y -= 18;
                writeLine(cs, regularFont, 10.5f, margin + 10, y,
                        "Labour: " + service.getServiceName());
                writeLine(cs, regularFont, 10.5f, 320, y,
                        String.format("%.2f m2 x RM %.2f", service.calculateNetArea(), service.getLabourRatePerSqm()));
                writeLine(cs, regularFont, 10.5f, 460, y,
                        String.format("%.2f", quotation.getTotalLabourCost()));

                y -= 18;
                drawDivider(cs, margin, y, 545);

                y -= 24;
                writeLine(cs, boldFont, 12, margin + 10, y, "GRAND TOTAL:");
                writeLine(cs, boldFont, 12, 460, y, String.format("RM %.2f", quotation.getGrandTotal()));

                y -= 20;
                double remaining = project.getBudget() - quotation.getGrandTotal();
                String budgetNote = remaining >= 0
                        ? String.format("Remaining Budget: RM %.2f (Within Budget)", remaining)
                        : String.format("Over Budget By: RM %.2f", Math.abs(remaining));
                writeLine(cs, regularFont, 10.5f, margin + 10, y, budgetNote);

                drawDivider(cs, margin, 95, 545);
                writeLine(cs, regularFont, 9, margin, 78,
                        "Generated by RenoSmart Desktop Application | Universiti Teknikal Malaysia Melaka (BAXU 3113)");
            }

            document.save(destinationFile);
        }
    }

    public void exportSummaryQuotationToPdf(File destinationFile, Quotation quotation, String contractorName)
            throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDType1Font boldFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font regularFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                float margin = 50;
                float y = 780;

                cs.setNonStrokingColor(31 / 255f, 78 / 255f, 61 / 255f);
                cs.addRect(margin, y - 10, 495, 42);
                cs.fill();

                cs.setNonStrokingColor(1f, 1f, 1f);
                writeLine(cs, boldFont, 16, margin + 12, y + 6, "RenoSmart - Official Contractor Quotation");

                y -= 45;
                cs.setNonStrokingColor(0f, 0f, 0f);

                String customer = quotation.getCustomerName() != null ? quotation.getCustomerName() : "Valued Customer";
                writeLine(cs, boldFont, 11, margin, y, "Quote ID: " + quotation.getQuoteCode());
                writeLine(cs, regularFont, 11, 330, y, "Issued By: " + contractorName);

                y -= 20;
                writeLine(cs, regularFont, 11, margin, y, "Customer: " + customer);
                writeLine(cs, regularFont, 11, 330, y, "Project: " + quotation.getProjectName());

                y -= 18;
                drawDivider(cs, margin, y, 545);

                y -= 26;
                writeLine(cs, boldFont, 11, margin + 10, y, "Cost Component");
                writeLine(cs, boldFont, 11, 440, y, "Amount (RM)");

                y -= 20;
                writeLine(cs, regularFont, 11, margin + 10, y, "Total Material Cost");
                writeLine(cs, regularFont, 11, 440, y, String.format("%.2f", quotation.getTotalMaterialCost()));

                y -= 18;
                writeLine(cs, regularFont, 11, margin + 10, y, "Total Labour Cost");
                writeLine(cs, regularFont, 11, 440, y, String.format("%.2f", quotation.getTotalLabourCost()));

                y -= 18;
                drawDivider(cs, margin, y, 545);

                y -= 24;
                writeLine(cs, boldFont, 12, margin + 10, y, "GRAND TOTAL:");
                writeLine(cs, boldFont, 12, 440, y, String.format("RM %.2f", quotation.getGrandTotal()));

                drawDivider(cs, margin, 95, 545);
                writeLine(cs, regularFont, 9, margin, 78,
                        "Generated by RenoSmart Desktop Application | Universiti Teknikal Malaysia Melaka (BAXU 3113)");
            }

            document.save(destinationFile);
        }
    }

    private void writeLine(PDPageContentStream cs, PDType1Font font, float size, float x, float y, String text)
            throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private void drawDivider(PDPageContentStream cs, float startX, float y, float endX) throws IOException {
        cs.setStrokingColor(0.75f, 0.80f, 0.77f);
        cs.moveTo(startX, y);
        cs.lineTo(endX, y);
        cs.stroke();
    }
}