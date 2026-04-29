package rh.core.utils;

import java.io.FileInputStream;
import java.util.*;

import org.apache.poi.ss.usermodel.*;

import rh.core.persistence.model.CatEmpleadoBase;
import rh.core.persistence.model.TEFiliacionEntity;

public class ReadFile_Empleados extends ReadFilePMO {



    
    public List<TEFiliacionEntity> descriptionTeFiliacionProcess() {

        String RFC = "";
        String CURP = "";
        String NOMBRE = "";
        String AP_PATERNO = "";
        String AP_MATERNO = "";
        String CTA_CLABE = "";
        String BANCO = "";
        String NumeroEmpleado = "";
        String CASADO = "Casado";
        int GENERO = 0;

        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\CATALOGO DE EMPLEADOS BASE PARA NOMINA.xlsx";
            FileInputStream fis = new FileInputStream(fileName);
            List<TEFiliacionEntity> lstTeFiliacion = new ArrayList<TEFiliacionEntity>();

            Workbook workbook = getExcelFileData(fis, fileName);

            // Get the number of sheets in the xlsx file
            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            // loop through each of the sheets
            for (int i = 0; i < numberOfSheets; i++) {

                // Get the nth sheet from the workbook
                Sheet sheet = workbook.getSheetAt(i);

                // every sheet has rows, iterate over them
                String sheetName = sheet.getSheetName();
                Iterator<Row> rowIterator = sheet.iterator();

                int rowNumber = 1;
                while (rowIterator.hasNext()) {

                    if (rowNumber > 4) {
                        Row row = rowIterator.next();
                        Iterator<Cell> cellIterator = row.cellIterator();

                        int cellNumber = 1;
                        while (cellIterator.hasNext()) {
                            Cell cell = cellIterator.next();
                            // System.out.print("|"+getStringValue(cell));
                            // if (cellNumber == CELL_VALUE) {

                            if (cellNumber == 4) { // RFC
                                RFC = getStringValue(cell);
                            } else if (cellNumber == 5) { // CURP
                                CURP = getStringValue(cell);
                            } else if (cellNumber == 6) { // NOMBRE
                                NOMBRE = getStringValue(cell);
                            } else if (cellNumber == 7) { // PATERNO
                                AP_PATERNO = getStringValue(cell);
                            } else if (cellNumber == 8) { // MATERNO
                                AP_MATERNO = getStringValue(cell);
                            } else if (cellNumber == 25) {
                                CTA_CLABE = getStringValue(cell);
                            } else if (cellNumber == 26) {
                                BANCO = getStringValue(cell);
                            } else if (cellNumber == 2) {
                                NumeroEmpleado = getStringValue(cell);
                            }
                            // }

                            cellNumber++;

                        }
                        if (CURP.length() > 10) {
                            String tmp = CURP.substring(0, 11);
                            if (tmp.endsWith("H")) {
                                GENERO = 5;
                            } else {
                                GENERO = 6;
                            }
                        }

                        TEFiliacionEntity teFiliacion = new TEFiliacionEntity(RFC, CURP, NOMBRE, AP_PATERNO, AP_MATERNO,
                                GENERO);
                        teFiliacion.setCuentaClabe(CTA_CLABE);
                        teFiliacion.setBanco(BANCO);
                        // teFiliacion.setNumeroEmpleado(NumeroEmpleado);
                        lstTeFiliacion.add(teFiliacion);

                    }
                    rowNumber++;

                } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);

                // Percepcion percepcion = new Percepcion(CODIGO_ESTATAL, CODIGO_FEDERAL,
                // DESCRIPCION, TIPO, PERIODICIDAD, GRAVA_ISR, FORMULA);

            } // end of sheets for loop

            // close file input stream
            fis.close();

            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println("NUMERO DE HOJAS: " + numberOfSheets + " ");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");

