package dataProcessing;

// Built-in classes
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

// Imported classes
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**Class used to save headers and data to an excel spreadsheet.
 * @author F225835*/
public class ExcelSaver {
	/**Constructor, saves data to excel spreadsheet
	 * @param headers - String[] headers of the excel spread sheet.
	 * @param data - float[][] data to save to excel.
	 * @throws IOException, inable to save to file.*/
	public ExcelSaver(String[] headers, float[][] data) throws IOException {
		FileInputStream file = new FileInputStream(new File("OutputData.xlsx"));
		XSSFWorkbook workbook = new XSSFWorkbook(file);
		Sheet sheet = workbook.getSheetAt(0);
		Row headerRow = sheet.createRow(0);
		for(int i=0; i<headers.length; i++) {
			Cell cell = headerRow.createCell(i);
			cell.setCellValue(headers[i]);
		}
		if(data != null) {
			for(int i=0; i<data.length; i++) {
				Row row = sheet.createRow(i+1);
				if(data[i] != null) {
					for(int j=0 ;j<data[i].length; j++) {
						Cell cell = row.createCell(j);
						cell.setCellValue(data[i][j]);
					}
				}
				
			}
		}
		try (FileOutputStream outputStream = new FileOutputStream("OutputData.xlsx")) {
            workbook.write(outputStream);
        }
		workbook.close();
	}
}
