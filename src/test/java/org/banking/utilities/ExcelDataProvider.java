package org.banking.utilities;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import org.testng.annotations.DataProvider;
import org.banking.constants.TestConstants;
import java.io.IOException;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * TestNG DataProvider implementation that reads test data from an Excel (.xlsx) file.
 *
 * Usage: annotate tests with
 * @Test(dataProvider = "excelData", dataProviderClass = ExcelDataProvider.class)
 * The provider will look for a sheet with the same name as the test method. The first row
 * is expected to contain header names; subsequent rows are data rows. Each provided
 * row is returned as a Map<String,String> where keys are header names.
 */
public class ExcelDataProvider {

    private static final String DEFAULT_TESTDATA_PATH = "src/test/resources/testdata.xlsx";

    @DataProvider(name = "excelData")
    public static Object[][] excelData(Method testMethod) {
        String sheetName = testMethod.getName();
        File file = new File(DEFAULT_TESTDATA_PATH);

        if (!file.exists()) {
            // create a sample Excel file with basic sheets so tests can run immediately
            try {
                createSampleTestDataFile(file);
            } catch (Exception e) {
                // If creation fails, fallback to empty map
                e.printStackTrace();
                return new Object[][]{{new HashMap<String, String>()}};
            }
        }

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                return new Object[][]{{new HashMap<String, String>()}};
            }

            Iterator<Row> rowItr = sheet.iterator();
            if (!rowItr.hasNext()) {
                return new Object[][]{{new HashMap<String, String>()}};
            }

            // Read header row
            Row headerRow = rowItr.next();
            List<String> headers = new ArrayList<>();
            for (Cell c : headerRow) {
                headers.add(c.getStringCellValue().trim());
            }

            List<Object[]> rows = new ArrayList<>();
            while (rowItr.hasNext()) {
                Row r = rowItr.next();
                Map<String, String> map = new HashMap<>();
                for (int i = 0; i < headers.size(); i++) {
                    Cell cell = r.getCell(i);
                    String val = "";
                    if (cell != null) {
                        switch (cell.getCellType()) {
                            case STRING:
                                val = cell.getStringCellValue();
                                break;
                            case NUMERIC:
                                // remove .0 for whole numbers
                                double d = cell.getNumericCellValue();
                                if (d == Math.floor(d)) {
                                    val = String.valueOf((long) d);
                                } else {
                                    val = String.valueOf(d);
                                }
                                break;
                            case BOOLEAN:
                                val = String.valueOf(cell.getBooleanCellValue());
                                break;
                            case FORMULA:
                                val = cell.getStringCellValue();
                                break;
                            default:
                                val = cell.toString();
                        }
                        val = val.trim();
                    }
                    map.put(headers.get(i), val);
                }
                rows.add(new Object[]{map});
            }

            if (rows.isEmpty()) {
                return new Object[][]{{new HashMap<String, String>()}};
            }

            return rows.toArray(new Object[0][]);

        } catch (Exception e) {
            e.printStackTrace();
            return new Object[][]{{new HashMap<String, String>()}};
        }
    }

    private static void createSampleTestDataFile(File file) throws Exception {
        // Ensure parent directories exist
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) throw new IOException("Could not create directories: " + parent.getAbsolutePath());
        }

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            // loginAsAdmin sheet
            org.apache.poi.ss.usermodel.Sheet s1 = wb.createSheet("loginAsAdmin");
            org.apache.poi.ss.usermodel.Row h1 = s1.createRow(0);
            h1.createCell(0).setCellValue("emailId");
            h1.createCell(1).setCellValue("password");
            org.apache.poi.ss.usermodel.Row r1 = s1.createRow(1);
            r1.createCell(0).setCellValue(TestConstants.ADMIN_EMAIL);
            r1.createCell(1).setCellValue(TestConstants.ADMIN_PASSWORD);

            // fund transfer happy path
            org.apache.poi.ss.usermodel.Sheet s2 = wb.createSheet("shouldTransferFundsSuccessfully");
            org.apache.poi.ss.usermodel.Row h2 = s2.createRow(0);
            h2.createCell(0).setCellValue("fromAccount");
            h2.createCell(1).setCellValue("toAccount");
            h2.createCell(2).setCellValue("amount");
            org.apache.poi.ss.usermodel.Row r2 = s2.createRow(1);
            r2.createCell(0).setCellValue("0600140000007");
            r2.createCell(1).setCellValue("0600140000008");
            r2.createCell(2).setCellValue("1000");

            // negative amount
            org.apache.poi.ss.usermodel.Sheet s3 = wb.createSheet("shouldRejectNegativeAmount");
            org.apache.poi.ss.usermodel.Row h3 = s3.createRow(0);
            h3.createCell(0).setCellValue("fromAccount");
            h3.createCell(1).setCellValue("toAccount");
            h3.createCell(2).setCellValue("amount");
            org.apache.poi.ss.usermodel.Row r3 = s3.createRow(1);
            r3.createCell(0).setCellValue("0600140000007");
            r3.createCell(1).setCellValue("0600140000008");
            r3.createCell(2).setCellValue("-500");

            // insufficient balance
            org.apache.poi.ss.usermodel.Sheet s4 = wb.createSheet("shouldRejectIfInsufficientBalance");
            org.apache.poi.ss.usermodel.Row h4 = s4.createRow(0);
            h4.createCell(0).setCellValue("fromAccount");
            h4.createCell(1).setCellValue("toAccount");
            h4.createCell(2).setCellValue("amount");
            org.apache.poi.ss.usermodel.Row r4 = s4.createRow(1);
            r4.createCell(0).setCellValue("0600140000007");
            r4.createCell(1).setCellValue("0600140000008");
            r4.createCell(2).setCellValue("9999999999");

            // invalid accounts
            org.apache.poi.ss.usermodel.Sheet s5 = wb.createSheet("shouldRejectInvalidAccounts");
            org.apache.poi.ss.usermodel.Row h5 = s5.createRow(0);
            h5.createCell(0).setCellValue("fromAccount");
            h5.createCell(1).setCellValue("toAccount");
            h5.createCell(2).setCellValue("amount");
            org.apache.poi.ss.usermodel.Row r5 = s5.createRow(1);
            r5.createCell(0).setCellValue("0000");
            r5.createCell(1).setCellValue("9999");
            r5.createCell(2).setCellValue("100");

            // Basic user flows sheets (minimal)
            org.apache.poi.ss.usermodel.Sheet s6 = wb.createSheet("UserCreation");
            org.apache.poi.ss.usermodel.Row h6 = s6.createRow(0);
            h6.createCell(0).setCellValue("firstName");
            h6.createCell(1).setCellValue("lastName");
            h6.createCell(2).setCellValue("emailId");
            h6.createCell(3).setCellValue("contactNumber");
            h6.createCell(4).setCellValue("password");
            org.apache.poi.ss.usermodel.Row r6 = s6.createRow(1);
            r6.createCell(0).setCellValue(TestConstants.USER_FIRST_NAME);
            r6.createCell(1).setCellValue(TestConstants.USER_LAST_NAME);
            r6.createCell(2).setCellValue(TestConstants.USER_EMAIL);
            r6.createCell(3).setCellValue(TestConstants.USER_CONTACT);
            r6.createCell(4).setCellValue(TestConstants.USER_PASSWORD);

            // write out file
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
    }
}

