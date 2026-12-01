package kz.zkatu.electives.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import kz.zkatu.electives.dto.CourseDto;
import kz.zkatu.electives.entity.UserEntity;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.List;

@Service
public class PdfExportService {

    private static final String[] FONT_CANDIDATES = {
            "/System/Library/Fonts/Supplemental/Arial Unicode.ttf",
            "/System/Library/Fonts/Supplemental/Arial.ttf",
            "/Library/Fonts/Arial Unicode.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
            "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf",
            "C:\\Windows\\Fonts\\arial.ttf"
    };

    public byte[] generateStudyPlanPdf(UserEntity student, List<CourseDto> courses, String lang) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 42, 42);
            PdfWriter.getInstance(document, baos);
            document.open();

            BaseFont baseFont = resolveUnicodeBaseFont();
            Font titleFont = new Font(baseFont, 14, Font.BOLD, new Color(15, 44, 89));
            Font subtitleFont = new Font(baseFont, 10, Font.NORMAL, Color.DARK_GRAY);
            Font headerFont = new Font(baseFont, 10, Font.BOLD, Color.WHITE);
            Font cellFont = new Font(baseFont, 9, Font.NORMAL, Color.BLACK);
            Font boldCellFont = new Font(baseFont, 10, Font.BOLD, new Color(15, 44, 89));

            String uniHeader = switch (lang) {
                case "ru" -> "ЗАПАДНО-КАЗАХСТАНСКИЙ АГРАРНО-ТЕХНИЧЕСКИЙ УНИВЕРСИТЕТ ИМ. ЖАНГИР ХАНА";
                case "en" -> "ZHANGIR KHAN WEST KAZAKHSTAN AGRARIAN-TECHNICAL UNIVERSITY";
                default -> "ЖӘҢГІР ХАН АТЫНДАҒЫ БАТЫС ҚАЗАҚСТАН АГРАРЛЫҚ-ТЕХНИКАЛЫҚ УНИВЕРСИТЕТІ";
            };
            String docTitle = switch (lang) {
                case "ru" -> "Индивидуальный учебный план (Элективные дисциплины)";
                case "en" -> "Individual Study Plan (Elective Courses)";
                default -> "Жеке оқу жоспары (Элективті пәндер тізімі)";
            };

            Paragraph pUni = new Paragraph(uniHeader, titleFont);
            pUni.setAlignment(Element.ALIGN_CENTER);
            document.add(pUni);

            Paragraph pSub = new Paragraph(docTitle + "\n\n", subtitleFont);
            pSub.setAlignment(Element.ALIGN_CENTER);
            document.add(pSub);

            document.add(new Paragraph("Студент / Student: " + student.getFullName() + " (" + student.getUsername() + ")", cellFont));
            document.add(new Paragraph("Институт / Institute: " + (student.getInstitute() != null ? student.getInstitute() : "ЗКАТУ"), cellFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{1.4f, 4.2f, 2.5f, 1.2f});
            table.setWidthPercentage(100);

            String[] headers = {"Код / Code", "Пән атауы / Course Title", "Семестр / Semester", "Кредит"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(15, 44, 89));
                cell.setPadding(6);
                table.addCell(cell);
            }

            int totalCredits = 0;
            for (CourseDto c : courses) {
                String title = switch (lang) {
                    case "ru" -> c.getTitleRu();
                    case "en" -> c.getTitleEn();
                    default -> c.getTitleKk();
                };
                table.addCell(new PdfPCell(new Phrase(c.getCode(), cellFont)));
                table.addCell(new PdfPCell(new Phrase(title, cellFont)));
                table.addCell(new PdfPCell(new Phrase(c.getSemester(), cellFont)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(c.getCredits()), cellFont)));
                totalCredits += c.getCredits();
            }

            document.add(table);
            document.add(new Paragraph("\nЖалпы кредит / Total Credits: " + totalCredits + " / 25", boldCellFont));
            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate Unicode PDF", e);
        }
    }

    private BaseFont resolveUnicodeBaseFont() {
        for (String path : FONT_CANDIDATES) {
            File f = new File(path);
            if (f.exists() && f.canRead()) {
                try {
                    return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                } catch (Exception ignored) {
                }
            }
        }
        try {
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load any PDF font", e);
        }
    }
}
