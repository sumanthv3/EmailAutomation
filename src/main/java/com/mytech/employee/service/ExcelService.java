package com.mytech.employee.service;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mytech.employee.model.Receiptent;
import com.mytech.employee.repository.ReceiptentRepository;
import org.apache.poi.ss.usermodel.*;
import java.io.InputStream;
import java.util.regex.Pattern;

@Service
public class ExcelService {

	private final ReceiptentRepository recipientRepository;
    private final Pattern emailPattern = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    public ExcelService(ReceiptentRepository recipientRepository) {
        this.recipientRepository = recipientRepository;
    }

    public void importEmails(MultipartFile file) throws Exception {
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            // assuming header in row 0: Name | Email | Company
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String name = formatter.formatCellValue(row.getCell(0)).trim();
                String email = formatter.formatCellValue(row.getCell(1)).trim();
                String company = row.getCell(2) != null ? formatter.formatCellValue(row.getCell(2)).trim() : null;

                if (email.isEmpty()) continue;
                if (!isValidEmail(email)) continue;

                if (!recipientRepository.existsByEmail(email)) {
                    Receiptent rec = new Receiptent();
                    rec.setName(name.isEmpty() ? null : name);
                    rec.setEmail(email);
                    rec.setCompany(company);
                    recipientRepository.save(rec);
                }
            }
        }
    }

    private boolean isValidEmail(String email) {
        return emailPattern.matcher(email).matches();
    }
}
