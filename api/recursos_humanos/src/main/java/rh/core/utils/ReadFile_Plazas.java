package rh.core.utils;

import java.io.FileInputStream;
import java.util.*;

import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;

import rh.core.persistence.model.CatEmpleadoBase;
import rh.core.persistence.model.ClavesPuestosDivision;
import rh.core.persistence.model.DatosUnificacion;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.MotorNominaCentroTrabajoEntity;
import rh.core.persistence.model.NominaMotorCatPuestoEntity;
import rh.core.persistence.model.NominaMotorEmpladoPlazaEntity;
import rh.core.persistence.model.NominaMotorPlazaEntity;
import rh.core.persistence.model.TEFiliacionEntity;
import rh.core.persistence.repository.EmpleadoRepository;
import rh.core.persistence.repository.MotorNominaCentroTrabajoRepository;
import rh.core.persistence.repository.NominaMotorCatPuestoRepository;
import rh.core.persistence.repository.NominaMotorEmpleadoPlazaRepository;
import rh.core.persistence.repository.NominaMotorPlazaRepository;

public class ReadFile_Plazas extends ReadFilePMO {

    public List<CatEmpleadoBase> almacenaPlazasPuestosProcess() {

        String RFC = "";
        String CURP = "";
        String NOMBRE = "";
        String AP_PATERNO = "";
        String AP_MATERNO = "";
        int GENERO = 0;

        String centroTrabajo = "";
        String plaza = "";
        String clavePresupuestal = "";
        String codigoPago = "";
        String unidad = "";
        String subUnidad = "";
        String categoriPuesto = "";
        String horas = "";
        String conPlaza = "";

        String claveFederal = "";
        String puesto = "";
        String categoria = "";

        String nivel = "";
        String modelo = "";

        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        List<CatEmpleadoBase> lstlist = new ArrayList<CatEmpleadoBase>();

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\CATALOGO DE EMPLEADOS BASE PARA NOMINA.xlsx";
            FileInputStream fis = new FileInputStream(fileName);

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
                        CatEmpleadoBase rowEmp = new CatEmpleadoBase();
                        Iterator<Cell> cellIterator = row.cellIterator();
                        System.out.println("rowNumber ::: " + rowNumber);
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

                            } else if (cellNumber == 9) { // centroTrabajo
                                centroTrabajo = getStringValue(cell);
                            } else if (cellNumber == 10) { // plaza
                                plaza = getStringValue(cell);
                            } else if (cellNumber == 11) { // clavePresupuestal
                                clavePresupuestal = getStringValue(cell);
                            } else if (cellNumber == 12) { // codigoPago
                                codigoPago = getStringValue(cell);
                            } else if (cellNumber == 13) { // unidad
                                unidad = getStringValue(cell);
                            } else if (cellNumber == 14) { // subUnidad
                                subUnidad = getStringValue(cell);
                            } else if (cellNumber == 15) { // categoriPuesto
                                categoriPuesto = getStringValue(cell);
                            } else if (cellNumber == 16) { // horas
                                horas = getStringValue(cell);
                            } else if (cellNumber == 17) { // conPlaza
                                conPlaza = getStringValue(cell);

                            } else if (cellNumber == 18) { // claveFederal
                                claveFederal = getStringValue(cell);
                            } else if (cellNumber == 19) { // puesto
                                puesto = getStringValue(cell);
                            } else if (cellNumber == 20) { // categoria
                                categoria = getStringValue(cell);

                            } else if (cellNumber == 21) { // nivel
                                nivel = getStringValue(cell);
                            }
                            // }