            return lstTeFiliacion;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public List<CatEmpleadoBase> getEmpleadosFechas() {

        String RFC = "";
        String NumeroEmpleado = "";
        String tipoNomina = "";

        String fechaSep = "";
        String fechaAlta = "";
        String fechaBaja = "";
        String fechaQuinquenio = "";
        String rfcAnterior = "";

        String isttezac = "";
      
        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\BUROFILE.xlsx";
            FileInputStream fis = new FileInputStream(fileName);
            List<CatEmpleadoBase> lstTeFiliacion = new ArrayList<CatEmpleadoBase>();

            Workbook workbook = getExcelFileData(fis, fileName);

            // Get the number of sheets in the xlsx file
            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            // loop through each of the sheets
            for (int i = 0; i < numberOfSheets; i++) {

                // Get the nth sheet from the workbook
                Sheet sheet = workbook.getSheetAt(i);

                // every sheet has rows, iterate over them
                String sheetName = sheet.getSheetName();
                Iterator<Row> rowIterator = sheet.iterator();

                int rowNumber = 1;
                while (rowIterator.hasNext()) {


                        Row row = rowIterator.next();
                        Iterator<Cell> cellIterator = row.cellIterator();
                        //isttezac = "";

                        int cellNumber = 1;
                        while (cellIterator.hasNext()) {
                            Cell cell = cellIterator.next();
                            //System.out.print("|"+getStringValue(cell));
                            //if (cellNumber == CELL_VALUE) {

                              if (cellNumber == 1) { // tipo nomina
                                    tipoNomina = getStringValue(cell);
                              } else if (cellNumber == 5) { // RFC
                                    RFC = getStringValue(cell);
                                } else if (cellNumber == 4) { // CURP
                                    rfcAnterior = getStringValue(cell);
                                } else if(cellNumber == 3 ){
                                    NumeroEmpleado =  getStringValue(cell);
                            /*     } else if(cellNumber == 13 ){
                                    fechaSep =  getStringValue(cell);
                                } else if(cellNumber == 14 ){
                                    fechaAlta =  getStringValue(cell);
                                } else if(cellNumber == 15 ){
                                    fechaBaja =  getStringValue(cell);
                                } else if(cellNumber == 16 ){
                                    fechaQuinquenio =  getStringValue(cell); */
                                } else if(cellNumber == 2 ){
                                    isttezac =  getStringValue(cell);
                                //    System.out.println("isttezac "+isttezac );
                                }
                            //}

                            cellNumber++;

                        }
                        
                        if(!RFC.isEmpty() && !RFC.equals("RFCEMP,C,13")  && !NumeroEmpleado.isEmpty()){
                            CatEmpleadoBase emple = new CatEmpleadoBase();
                            emple.setRFC(RFC);
                        //    emple.setTipoNomina(tipoNomina);
                            //NumeroEmpleado = Integer.parseInt(NumeroEmpleado) + "" ;
                            emple.setNumeroEmpleado(NumeroEmpleado);
                            emple.setIsttezac(isttezac);
                        /*    emple.setFechaSep(fechaSep);
                            emple.setFechaAlta(fechaAlta);
                            emple.setFechaBaja(fechaBaja);
                            emple.setFechaQuinquenio(fechaQuinquenio);
                            emple.setRfcAnterior(rfcAnterior);
                            */

                           System.out.println(emple.toString());

                            lstTeFiliacion.add(emple);
                        }

                
                    rowNumber++;
                    

                } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);

                // Percepcion percepcion = new Percepcion(CODIGO_ESTATAL, CODIGO_FEDERAL,
                // DESCRIPCION, TIPO, PERIODICIDAD, GRAVA_ISR, FORMULA);

            } // end of sheets for loop

            // close file input stream
            fis.close();

            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println("NUMERO DE HOJAS: " + numberOfSheets + " ");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");

