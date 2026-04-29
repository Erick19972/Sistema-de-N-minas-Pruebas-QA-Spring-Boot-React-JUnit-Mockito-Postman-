package rh.core.utils;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Optional;

public class ReadFilePMO extends ReadFileDMO {

    public boolean palabraSeEncuentraEnArreglo( String palabra) {
        return Arrays.asList(SIN_VALIDAR).contains(palabra.toUpperCase());
    }

    public String getStringValue( Cell cell ){
        switch(cell.getCellType()){
            case CellType.STRING:
                return cell.getStringCellValue().trim();
            case CellType.NUMERIC:
                double value = cell.getNumericCellValue();
                return value + "";
            default:
                return "";
        }
    }

    public Workbook getExcelFileData( FileInputStream fis, String fileName ) throws Exception{

        //Create Workbook instance for xlsx/xls file input stream

        if(fileName.toLowerCase().endsWith("xlsx")){
            return new XSSFWorkbook(fis);
        }else if(fileName.toLowerCase().endsWith("xls")){
            return new HSSFWorkbook(fis);
        }else {
            throw new Exception("Archivo Incompatible");
        }

    }

    public Workbook getExcelFileData(InputStream is, String fileName) {
        try {
            if (fileName.toLowerCase().endsWith(".xlsx")) {
                return new org.apache.poi.xssf.usermodel.XSSFWorkbook(is);
            } else {
                return new org.apache.poi.hssf.usermodel.HSSFWorkbook(is);
            }
        } catch (Exception e) {
            throw new RuntimeException("No se pudo leer el archivo Excel: " + e.getMessage(), e);
        }
    }



}
