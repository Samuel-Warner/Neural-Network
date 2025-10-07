package dataProcessing;
// Built-in libraries
import java.io.*;
import java.util.ArrayList;

// Imported libraries
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;

// Custom libraries
import general.Nameable;

public class ExcelLoader implements Nameable{
	/**Class used to retrieve data from an excel spread sheet.
	 * @author F225835*/
	private static final String FILE_PATH = "rawData/";
	private String fileName;
	private int sheetNumber;
	private ArrayList<String> columnInputNames;
	private ArrayList<Integer> columnInputXPos;
	private ArrayList<String> columnOutputNames;
	private ArrayList<Integer> columnOutputXPos;
	/**Constructor for class ExcelLoader.
	 * @param file - String, file to load from, name of related DataSet.*/
	public ExcelLoader(String file) {
		this.fileName = file;
		this.columnInputNames = new ArrayList<String>();
		this.columnInputXPos = new ArrayList<Integer>();
		this.columnOutputNames = new ArrayList<String>();
		this.columnOutputXPos = new ArrayList<Integer>();
		sheetNumber = 0;
	}
	/**Specifies that a column should be read as an input with a specific 
	 * column.
	 * @param columnName - String, the name of the column to read (doesn't 
	 * have to be equal to the column name in Excel).
	 * @param columnPos - int, the position in the Excel spreadsheet that the 
	 * information is expected to be found.*/
	public void addInputColumn(String columnName, int columnPos) {
		columnInputNames.add(columnName);
		columnInputXPos.add(columnPos);
	}
	/**Specifies that a column should be read as an output with a specific 
	 * column.
	 * @param columnName - String, the name of the column to read (doesn't 
	 * have to be equal to the column name in Excel).
	 * @param columnPos - int, the position in the Excel spreadsheet that the 
	 * information is expected to be found.*/
	public void addOutputColumn(String columnName, int columnPos) {
		columnOutputNames.add(columnName);
		columnOutputXPos.add(columnPos);
	}
	/**Loads the spreadsheet and uses it to create a DataSet object which 
	 * is returned.
	 * @return DataSet, generated from Excel spreadsheet.
	 * @throws IOException, file could not be read.*/
	public DataSet load() throws IOException {
		DataSet DS = new DataSet(this.fileName, columnInputNames.size(), columnOutputNames.size());
		FileInputStream file = new FileInputStream(new File(FILE_PATH+this.fileName+".xlsx"));
		XSSFWorkbook workbook = new XSSFWorkbook(file);
		Sheet sheet = workbook.getSheetAt(sheetNumber);
		float[] dataInput = new float[columnInputNames.size()];
		int inputPtr = 0;
		float[] dataOutput = new float[columnOutputNames.size()];
		int outputPtr = 0;
		for (Row row : sheet) {
			dataInput = new float[columnInputNames.size()];
			inputPtr = 0;
			dataOutput = new float[columnOutputNames.size()];
			outputPtr = 0;
		    for (Cell cell : row) {
		    	float info = Float.NaN;
		        switch (cell.getCellType()) {
		            case NUMERIC:
		            	info = (float)cell.getNumericCellValue(); 
		            	break;
		            case FORMULA:
		            	info = (float)cell.getNumericCellValue();
		            	break;
		            default: break;
		        }
		        if(!Float.isNaN(info)) {
		        	for(int pos :this.columnInputXPos) {
		        		if(pos == cell.getColumnIndex()) {
		        			dataInput[inputPtr] = info;
		        			++inputPtr;
		        			break;
		        		}
		        	}
		        	for(int pos :this.columnOutputXPos) {
		        		if(pos == cell.getColumnIndex()) {
		        			dataOutput[outputPtr] = info;
		        			++outputPtr;
		        			break;
		        		}
		        	}
		        }
		    }
		    if(outputPtr == DS.getOutputSize() && inputPtr == DS.getInputSize()) {
			    DS.addEntry(dataInput, dataOutput);
		    }
		}
		workbook.close();
		String[] headers = new String[this.columnInputNames.size()];
		for(int i=0; i<this.columnInputNames.size(); i++) {
			headers[i] = this.columnInputNames.get(i);
		}
		DS.setInputHeaders(headers);
		headers = new String[this.columnOutputNames.size()];
		for(int i=0; i<this.columnOutputNames.size(); i++) {
			headers[i] = this.columnOutputNames.get(i);
		}
		DS.setOutputHeaders(headers);
		return DS;
	}
	/**@param sheetNumber - int, spreadsheet to read from.*/
	public void setSheetNumber(int sheetNumber) {
		this.sheetNumber = sheetNumber;
	}
	/**@return String, name of excel file.*/
	@Override
	public String getName() {return this.fileName;}
	/**Test code to create a DataSet.*/
	public static void main(String[] args) throws Exception {
		ExcelLoader EL = new ExcelLoader("FEHDataStudent");
		EL.addInputColumn("AREA", 0);
		EL.addInputColumn("BFIHOST", 1);
		EL.addInputColumn("FARL", 2);
		EL.addInputColumn("FPEXT", 3);
		EL.addInputColumn("LDP", 4);//
		EL.addInputColumn("PROPWET", 5);
		EL.addInputColumn("RMED-1D", 6);
		//EL.addInputColumn("SAAR", 7);//
		EL.addOutputColumn("Index flood", 8);
		DataSet DS = EL.load();
		DS.save();
	}
}