            return lstTeFiliacion;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public List<CatEmpleadoBase> getEmpleadosFechas02() {

        String RFC = "";
        String NumeroEmpleado = "";
        String tipoNomina = "";
        String claveFederal = "";
        String puesto = "";
        String categoria = "";

        String fechaSep = "";
        String fechaAlta = "";
        String fechaBaja = "";
        String fechaQuinquenio = "";
        String rfcAnterior = "";

        String isttezac = "";

        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\BUROFILE_02.xlsx";
            FileInputStream fis = new FileInputStream(fileName);
            List<CatEmpleadoBase> lstTeFiliacion = new ArrayList<CatEmpleadoBase>();

            Workbook workbook = getExcelFileData(fis, fileName);

            // Get the number of sheets in the xlsx file
            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            // loop through each of the sheets
            for (int i = 0; i < numberOfSheets; i++) {

                // Get the nth sheet from the workbook
                Sheet sheet = workbook.getSheetAt(i);

                // every sheet has rows, iterate over them
                String sheetName = sheet.getSheetName();
                Iterator<Row> rowIterator = sheet.iterator();

                int rowNumber = 1;
                while (rowIterator.hasNext()) {

                    Row row = rowIterator.next();
                    Iterator<Cell> cellIterator = row.cellIterator();
                    // isttezac = "";

                    int cellNumber = 1;
                    while (cellIterator.hasNext()) {
                        Cell cell = cellIterator.next();
                        // System.out.print("|"+getStringValue(cell));
                        // if (cellNumber == CELL_VALUE) {

                        if (cellNumber == 1) { // tipo nomina
                            tipoNomina = getStringValue(cell);
                        } else if (cellNumber == 2) {
                            NumeroEmpleado = getStringValue(cell);
                        }  else if (cellNumber == 3) { // RFC
                            RFC = getStringValue(cell);
                        } else if (cellNumber == 4) {
                            fechaSep = getStringValue(cell);
                        }  else if (cellNumber == 5) {
                            fechaAlta = getStringValue(cell);
                        } else if (cellNumber == 6) {
                            fechaBaja = getStringValue(cell);
                        } else if (cellNumber == 7 ) {
                            fechaQuinquenio  = getStringValue(cell);
                        } else if (cellNumber == 8 ) {
                            isttezac = getStringValue(cell);

                        } /*
                           * else if(cellNumber == 16 ){
                           * fechaQuinquenio = getStringValue(cell);
                           * } else if(cellNumber == 2 ){
                           * isttezac = getStringValue(cell);
                           */
                        // System.out.println("isttezac "+isttezac );
                        // }
                        // }

                        cellNumber++;

                    }

                    if (!RFC.isEmpty() && !RFC.equals("RFCEMP,C,13") && !NumeroEmpleado.isEmpty()) {
                        CatEmpleadoBase emple = new CatEmpleadoBase();
                        emple.setRFC(RFC);
                        // emple.setTipoNomina(tipoNomina);
                        // NumeroEmpleado = Integer.parseInt(NumeroEmpleado) + "" ;
                        emple.setNumeroEmpleado(NumeroEmpleado);
                        //emple.setCategoria( (categoria.equals("*")? "" : categoria));
                        //emple.setPuesto(puesto);
                        //emple.setClaveFederal(claveFederal);

                        emple.setFechaSep(fechaSep);
                        emple.setFechaAlta(fechaAlta);
                        emple.setFechaBaja(fechaBaja);
                        emple.setFechaQuinquenio(fechaQuinquenio);
                        //emple.setRfcAnterior(rfcAnterior);
                        emple.setIsttezac(isttezac);

                        System.out.println(emple.toString());

                        lstTeFiliacion.add(emple);
                    }

                    rowNumber++;

                } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);

                // Percepcion percepcion = new Percepcion(CODIGO_ESTATAL, CODIGO_FEDERAL,
                // DESCRIPCION, TIPO, PERIODICIDAD, GRAVA_ISR, FORMULA);

            } // end of sheets for loop

            // close file input stream
            fis.close();

            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println("NUMERO DE HOJAS: " + numberOfSheets + " ");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");

            return lstTeFiliacion;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

