package com.example.quiz.service;

import com.example.quiz.dto.ImportError;
import com.example.quiz.dto.ImportResult;
import com.example.quiz.entity.Category;
import com.example.quiz.entity.Question;
import com.example.quiz.entity.QuizOption;
import com.example.quiz.entity.SubCategory;
import com.example.quiz.exception.ApiException;
import com.example.quiz.repository.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

//
//@Service
//@RequiredArgsConstructor
//public class QuestionImportService {
//    private static final int MAX_ROWS = 2000;
//
//    private final CategoryRepository categoryRepo;
//    private final QuestionRepository questionRepo;
//
//    @Transactional
//    public ImportResult importFile(MultipartFile file, boolean dryRun) {
//        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
//        List<List<String>> rows;
//        try {
//            if (name.endsWith(".csv")) {
//                rows = readCsv(file);
//            } else if (name.endsWith(".xlsx")) {
//                rows = readXlsx(file);
//            } else {
//                throw new ApiException(HttpStatus.BAD_REQUEST, "Please upload a .csv or .xlsx file");
//            }
//        } catch (IOException e) {
//            throw new ApiException(HttpStatus.BAD_REQUEST, "The file could not be read");
//        }
//
//        Map<String, Category> categories = new HashMap<>();
//        categoryRepo.findAll().forEach(c -> categories.put(c.getName().toLowerCase(), c));
//
//        int start = (!rows.isEmpty() && cell(rows.get(0), 0).equalsIgnoreCase("category")) ? 1 : 0;
//        if (rows.size() - start > MAX_ROWS) {
//            throw new ApiException(HttpStatus.BAD_REQUEST, "A file can contain at most " + MAX_ROWS + " questions");
//        }
//
//        List<ImportError> errors = new ArrayList<>();
//        List<Question> toSave = new ArrayList<>();
//        Set<String> seen = new HashSet<>();
//        int total = 0;
//        int duplicates = 0;
//
//        for (int i = start; i < rows.size(); i++) {
//            List<String> row = rows.get(i);
//            if (row.stream().allMatch(s -> s == null || s.isBlank())) continue;   // skip empty rows
//            total++;
//            try {
//                Question q = buildQuestion(row, categories);
//                String key = q.getCategory().getId() + "|" + q.getText().toLowerCase();
//                if (!seen.add(key)
//                        || questionRepo.existsByCategoryIdAndTextIgnoreCase(q.getCategory().getId(), q.getText())) {
//                    duplicates++;
//                    continue;
//                }
//                toSave.add(q);
//            } catch (IllegalArgumentException e) {
//                errors.add(new ImportError(i + 1, e.getMessage()));
//            }
//        }
//
//        if (!dryRun) {
//            questionRepo.saveAll(toSave);
//        }
//        return new ImportResult(total, toSave.size(), duplicates, errors, dryRun);
//    }
//
//    // columns: category, question, option A, B, C, D, correct
//    private Question buildQuestion(List<String> row, Map<String, Category> categories) {
//        String categoryName = cell(row, 0);
//        Category category = categories.get(categoryName.toLowerCase());
//        if (category == null) {
//            throw new IllegalArgumentException("Category not found: \"" + categoryName + "\"");
//        }
//        String text = cell(row, 1);
//        if (text.isBlank()) {
//            throw new IllegalArgumentException("The question text is empty");
//        }
//
//        int correctIndex = switch (cell(row, 6).toUpperCase()) {
//            case "A", "1" -> 0;
//            case "B", "2" -> 1;
//            case "C", "3" -> 2;
//            case "D", "4" -> 3;
//            default -> throw new IllegalArgumentException("The correct answer must be A, B, C or D");
//        };
//        if (cell(row, 2 + correctIndex).isBlank()) {
//            throw new IllegalArgumentException("The correct answer points to an empty option");
//        }
//
//        Question q = new Question();
//        q.setCategory(category);
//        q.setText(text);
//        int optionCount = 0;
//        for (int k = 0; k < 4; k++) {
//            String optionText = cell(row, 2 + k);
//            if (optionText.isBlank()) continue;
//            if (optionText.length() > 255) {
//                throw new IllegalArgumentException("Option " + (char) ('A' + k) + " is longer than 255 characters");
//            }
//            QuizOption o = new QuizOption();
//            o.setText(optionText);
//            o.setCorrect(k == correctIndex);
//            q.addOption(o);
//            optionCount++;
//        }
//        if (optionCount < 2) {
//            throw new IllegalArgumentException("A question needs at least 2 options");
//        }
//        return q;
//    }
//
//    private String cell(List<String> row, int index) {
//        return index < row.size() && row.get(index) != null ? row.get(index).trim() : "";
//    }
//
//    private List<List<String>> readCsv(MultipartFile file) throws IOException {
//        List<List<String>> rows = new ArrayList<>();
//        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
//             CSVParser parser = CSVFormat.DEFAULT.parse(reader)) {
//            for (CSVRecord record : parser) {
//                List<String> cells = new ArrayList<>();
//                record.forEach(cells::add);
//                rows.add(cells);
//            }
//        }
//        if (!rows.isEmpty() && !rows.get(0).isEmpty() && rows.get(0).get(0).startsWith("\uFEFF")) {
//            rows.get(0).set(0, rows.get(0).get(0).substring(1));   // remove the BOM that Excel adds
//        }
//        return rows;
//    }
//
//    private List<List<String>> readXlsx(MultipartFile file) throws IOException {
//        List<List<String>> rows = new ArrayList<>();
//        DataFormatter formatter = new DataFormatter();
//        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
//            Sheet sheet = workbook.getSheetAt(0);          // the first sheet
//            for (int r = 0; r <= sheet.getLastRowNum(); r++) {
//                Row row = sheet.getRow(r);
//                List<String> cells = new ArrayList<>();
//                for (int c = 0; c < 7; c++) {
//                    Cell cell = row == null ? null : row.getCell(c);
//                    cells.add(cell == null ? "" : formatter.formatCellValue(cell));
//                }
//                rows.add(cells);                           // empty rows are kept so row numbers match Excel
//            }
//        }
//        return rows;
//    }
//}

