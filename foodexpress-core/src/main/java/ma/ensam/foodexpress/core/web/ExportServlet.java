package ma.ensam.foodexpress.core.web;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensam.foodexpress.core.ejb.DashboardAndAdminServiceBean;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.Map;

/**
 * F-14 & F-32: PDF & Excel reporting exports using Apache PDFBox and Apache POI.
 */
@WebServlet("/export")
public class ExportServlet extends HttpServlet {

    @Inject
    private DashboardAndAdminServiceBean dashboardService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String format = req.getParameter("format");
        Map<String, Object> kpis = dashboardService.computeKpis();
        if ("xlsx".equalsIgnoreCase(format)) {
            resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            resp.setHeader("Content-Disposition", "attachment; filename=\"foodexpress-kpi.xlsx\"");
            try (XSSFWorkbook wb = new XSSFWorkbook()) {
                Sheet sheet = wb.createSheet("KPIs");
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("Indicateur");
                header.createCell(1).setCellValue("Valeur");
                int r = 1;
                for (var entry : kpis.entrySet()) {
                    Row row = sheet.createRow(r++);
                    row.createCell(0).setCellValue(entry.getKey());
                    row.createCell(1).setCellValue(String.valueOf(entry.getValue()));
                }
                wb.write(resp.getOutputStream());
            }
        } else {
            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "attachment; filename=\"foodexpress-kpi.pdf\"");
            try (PDDocument doc = new PDDocument()) {
                PDPage page = new PDPage();
                doc.addPage(page);
                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    cs.beginText();
                    cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                    cs.newLineAtOffset(50, 740);
                    cs.showText("FoodExpress - Rapport KPI");
                    cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                    int y = 710;
                    for (var entry : kpis.entrySet()) {
                        cs.newLineAtOffset(0, -20);
                        cs.showText(entry.getKey() + ": " + entry.getValue());
                        y -= 20;
                        if (y < 60) break;
                    }
                    cs.endText();
                }
                doc.save(resp.getOutputStream());
            }
        }
    }
}