 public List<CatEmpleadoBase> getEmpleadosBuroFile(String id) {

        String RFC = "";
        String NumeroEmpleado = "";

        String nombreEmpleado = "";
        String apellidoMaEmpleado = "";
        String apellidoPaEmpleado = "";
        String curp = "";
        String sexo = "";

        String tipoNomina = "";
        String claveFederal = "";
        String puesto = "";
        String categoria = "";

        String fechaSep = "";
        String fechaAlta = "";
        String fechaBaja = "";
        String fechaQuinquenio = "";
        String rfcAnterior = "";

        String cct = "";
        String nombreCct = "";
        String tipoCct ="";
        String regionCct = "";
        String nss = "";

        String clabe="";
        String banco = ""; 
        String codigoPostal = ""; 

        String isttezac = "";

        String objetivo = "";
        String proyecto = "";
        String programa = "";
        String subPrograma = "";
        String componente = "";
        String actividad = "";
        String unid = "";

        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\BUROFILE\\BUROFILE."+id+".xlsx";
            FileInputStream fis = new FileInputStream(fileName);
            List<CatEmpleadoBase> lstTeFiliacion = new ArrayList<CatEmpleadoBase>();

            Workbook workbook = getExcelFileData(fis, fileName);

            // Get the number of sheets in the xlsx file
            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            int totalColumnas = 1;
            // loop through each of the sheets
            for (int i = 0; i < numberOfSheets; i++) {

                // Get the nth sheet from the workbook
                Sheet sheet = workbook.getSheetAt(i);

                // every sheet has rows, iterate over them
                String sheetName = sheet.getSheetName();
                Iterator<Row> rowIterator = sheet.iterator();

                int rowNumber = 1;
                while (rowIterator.hasNext()) {

                    Row row = rowIterator.next();
                    Iterator<Cell> cellIterator = row.cellIterator();
                    // isttezac = "";
                    
                    if (rowNumber == 1) {
                        
                    int cellNumber = 1;
                    while (cellIterator.hasNext()) {
                        Cell cell = cellIterator.next();
                        // System.out.print("|"+getStringValue(cell));
                        // if (cellNumber == CELL_VALUE) {

                        
                        cellNumber++;

                    }
                    System.out.println("MXX CEL "+ cellNumber);
                    totalColumnas = cellNumber;

                } else {

                    // Asumiendo que 'row' es tu objeto Row y 'colCount' es el número total de columnas

                    categoria = "";
                    for (int colIndex = 0; colIndex < totalColumnas; colIndex++) {
                        Cell cell = null;
                        String cellValue = null;
                        try {
                            cell = row.getCell(colIndex); // Intentar obtener la celda
                            if (cell == null || cell.getCellType() == CellType.BLANK) {
                                // Manejar celda vacía (null o tipo BLANK)
                                System.out.println("Celda en blanco/no existente en el índice " + colIndex);
                                cellValue = "";
                            } else {
                                // Procesar celda con contenido
                                cellValue = getStringValue(cell);
                                //System.out.println("Valor de celda: " + cellValue);

                                if (colIndex == 24) { // tipo nomina
                                    tipoNomina = cellValue;
                                    System.out.println("Valor de tipoNomina: " + cellValue);
                                } else if (colIndex == 2) {
                                    NumeroEmpleado = cellValue;
                                }  else if (colIndex == 3) { // RFC
                                    rfcAnterior = cellValue;
                                }  else if (colIndex == 4) { // 
                                    RFC = cellValue;
                                }  else if (colIndex == 25) { // puesto
                                    puesto = cellValue;
                                    System.out.println("Valor de puesto: " + cellValue);
                                }  else if (colIndex == 42) { // claveFederal
                                    claveFederal = cellValue;
                                    System.out.println("Valor de claveFederal: " + cellValue);
                                }  else if (colIndex == 9) { // categoria
                                    categoria = cellValue;
                                    System.out.println("Valor de categoria: " + cellValue);
                                }  else if (colIndex == 8) { // 
                                    sexo = cellValue;
                                } else if (colIndex == 12) {
                                    fechaSep = cellValue;
                                }  else if (colIndex == 13) {
                                    fechaAlta = cellValue;
                                } else if (colIndex == 14) {
                                    fechaBaja = cellValue;
                                } else if (colIndex == 15 ) {
                                    fechaQuinquenio  = cellValue;
                                } else if (colIndex == 26 ) {
                                    cct = cellValue;
                                } else if (colIndex == 27 ) {
                                    nombreCct = cellValue;  
                                } else if (colIndex == 32 ) {
                                    tipoCct = cellValue;
                                } else if (colIndex == 33 ) {
                                    regionCct = cellValue;            
                                } else if (colIndex == 57 ) {  // objetivo
                                    objetivo = cellValue;            
                                } else if (colIndex == 58 ) {  // subprograma
                                    subPrograma = cellValue;            
                                } else if (colIndex == 59 ) {  // programa
                                    programa = cellValue;            
                                } else if (colIndex == 60 ) {  // proy
                                    proyecto = cellValue;            
                                } else if (colIndex == 61 ) {  // componente
                                    componente = cellValue;            
                                } else if (colIndex == 62 ) {  // actividad
                                    actividad = cellValue;            
                                } else if (colIndex == 63 ) {  // unid
                                    unid = cellValue;            
                                } else if (colIndex == 98 ) {
                                    isttezac = cellValue;
                                } else if (colIndex == 95 ) {
                                    nss = cellValue;
                                } else if (colIndex == 72 ) {
                                    nombreEmpleado = cellValue;
                                } else if (colIndex == 73 ) {
                                    apellidoMaEmpleado = cellValue;
                                } else if (colIndex == 74 ) {
                                    apellidoPaEmpleado = cellValue;
                                    System.out.println("apellidoPaEmpleado" + apellidoPaEmpleado);
                                } else if (colIndex == 75 ) {
                                    curp = cellValue;
                                } else if (colIndex == 44 ) {
                                    banco = cellValue;         
                                } else if (colIndex == 100 ) {
                                    clabe = cellValue;     
                                } else if (colIndex == 105 ) {
                                    codigoPostal = cellValue;    
                                    System.out.println("codigoPostal" + codigoPostal);
                                } 

                            }
                        } catch (IllegalStateException e) {
                            // Esto puede ocurrir si cell es null y intentas llamar a getCellType()
                            System.out.println("Celda no existente o mal formada en el índice " + colIndex);
                        }
                    }
                    System.out.println("MXX CEL ***" );
                }

                    
                    if (!RFC.isEmpty() && !RFC.equals("RFCEMP,C,13") && !NumeroEmpleado.isEmpty()) {
                        CatEmpleadoBase emple = new CatEmpleadoBase();
                        emple.setRFC(RFC);
                        emple.setTipoNomina(tipoNomina);
                        // NumeroEmpleado = Integer.parseInt(NumeroEmpleado) + "" ;
                        emple.setNumeroEmpleado(NumeroEmpleado);
                        emple.setCategoria( (categoria.equals("*")? "" : categoria));
                        emple.setPuesto(puesto);
                        emple.setClaveFederal(claveFederal);
                        emple.setCURP(curp);
                        emple.setCentroTrabajo(cct);
                        emple.setNombreCct(nombreCct);
                        emple.setTipoCct(tipoCct);
                        emple.setRegionCct(regionCct);

                        emple.setNss(nss);
                        emple.setClabe(clabe);
                        emple.setBanco(banco);

                        emple.setNOMBRE(nombreEmpleado);
                        emple.setAP_MATERNO(apellidoMaEmpleado);
                        emple.setAP_PATERNO(apellidoPaEmpleado);

                        emple.setFechaSep(fechaSep);
                        emple.setFechaAlta(fechaAlta);
                        emple.setFechaBaja(fechaBaja);
                        emple.setFechaQuinquenio(fechaQuinquenio);
                        emple.setRfcAnterior(rfcAnterior);
                        emple.setIsttezac(isttezac);

                        emple.setCodigoPostal(codigoPostal);

                        emple.setProyecto(proyecto);
                        emple.setObjetivo(objetivo);
                        emple.setPrograma(programa);
                        emple.setSubPrograma(subPrograma);
                        emple.setComponente(componente);
                        emple.setActividad(actividad); 
                        emple.setUnid(unid); 

                        System.out.println(emple.toString());

                        lstTeFiliacion.add(emple);
                    } 

                    rowNumber++;

                } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);

                // Percepcion percepcion = new Percepcion(CODIGO_ESTATAL, CODIGO_FEDERAL,
                // DESCRIPCION, TIPO, PERIODICIDAD, GRAVA_ISR, FORMULA);

            } // end of sheets for loop