@Service
@RequiredArgsConstructor
public class QuestionImportService {
    private static final int MAX_ROWS = 2000;
    private static final int COLUMNS = 8;
    private static final String DEFAULT_SUB_CATEGORY = "General";

    private final CategoryRepository categoryRepo;
    private final SubCategoryRepository subCategoryRepo;
    private final QuestionRepository questionRepo;

    @Transactional
    public ImportResult importFile(MultipartFile file, boolean dryRun) {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        List<List<String>> rows;
        try {
            if (name.endsWith(".csv")) {
                rows = readCsv(file);
            } else if (name.endsWith(".xlsx")) {
                rows = readXlsx(file);
            } else {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Please upload a .csv or .xlsx file");
            }
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The file could not be read");
        }

        Map<String, Category> categories = new HashMap<>();
        categoryRepo.findAll().forEach(c -> categories.put(c.getName().toLowerCase(), c));

        Map<String, SubCategory> subs = new HashMap<>();
        subCategoryRepo.findAll().forEach(s -> subs.put(subKey(s.getCategory().getId(), s.getName()), s));
        Set<SubCategory> newSubs = new LinkedHashSet<>();     // new sub categories used by accepted rows

        int start = (!rows.isEmpty() && cell(rows.get(0), 0).equalsIgnoreCase("category")) ? 1 : 0;
        if (rows.size() - start > MAX_ROWS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A file can contain at most " + MAX_ROWS + " questions");
        }

        List<ImportError> errors = new ArrayList<>();
        List<Question> toSave = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int total = 0;
        int duplicates = 0;

        for (int i = start; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            if (row.stream().allMatch(s -> s == null || s.isBlank())) continue;
            total++;
            try {
                String categoryName = cell(row, 0);
                Category category = categories.get(categoryName.toLowerCase());
                if (category == null) {
                    throw new IllegalArgumentException("Category not found: \"" + categoryName + "\"");
                }
                String subName = cell(row, 1).isBlank() ? DEFAULT_SUB_CATEGORY : cell(row, 1);
                if (subName.length() > 255) {
                    throw new IllegalArgumentException("The sub category name is longer than 255 characters");
                }
                Question q = buildQuestion(row);

                String key = subKey(category.getId(), subName);
                SubCategory sub = subs.get(key);
                boolean isNew = sub == null;
                if (isNew) {
                    sub = new SubCategory();
                    sub.setCategory(category);
                    sub.setName(subName);
                }

                String duplicateKey = key + "|" + q.getText().toLowerCase();
                boolean duplicate = !seen.add(duplicateKey)
                        || (sub.getId() != null
                        && questionRepo.existsBySubCategoryIdAndTextIgnoreCase(sub.getId(), q.getText()));
                if (duplicate) {
                    duplicates++;
                    continue;
                }
                if (isNew) {
                    subs.put(key, sub);
                }
                if (sub.getId() == null) {
                    newSubs.add(sub);
                }
                q.setSubCategory(sub);
                toSave.add(q);
            } catch (IllegalArgumentException e) {
                errors.add(new ImportError(i + 1, e.getMessage()));
            }
        }

        if (!dryRun) {
            subCategoryRepo.saveAll(newSubs);
            questionRepo.saveAll(toSave);
        }
        return new ImportResult(total, toSave.size(), duplicates, newSubs.size(), errors, dryRun);
    }