                            cellNumber++;

                        }
                        rowEmp.setRFC(RFC);
                        rowEmp.setCURP(CURP);
                        rowEmp.setAP_MATERNO(AP_MATERNO);
                        rowEmp.setAP_PATERNO(AP_PATERNO);
                        rowEmp.setCategoriPuesto(categoriPuesto);
                        rowEmp.setCentroTrabajo(centroTrabajo);
                        rowEmp.setPlaza(plaza);
                        rowEmp.setClavePresupuestal(clavePresupuestal);
                        rowEmp.setCodigoPago(codigoPago);
                        rowEmp.setUnidad(unidad);
                        rowEmp.setSubUnidad(subUnidad);
                        rowEmp.setHoras(horas);
                        rowEmp.setConPlaza(conPlaza);
                        rowEmp.setClaveFederal(claveFederal);
                        rowEmp.setPuesto(puesto);
                        rowEmp.setCategoria(categoria);
                        rowEmp.setNivel(nivel);

                        if (!claveFederal.isEmpty() && !puesto.isEmpty() && !puesto.isEmpty()) {
                            lstlist.add(rowEmp);
                        }
                        /*
                         * System.out.println("CatPuesto buscar {"+categoria+"} {"+claveFederal+"}"+"{"+
                         * puesto+"}");
                         * 
                         * if(!claveFederal.isEmpty() && !puesto.isEmpty() && !puesto.equals("PUESTO")){
                         * 
                         * List<NominaMotorCatPuestoEntity> listPuesto =
                         * motorNCatPuestoRepository.listarCatPuesto(categoria,claveFederal,puesto);
                         * 
                         * if(listPuesto.size() == 0){
                         * NominaMotorCatPuestoEntity catPuesto = new NominaMotorCatPuestoEntity();
                         * motorNCatPuestoRepository.save(catPuesto);
                         * listPuesto =
                         * motorNCatPuestoRepository.listarCatPuesto(categoria,claveFederal,puesto);
                         * 
                         * } else {
                         * System.out.println("CatPuesto existente {"+categoria+"} {"+claveFederal+"}"+
                         * "{"+puesto+"}");
                         * }
                         * 
                         * 
                         * NominaMotorPlazaEntity plazaTmp =
                         * nominaMotorPlazaRepository.findByPlazaConcat(plaza);
                         * 
                         * if(plazaTmp != null){
                         * System.out.println("Plaza existente...{"+plaza+"}");
                         * 
                         * } else{
                         * NominaMotorPlazaEntity tPlaza = new NominaMotorPlazaEntity();
                         * tPlaza.setPuestoId(listPuesto.get(0).getPuestoId());
                         * tPlaza.setClaveCct(centroTrabajo);
                         * tPlaza.setClavePresupuestal(clavePresupuestal);
                         * tPlaza.setConPlaza(conPlaza);
                         * tPlaza.setHoras(Integer.parseInt(horas));
                         * tPlaza.setHoras(Integer.parseInt(horas));
                         * tPlaza.setCategoriaPuesto(categoriPuesto);
                         * tPlaza.setSubUnidad(subUnidad);
                         * tPlaza.setCodigoPago(codigoPago);
                         * tPlaza.setUnidad(unidad);
                         * tPlaza.setModelo(modelo);
                         * tPlaza.setNivel("");
                         * tPlaza.setPlazaConcat(plaza);
                         * nominaMotorPlazaRepository.save(tPlaza);
                         * System.out.println("Se almacena :: {"+plaza+"}");
                         * plazaTmp = nominaMotorPlazaRepository.findByPlazaConcat(plaza);
                         * }
                         * 
                         * Optional<EmpleadoEntity> empleado = empleadoRepository.findByCURP(CURP);
                         * 
                         * if(empleado.isPresent()){
                         * // verificamos que exista la relacion empleado plaza para almacenar
                         * Optional<NominaMotorEmpladoPlazaEntity> empPlazaTmp =
                         * nominaMotorEmpPlazaRepository.findByPlazaIdAndEmpleadoId(plazaTmp.getId(),
                         * empleado.get().getIdNumeroEmpleado());
                         * 
                         * if(empPlazaTmp.isPresent())
                         * {
                         * System.out.println("Relacion empleado plaza existente :: {"+plaza+"}");
                         * } else {
                         * 
                         * Optional<MotorNominaCentroTrabajoEntity> cct =
                         * nomMotroCTRepository.findByClaveCct(centroTrabajo);
                         * 
                         * NominaMotorEmpladoPlazaEntity empPla = new NominaMotorEmpladoPlazaEntity();
                         * empPla.setEmpleadoId(empleado.get().getIdNumeroEmpleado());
                         * empPla.setPlazaId(plazaTmp.getId());
                         * empPla.setCentroTrabajoId(cct.get().getId());
                         * nominaMotorEmpPlazaRepository.save(empPla);
                         * }
                         * }
                         * }
                         */

                    }

                    rowNumber++;

                } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);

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

            return lstlist;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public List<ClavesPuestosDivision> getPuestosDividir() {

        String claveFed = "";
        String puesto = "";

        String claveFed2 = "";
        String puesto2 = "";

        String claveFed3 = "";
        String puesto3 = "";

        String claveFed4 = "";
        String puesto4 = "";

        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        List<ClavesPuestosDivision> lstlist = new ArrayList<ClavesPuestosDivision>();

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\Claves que se dividen por horas.xlsx";
            FileInputStream fis = new FileInputStream(fileName);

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
                    ClavesPuestosDivision rowEmp = null;
                    Iterator<Cell> cellIterator = row.cellIterator();
                    System.out.println("rowNumber ::: " + rowNumber);
                    int cellNumber = 1;
                    while (cellIterator.hasNext()) {
                        Cell cell = cellIterator.next();
                        // System.out.print("|"+getStringValue(cell));
                        // if (cellNumber == CELL_VALUE) {

                        if (cellNumber == 2) { //
                            claveFed = getStringValue(cell);
                            System.out.print("|" + getStringValue(cell));
                        } else if (cellNumber == 3) { //
                            puesto = getStringValue(cell);
                            System.out.print("|" + getStringValue(cell));
                        } else if (cellNumber == 6) { //
                            claveFed2 = getStringValue(cell);
                        } else if (cellNumber == 7) { //
                            puesto2 = getStringValue(cell);
                        } else if (cellNumber == 10) { //
                            claveFed3 = getStringValue(cell);
                        } else if (cellNumber == 11) { //
                            puesto3 = getStringValue(cell);
                        } else if (cellNumber == 13) { //
                            claveFed4 = getStringValue(cell);
                        } else if (cellNumber == 14) { //
                            puesto4 = getStringValue(cell);
                        }
                        // }

                        cellNumber++;

                    }

                    if (!claveFed.isEmpty() && !puesto.isEmpty()) {
                        rowEmp = new ClavesPuestosDivision();
                        rowEmp.setCveFed(claveFed);
                        rowEmp.setPuesto(puesto);
                        System.out.println("add 1");
                        lstlist.add(rowEmp);
                    }

                    if (!claveFed2.isEmpty() && !puesto2.isEmpty()) {
                        rowEmp = new ClavesPuestosDivision();
                        rowEmp.setCveFed(claveFed2);
                        rowEmp.setPuesto(puesto2);
                        System.out.println("add 2");
                        lstlist.add(rowEmp);
                    }

                    if (!claveFed3.isEmpty() && !puesto3.isEmpty()) {
                        rowEmp = new ClavesPuestosDivision();
                        rowEmp.setCveFed(claveFed3);
                        rowEmp.setPuesto(puesto3);
                        System.out.println("add 3");
                        lstlist.add(rowEmp);
                    }

                    if (!claveFed4.isEmpty() && !puesto4.isEmpty()) {
                        rowEmp = new ClavesPuestosDivision();
                        rowEmp.setCveFed(claveFed4);
                        rowEmp.setPuesto(puesto4);
                        System.out.println("add 4");
                        lstlist.add(rowEmp);
                    }

                    rowNumber++;

                } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);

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

            return lstlist;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public List<DatosUnificacion> getUnificarPlazas() {

        String nivel_sueldo = "";
        String motivo = "";
        String numero = "";
        String rfc = "";
        String nombre = "";
        String cod = "";
        String unidad = "";
        String subUnidad = "";
        String cvefed = "";
        String horas = "";
        String cons = "";
        String clavePrsupuestal = "";

        int casosNumber = 0;
        int tabularNumber = 0;
        int criterioNumber = 0;

        List<DatosUnificacion> lstlist = new ArrayList<DatosUnificacion>();

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\unificacion de plazas nomina y tabulador.xlsx";
            FileInputStream fis = new FileInputStream(fileName);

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

                if (sheetName.equals("plazas_q202511")) {
                    int rowNumber = 1;
                    while (rowIterator.hasNext()) {

                        Row row = rowIterator.next();
                        DatosUnificacion rowEmp = null;
                        Iterator<Cell> cellIterator = row.cellIterator();
                        System.out.println("rowNumber ::: " + rowNumber);
                        int cellNumber = 1;
                        while (cellIterator.hasNext()) {
                            Cell cell = cellIterator.next();
                            // System.out.print("|"+getStringValue(cell));
                            // if (cellNumber == CELL_VALUE) {

                            if (cellNumber == 1) { //
                                nivel_sueldo = getStringValue(cell);
                            } else if (cellNumber == 2) { //
                                motivo = getStringValue(cell);
                            } else if (cellNumber == 3) { //
                                numero = getStringValue(cell);
                            } else if (cellNumber == 4) { //
                                rfc = getStringValue(cell);
                            } else if (cellNumber == 5) { //
                                nombre = getStringValue(cell);
                            } else if (cellNumber == 6) { //
                                cod = getStringValue(cell);
                            } else if (cellNumber == 7) { //
                                unidad = getStringValue(cell);
                            } else if (cellNumber == 8) { //
                                subUnidad = getStringValue(cell);
                            } else if (cellNumber == 9) { //
                                cvefed = getStringValue(cell);
                            } else if (cellNumber == 10) { //
                                horas = getStringValue(cell);
                            } else if (cellNumber == 11) { //
                                cons = getStringValue(cell);
                            } else if (cellNumber == 12) { //
                                clavePrsupuestal = getStringValue(cell);
                            }
                            // }

                            cellNumber++;

                        }

                        if (!nivel_sueldo.isEmpty() && !motivo.isEmpty() && !motivo.equals("MOTIVO")) {
                            rowEmp = new DatosUnificacion();
                            rowEmp.setNivel_sueldo(nivel_sueldo);
                            rowEmp.setMotivo(motivo);
                            rowEmp.setNumero(numero);
                            rowEmp.setRfc(rfc);
                            rowEmp.setNombre(nombre);
                            rowEmp.setCod(cod);
                            rowEmp.setUnidad(subUnidad);
                            rowEmp.setSubUnidad(subUnidad);
                            rowEmp.setCvefed(cvefed);
                            rowEmp.setHoras(horas);
                            rowEmp.setCons(cons);
                            rowEmp.setClavePrsupuestal(clavePrsupuestal);

                            System.out.println("add 1");
                            lstlist.add(rowEmp);
                        }

                        rowNumber++;

                    } // end of rows iterator

                System.out.println(" SHEET_NAME: " + sheetName + " -  rowNumber: " + rowNumber);
                }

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

            return lstlist;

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

}
