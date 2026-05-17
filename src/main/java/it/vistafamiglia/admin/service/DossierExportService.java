package it.vistafamiglia.admin.service;

import it.vistafamiglia.dossier.entity.VisaDossier;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Slf4j
public class DossierExportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter
        .ofPattern("dd/MM/yyyy HH:mm")
        .withZone(ZoneId.of("Europe/Paris"));

    public byte[] exportToExcel(List<VisaDossier> dossiers) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Dossiers");

            // Style en-tête
            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            // En-tête
            String[] headers = {"N° Dossier","Statut","Pays de visa","Propriétaire","Email","Agent assigné","Créé le","Soumis le","Mis à jour le","Archivé"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Données
            int rowNum = 1;
            for (VisaDossier d : dossiers) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(d.getDossierNumber() != null ? d.getDossierNumber() : "");
                row.createCell(1).setCellValue(d.getDossierStatus() != null ? d.getDossierStatus().name() : "");
                row.createCell(2).setCellValue(d.getVisaCountry() != null ? d.getVisaCountry() : "");
                String ownerName = d.getOwner() != null ? d.getOwner().getFirstName() + " " + d.getOwner().getLastName() : "";
                String ownerEmail = d.getOwner() != null ? d.getOwner().getEmail() : "";
                row.createCell(3).setCellValue(ownerName);
                row.createCell(4).setCellValue(ownerEmail);
                String agentName = d.getAssignedAgent() != null ? d.getAssignedAgent().getFirstName() + " " + d.getAssignedAgent().getLastName() : "Non assigné";
                row.createCell(5).setCellValue(agentName);
                row.createCell(6).setCellValue(d.getCreatedAt()   != null ? FMT.format(d.getCreatedAt())   : "");
                row.createCell(7).setCellValue(d.getSubmittedAt() != null ? FMT.format(d.getSubmittedAt()) : "");
                row.createCell(8).setCellValue(d.getUpdatedAt()   != null ? FMT.format(d.getUpdatedAt())   : "");
                row.createCell(9).setCellValue(Boolean.TRUE.equals(d.getArchived()) ? "Oui" : "Non");
            }

            // Auto-size
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            wb.write(out);
            return out.toByteArray();
        }
    }

    public String exportToCsv(List<VisaDossier> dossiers) {
        StringBuilder sb = new StringBuilder();
        sb.append("N° Dossier,Statut,Pays de visa,Propriétaire,Email,Agent assigné,Créé le,Soumis le,Archivé\n");
        for (VisaDossier d : dossiers) {
            sb.append(csv(d.getDossierNumber())).append(",");
            sb.append(csv(d.getDossierStatus() != null ? d.getDossierStatus().name() : "")).append(",");
            sb.append(csv(d.getVisaCountry())).append(",");
            String owner = d.getOwner() != null ? d.getOwner().getFirstName() + " " + d.getOwner().getLastName() : "";
            sb.append(csv(owner)).append(",");
            sb.append(csv(d.getOwner() != null ? d.getOwner().getEmail() : "")).append(",");
            String agent = d.getAssignedAgent() != null ? d.getAssignedAgent().getFirstName() + " " + d.getAssignedAgent().getLastName() : "Non assigné";
            sb.append(csv(agent)).append(",");
            sb.append(csv(d.getCreatedAt()   != null ? FMT.format(d.getCreatedAt())   : "")).append(",");
            sb.append(csv(d.getSubmittedAt() != null ? FMT.format(d.getSubmittedAt()) : "")).append(",");
            sb.append(csv(Boolean.TRUE.equals(d.getArchived()) ? "Oui" : "Non")).append("\n");
        }
        return sb.toString();
    }

    private String csv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