    // columns: category, sub category, question, option A, B, C, D, correct
    private Question buildQuestion(List<String> row) {
        String text = cell(row, 2);
        if (text.isBlank()) {
            throw new IllegalArgumentException("The question text is empty");
        }
        int correctIndex = switch (cell(row, 7).toUpperCase()) {
            case "A", "1" -> 0;
            case "B", "2" -> 1;
            case "C", "3" -> 2;
            case "D", "4" -> 3;
            default -> throw new IllegalArgumentException("The correct answer must be A, B, C or D");
        };
        if (cell(row, 3 + correctIndex).isBlank()) {
            throw new IllegalArgumentException("The correct answer points to an empty option");
        }

        Question q = new Question();
        q.setText(text);
        int optionCount = 0;
        for (int k = 0; k < 4; k++) {
            String optionText = cell(row, 3 + k);
            if (optionText.isBlank()) continue;
            if (optionText.length() > 255) {
                throw new IllegalArgumentException("Option " + (char) ('A' + k) + " is longer than 255 characters");
            }
            QuizOption o = new QuizOption();
            o.setText(optionText);
            o.setCorrect(k == correctIndex);
            q.addOption(o);
            optionCount++;
        }
        if (optionCount < 2) {
            throw new IllegalArgumentException("A question needs at least 2 options");
        }
        return q;
    }

    private String subKey(Long categoryId, String subName) {
        return categoryId + "|" + subName.trim().toLowerCase();
    }

    private String cell(List<String> row, int index) {
        return index < row.size() && row.get(index) != null ? row.get(index).trim() : "";
    }

    private List<List<String>> readCsv(MultipartFile file) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.parse(reader)) {
            for (CSVRecord record : parser) {
                List<String> cells = new ArrayList<>();
                record.forEach(cells::add);
                rows.add(cells);
            }
        }
        if (!rows.isEmpty() && !rows.get(0).isEmpty() && rows.get(0).get(0).startsWith("\uFEFF")) {
            rows.get(0).set(0, rows.get(0).get(0).substring(1));
        }
        return rows;
    }

    private List<List<String>> readXlsx(MultipartFile file) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int r = 0; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                List<String> cells = new ArrayList<>();
                for (int c = 0; c < COLUMNS; c++) {
                    Cell cell = row == null ? null : row.getCell(c);
                    cells.add(cell == null ? "" : formatter.formatCellValue(cell));
                }
                rows.add(cells);
            }
        }
        return rows;
    }
}