            // close file input stream
            fis.close();

            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println("NUMERO DE HOJAS: " + numberOfSheets + " ");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");

            return lstTeFiliacion;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public List<CatEmpleadoBase> getlistaEmpleados() {

        String RFC = "";
        String CURP = "";
        String NumeroEmpleado = "";
        String tipoNomina = "";

        String categoria = "";
        String puesto = "";
        String cveFed = "";

        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\CATALOGO DE EMPLEADOS BASE PARA NOMINA.xlsx";
            FileInputStream fis = new FileInputStream(fileName);
            List<CatEmpleadoBase> lstTeFiliacion = new ArrayList<CatEmpleadoBase>();

            Workbook workbook = getExcelFileData(fis, fileName);

            // Get the number of sheets in the xlsx file
            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            // loop through each of the sheets
            for (int i = 0; i < numberOfSheets; i++) {

                // Get the nth sheet from the workbook
                Sheet sheet = workbook.getSheetAt(i);

                // every sheet has rows, iterate over them
                String sheetName = sheet.getSheetName();
                Iterator<Row> rowIterator = sheet.iterator();

                int rowNumber = 1;
                while (rowIterator.hasNext()) {

                    if (rowNumber > 4) {
                        Row row = rowIterator.next();
                        Iterator<Cell> cellIterator = row.cellIterator();

                        int cellNumber = 1;
                        while (cellIterator.hasNext()) {
                            Cell cell = cellIterator.next();
                            // System.out.print("|"+getStringValue(cell));
                            // if (cellNumber == CELL_VALUE) {

                            if (cellNumber == 1) { // tipo nomina
                                tipoNomina = getStringValue(cell);
                            } else if (cellNumber == 4) { // RFC
                                RFC = getStringValue(cell);
                            } else if (cellNumber == 5) { // CURP
                                CURP = getStringValue(cell);
                            } else if (cellNumber == 2) {
                                NumeroEmpleado = getStringValue(cell);
                            } else if (cellNumber == 18) {
                                cveFed = getStringValue(cell);
                            } else if (cellNumber == 19) {
                                puesto = getStringValue(cell);
                            } else if (cellNumber == 20) {
                                categoria = getStringValue(cell);
                            }
                            // }

                            cellNumber++;

                        }

                        if (!RFC.isEmpty() && !CURP.isEmpty() && !CURP.equals("CURP") && !NumeroEmpleado.isEmpty()) {
                            CatEmpleadoBase emple = new CatEmpleadoBase();
                            emple.setRFC(RFC);
                            emple.setCURP(CURP);
                            emple.setTipoNomina(tipoNomina);
                            // NumeroEmpleado = Integer.parseInt(NumeroEmpleado) + "" ;
                            emple.setNumeroEmpleado(NumeroEmpleado);
                            emple.setClaveFederal(cveFed);
                            emple.setPuesto(puesto);
                            emple.setCategoria(categoria);

                            lstTeFiliacion.add(emple);
                        }

                    }
                    rowNumber++;

                } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);

                // Percepcion percepcion = new Percepcion(CODIGO_ESTATAL, CODIGO_FEDERAL,
                // DESCRIPCION, TIPO, PERIODICIDAD, GRAVA_ISR, FORMULA);

            } // end of sheets for loop

