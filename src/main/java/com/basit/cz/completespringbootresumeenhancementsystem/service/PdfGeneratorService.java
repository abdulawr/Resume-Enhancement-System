package com.basit.cz.completespringbootresumeenhancementsystem.service;

import com.basit.cz.completespringbootresumeenhancementsystem.dto.EnhancedResumeResponse;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.List;
import com.itextpdf.layout.element.ListItem;
import com.itextpdf.layout.properties.TextAlignment;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class PdfGeneratorService {

    public byte[] generateResumePdf(EnhancedResumeResponse resumeData) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        try {
            // Fonts
            PdfFont titleFont = PdfFontFactory.createFont();
            PdfFont headerFont = PdfFontFactory.createFont();
            PdfFont normalFont = PdfFontFactory.createFont();

            // Personal Info
            if (resumeData.getPersonalInfo() != null) {
                Paragraph personalInfo = new Paragraph(resumeData.getPersonalInfo())
                        .setFont(titleFont)
                        .setFontSize(16)
                        .setFontColor(ColorConstants.DARK_GRAY)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMarginBottom(20);
                document.add(personalInfo);
            }

            // Professional Summary
            if (resumeData.getSummary() != null) {
                document.add(createSectionHeader("PROFESSIONAL SUMMARY", headerFont));
                Paragraph summary = new Paragraph(resumeData.getSummary())
                        .setFont(normalFont)
                        .setFontSize(11)
                        .setMarginBottom(15);
                document.add(summary);
            }

            // Skills
            if (resumeData.getSkills() != null && !resumeData.getSkills().isEmpty()) {
                document.add(createSectionHeader("TECHNICAL SKILLS", headerFont));
                String skillsText = String.join(" • ", resumeData.getSkills());
                Paragraph skills = new Paragraph(skillsText)
                        .setFont(normalFont)
                        .setFontSize(11)
                        .setMarginBottom(15);
                document.add(skills);
            }

            // Experience
            if (resumeData.getExperience() != null && !resumeData.getExperience().isEmpty()) {
                document.add(createSectionHeader("PROFESSIONAL EXPERIENCE", headerFont));

                for (EnhancedResumeResponse.Experience exp : resumeData.getExperience()) {
                    // Company and position
                    Paragraph jobHeader = new Paragraph()
                            .add(exp.getPosition() + " | " + exp.getCompany())
                            .setFont(normalFont)
                            .setFontSize(12)
                            .setBold()
                            .setMarginBottom(2);
                    document.add(jobHeader);

                    // Duration
                    if (exp.getDuration() != null) {
                        Paragraph duration = new Paragraph(exp.getDuration())
                                .setFont(normalFont)
                                .setFontSize(10)
                                .setFontColor(ColorConstants.GRAY)
                                .setMarginBottom(5);
                        document.add(duration);
                    }

                    // Responsibilities
                    if (exp.getResponsibilities() != null && !exp.getResponsibilities().isEmpty()) {
                        List respList = new List();
                        respList.setFont(normalFont).setFontSize(10);

                        for (String responsibility : exp.getResponsibilities()) {
                            respList.add(new ListItem(responsibility));
                        }
                        document.add(respList);
                    }
                    document.add(new Paragraph().setMarginBottom(10));
                }
            }

            // Education
            if (resumeData.getEducation() != null && !resumeData.getEducation().isEmpty()) {
                document.add(createSectionHeader("EDUCATION", headerFont));

                for (EnhancedResumeResponse.Education edu : resumeData.getEducation()) {
                    Paragraph education = new Paragraph()
                            .add(edu.getDegree() + " | " + edu.getInstitution() + " | " + edu.getYear())
                            .setFont(normalFont)
                            .setFontSize(11)
                            .setMarginBottom(5);
                    document.add(education);
                }
            }

            // Achievements
            if (resumeData.getAchievements() != null && !resumeData.getAchievements().isEmpty()) {
                document.add(createSectionHeader("KEY ACHIEVEMENTS", headerFont));
                List achievementsList = new List();
                achievementsList.setFont(normalFont).setFontSize(10);

                for (String achievement : resumeData.getAchievements()) {
                    achievementsList.add(new ListItem(achievement));
                }
                document.add(achievementsList);
            }

        } finally {
            document.close();
        }

        return baos.toByteArray();
    }

    private Paragraph createSectionHeader(String text, PdfFont font) {
        return new Paragraph(text)
                .setFont(font)
                .setFontSize(14)
                .setBold()
                .setFontColor(ColorConstants.BLACK)
                .setMarginTop(15)
                .setMarginBottom(8);
    }
}