            // close file input stream
            fis.close();

            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println("NUMERO DE HOJAS: " + numberOfSheets + " ");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");

            return lstTeFiliacion;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    /*
     * public List<TabuladorBaseConPlan> tabuladorDataProces(){
     * 
     * try {
     * 
     * String fileName = "/home/rock/Descargas/TAB_BASE_202423_Con_Plan.xls";
     * FileInputStream fis = new FileInputStream(fileName);
     * Workbook workbook = getExcelFileData(fis, fileName);
     * 
     * int numberOfSheets = workbook.getNumberOfSheets();
     * 
     * System.out.println("NumberSheets: " + numberOfSheets);
     * 
     * List<TabuladorBaseConPlan> lisTabulador = new
     * ArrayList<TabuladorBaseConPlan>();
     * 
     * Map<Integer, String> mapPercepciones = new HashMap<>();
     * 
     * //loop through each of the sheets
     * for(int i=0; i < numberOfSheets; i++) {
     * 
     * //Get the nth sheet from the workbook
     * Sheet sheet = workbook.getSheetAt(i);
     * 
     * //every sheet has rows, iterate over them
     * String sheetName = sheet.getSheetName();
     * Iterator<Row> rowIterator = sheet.iterator();
     * 
     * int rowNumber = 1;
     * while (rowIterator.hasNext()) {
     * 
     * Row row = rowIterator.next();
     * Iterator<Cell> cellIterator = row.cellIterator();
     * 
     * int cellNumber = 1;
     * ClaveFederalCat cvefed = null;
     * PuestoCat puesto = null;
     * CategoriaCat categoria = null;
     * 
     * while (cellIterator.hasNext()) {
     * Cell cell = cellIterator.next();
     * 
     * if(rowNumber == 1 && cellNumber > 3) {
     * 
     * mapPercepciones.put(cellNumber, getStringValue(cell) );
     * 
     * }else if( rowNumber > 2 ) {
     * 
     * if (cellNumber == 1) {
     * cvefed = validaCveFed(cell);
     * } else if (cellNumber == 2) {
     * puesto = validaPuesto(cell);
     * } else if (cellNumber == 3) {
     * categoria = validaCategoria(cell);
     * } else if (cellNumber > 3) {
     * TabuladorBaseConPlan tab = validaMonto(cell, mapPercepciones.get(cellNumber),
     * cvefed, puesto, categoria);
     * if (tab != null) {
     * lisTabulador.add(tab);
     * }
     * }
     * }
     * 
     * cellNumber++;
     * 
     * }
     * 
     * rowNumber++;
     * 
     * }
     * 
     * }
     * 
     * fis.close();
     * return lisTabulador;
     * } catch (Exception e) {
     * e.printStackTrace();
     * return null;
     * }
     * 
     * }
     */


     public List<CatEmpleadoBase> getHbilitadoCctFile(String id) {
 
        String cct = "";
        String valorCct = "";
       
        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\cct-hab.xlsx";
            FileInputStream fis = new FileInputStream(fileName);
            List<CatEmpleadoBase> lstTeFiliacion = new ArrayList<CatEmpleadoBase>();

            Workbook workbook = getExcelFileData(fis, fileName);

            // Get the number of sheets in the xlsx file
            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            int totalColumnas = 1;
            // loop through each of the sheets
            for (int i = 0; i < numberOfSheets; i++) {

                // Get the nth sheet from the workbook
                Sheet sheet = workbook.getSheetAt(i);

                // every sheet has rows, iterate over them
                String sheetName = sheet.getSheetName();
                Iterator<Row> rowIterator = sheet.iterator();

                int rowNumber = 1;
                while (rowIterator.hasNext()) {

                    Row row = rowIterator.next();
                    Iterator<Cell> cellIterator = row.cellIterator();
                    // isttezac = "";
                    
                    if (rowNumber == 1) {
                        
                    int cellNumber = 1;
                    while (cellIterator.hasNext()) {
                        Cell cell = cellIterator.next();
                        cellNumber++;

                    }
                    System.out.println("MXX CEL "+ cellNumber);
                    totalColumnas = cellNumber;

                } else {

                    // Asumiendo que 'row' es tu objeto Row y 'colCount' es el número total de columnas

                    valorCct = "";
                    for (int colIndex = 0; colIndex < totalColumnas; colIndex++) {
                        Cell cell = null;
                        String cellValue = null;
                        try {
                            cell = row.getCell(colIndex); // Intentar obtener la celda
                            if (cell == null || cell.getCellType() == CellType.BLANK) {
                                // Manejar celda vacía (null o tipo BLANK)
                                System.out.println("Celda en blanco/no existente en el índice " + colIndex);
                                cellValue = "";
                            } else {
                                // Procesar celda con contenido
                                cellValue = getStringValue(cell);
                                if (colIndex == 1) { // tipo nomina
                                    cct = cellValue;
                                    System.out.println(" cct: " + cellValue);
                                } else if (colIndex == 2) {
                                    valorCct = cellValue;
                                    System.out.println(" valor cct: " + cellValue);
                                } 

                            }
                        } catch (IllegalStateException e) {
                            // Esto puede ocurrir si cell es null y intentas llamar a getCellType()
                            System.out.println("Celda no existente o mal formada en el índice " + colIndex);
                        }
                    }
                    System.out.println("MXX CEL ***" );
                }

                    
                    if (!cct.isEmpty() && !cct.equals("CCT,C,10") && !valorCct.isEmpty()) {
                        CatEmpleadoBase emple = new CatEmpleadoBase();
                        
                        emple.setCentroTrabajo(cct);
                        emple.setNombreCct(valorCct);
                        System.out.println(emple.toString());
                        lstTeFiliacion.add(emple);
                    } 

                    rowNumber++;

                } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);

                // Percepcion percepcion = new Percepcion(CODIGO_ESTATAL, CODIGO_FEDERAL,
                // DESCRIPCION, TIPO, PERIODICIDAD, GRAVA_ISR, FORMULA);

            } // end of sheets for loop

            // close file input stream
            fis.close();

            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println("NUMERO DE HOJAS: " + numberOfSheets + " ");
            System.out.println(
                    "*******************************************************************************************************");
            System.out.println(
                    "*******************************************************************************************************");

            return lstTeFiliacion;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

}
