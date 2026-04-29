package rh.core.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import rh.api.sistema.configuracion.nomina_motor_utilerias.utilities.TabuladorUtilities;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.NominaMotorTabuladorConPlanRepository;

import java.io.FileInputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public class ReadFile_Tabulador extends ReadFilePMO{

    private TabuladorUtilities utilities;

    public ReadFile_Tabulador(TabuladorUtilities utilities){
        this.utilities = utilities;
    }

    public void readFileForConcepts(){

        try {

            String fileName = "/opt/TABLA_CONCEPTOS_A_INSERTAR.xls";
            FileInputStream fis = new FileInputStream(fileName);

            Workbook workbook = getExcelFileData(fis, fileName);

            // Get the number of sheets in the xlsx file
            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            // Get the nth sheet from the workbook
            Sheet sheet = workbook.getSheetAt(0);

            // every sheet has rows, iterate over them
            String sheetName = sheet.getSheetName();

            System.out.println("sheetName: " + sheetName);

            Iterator<Row> rowIterator = sheet.iterator();

            int rowNumber = 0;

            Long perceocionId;
            List<MotorNominaPercepcionEntity> lstCnct;
            String codigoEstatal;

            while (rowIterator.hasNext()) {

                rowNumber++;
                System.out.println("rowNumber :" + rowNumber);

                Row row = rowIterator.next();

                codigoEstatal = getStringValue(row.getCell(0)).toUpperCase();
                codigoEstatal = codigoEstatal.replace(".0","");

                if(!codigoEstatal.replace(".0","").equals("")) {

                    lstCnct = utilities.getPerceptionRepository().findAllByCodigoEstatal(codigoEstatal);

                    if (lstCnct.isEmpty()) {

                        MotorNominaPercepcionEntity percep = new MotorNominaPercepcionEntity();
                        percep.setCodigoEstatal(codigoEstatal);
                        percep.setDescripcion(getStringValue(row.getCell(1)).toUpperCase());
                        int comparador = codigoEstatal.compareToIgnoreCase("50");
                        if(comparador < 0)
                            percep.setTipoConcepto("P");
                        else
                            percep.setTipoConcepto("D");
                        percep.setVisibleRecibo(true);
                        utilities.getPerceptionRepository().save(percep);

                    }
                }
/*
                codigoEstatal = getStringValue(row.getCell(4)).toUpperCase();
                codigoEstatal = codigoEstatal.replace(".0","");

                if(!codigoEstatal.replace(".0","").equals("")) {

                    lstCnct = utilities.getPerceptionRepository().findAllByCodigoEstatal(codigoEstatal);

                    if (lstCnct.isEmpty()) {

                        MotorNominaPercepcionEntity percep = new MotorNominaPercepcionEntity();
                        percep.setCodigoEstatal(codigoEstatal);
                        percep.setDescripcion(getStringValue(row.getCell(5)).toUpperCase());
                        percep.setTipo("D");

                        utilities.getPerceptionRepository().save(percep);

                    }
                }

 */

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void readFile() {

        try {

            String fileName = "/opt/tabi_sp_XLSX.xlsx";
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

                System.out.println("sheetName: " + sheetName);

                Iterator<Row> rowIterator = sheet.iterator();

                int rowNumber = 0;

                Long perceocionId;

                while (rowIterator.hasNext()) {

                    rowNumber++;
                    System.out.println("rowNumber :" + rowNumber);

                    MotorNominaClaveFederalCatEntity cvefed     = null;
                    MotorNominaPuestoCatEntity puesto           = null;
                    MotorNominaCategoriaCatEntity cat           = null;
                    Row row = rowIterator.next();
                    if (rowNumber > 1) {

                        CatEmpleadoBase rowEmp = new CatEmpleadoBase();
                        Iterator<Cell> cellIterator = row.cellIterator();
                        //System.out.println("rowNumber ::: " + rowNumber);
                        int cellNumber = 0;

                        String quinquenioStr = "";
                        String fotalecimientoCurricular = "";
                        String compensacionInspectores = "";
                        String titulacion = "";
                        String compeProvAdmon = "";
                        //Cell cell;

                        //while (cellIterator.hasNext()) {
                            //cell = cellIterator.next();

                            Optional<NominaMotorTabuladorBaseConPlan> tabulador = null;
                            String value = null;

                            //if (cellNumber == 0) {
                                cvefed = validaCveFed(row.getCell(0));
                                cellNumber++;
                                //continue;
                            //} else if (cellNumber == 1) {
                                puesto = validaPuesto(row.getCell(1));
                                cellNumber++;
                                //continue;
                            //} else if (cellNumber == 2) {
                                cat = validaCategoria(row.getCell(2));
                                cellNumber++;
                                //continue;
                            //}

                            //if (cellNumber == 3) {  //  15  -  19
                                quinquenioStr = getStringValue(row.getCell(3));
                                 tabulador = utilities.getTabuladorRepository().getTbaulador(cat.getId(), cvefed.getId(), puesto.getId(), 1L, 3L);
                                value = getStringValue(row.getCell(3));
                                cellNumber++;
                            /* } /*else if (cellNumber == 7) {  //  16
                                fotalecimientoCurricular = getStringValue(cell);
                                tabulador = utilities.getTabuladorRepository().getTbaulador(cat.getId(), cvefed.getId(), puesto.getId(), 53L, 1L);
                                value = getStringValue(cell);
                            } else if (cellNumber == 9) {  // 2I
                                compensacionInspectores = getStringValue(cell);
                                tabulador = utilities.getTabuladorRepository().getTbaulador(cat.getId(), cvefed.getId(), puesto.getId(), 54L, 1L);
                                value = getStringValue(cell);
                            } else if (cellNumber == 11) {  // 18
                                titulacion = getStringValue(cell);
                                tabulador = utilities.getTabuladorRepository().getTbaulador(cat.getId(), cvefed.getId(), puesto.getId(), 43L, 1L);
                                value = getStringValue(cell);
                            } else if (cellNumber == 18) {  // 30
                                compeProvAdmon = getStringValue(cell);
                                value = getStringValue(cell);
                                tabulador = utilities.getTabuladorRepository().getTbaulador(cat.getId(), cvefed.getId(), puesto.getId(), 44L, 1L);
                            }else{
                                continue;
                            }*/

                            if ( cvefed.getCvefed() != null && puesto.getName() != null && cat.getName() != null && value != null && !value.trim().equals("0.0") && !tabulador.isPresent()) {

                                if (quinquenioStr != null) {
                                    perceocionId = 1L;
                                    System.out.println("puesto: " + cvefed.getId()+ " - " + cvefed.getCvefed() + " - "+ puesto.getId() + " - " + puesto.getName() + " - "+ cat.getId() + " - " + cat.getName() +" quinquenioStrValue: "+quinquenioStr);
                                    quinquenioStr = null;

                                } else if (fotalecimientoCurricular != null) {
                                    perceocionId = 53L;
                                    System.out.println("puesto: " + cvefed.getId()+ " - " + cvefed.getCvefed() + " - "+ puesto.getId() + " - " + puesto.getName() + " - "+ cat.getId() + " - " + cat.getName()  +" fotalecimientoCurricularValue: "+fotalecimientoCurricular);
                                    fotalecimientoCurricular = null;

                                } else if (compensacionInspectores != null) {
                                    perceocionId = 54L;
                                    System.out.println("puesto: " + cvefed.getId()+ " - " + cvefed.getCvefed() + " - "+ puesto.getId() + " - " + puesto.getName() + " - "+ cat.getId() + " - " + cat.getName()  +" compensacionInspectoresValue: "+compensacionInspectores);
                                    compensacionInspectores = null;

                                } else if (titulacion != null) {
                                    perceocionId = 43L;
                                    System.out.println("puesto: " + cvefed.getId()+ " - " + cvefed.getCvefed() + " - "+ puesto.getId() + " - " + puesto.getName() + " - "+ cat.getId() + " - " + cat.getName()  +" titulacionValue: "+titulacion);
                                    titulacion = null;

                                } else if (compeProvAdmon != null) {
                                    perceocionId = 44L;
                                    System.out.println("puesto: " + cvefed.getId()+ " - " + cvefed.getCvefed() + " - "+ puesto.getId() + " - " + puesto.getName() + " - "+ cat.getId() + " - " + cat.getName()  +" compeProvAdmonValue: "+compeProvAdmon);
                                    compeProvAdmon = null;

                                }else{
                                    perceocionId=0L;
                                }

                                if(perceocionId != 0) {

                                    NominaMotorTabuladorBaseConPlan tabuladorEntity = new NominaMotorTabuladorBaseConPlan();

                                    tabuladorEntity.setAmmount(Double.parseDouble(value));
                                    tabuladorEntity.setCategoria(cat);
                                    tabuladorEntity.setCveFed(cvefed);
                                    tabuladorEntity.setPuesto(puesto);
                                    MotorNominaPercepcionEntity percepcion = new MotorNominaPercepcionEntity();
                                    percepcion.setId(perceocionId);
                                    tabuladorEntity.setPercepcion(percepcion);
                                    tabuladorEntity.setPuestoConcat(cvefed.getCvefed() + puesto.getName() + cat.getName());

                                    TipoTabuladorEntity tipoTab = new TipoTabuladorEntity();

                                    tipoTab.setId(3L);
                                    tipoTab.setNombre("interinos");

                                    tabuladorEntity.setTabulador(tipoTab);

                                    TabuladorPK tabPk = new TabuladorPK();

                                    tabPk.setCategoriaId(Long.parseLong(cat.getId()+""));
                                    tabPk.setCveFedId(Long.parseLong(cvefed.getId()+""));
                                    tabPk.setPercepcionId(perceocionId);
                                    tabPk.setPuestoId(Long.parseLong(puesto.getId()+""));
                                    tabPk.setTipoTabuladorId(3L);

                                    tabuladorEntity.setPk(tabPk);

                                    utilities.getTabuladorRepository().save(tabuladorEntity);

                                }

                         //   }

                    }

                }

              }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    public MotorNominaClaveFederalCatEntity validaCveFed(Cell cell){

        String cveFedVal;

        if(cell != null) {
            cveFedVal = getStringValue(cell);
            System.out.println("cveFedVal: " + cveFedVal);
            return utilities.getCveFedRepository().findClaveFederalCatByCvefed(cveFedVal).orElseGet(() -> utilities.getCveFedRepository().save(new MotorNominaClaveFederalCatEntity(cveFedVal)));

        }else{
            cveFedVal = "";
        }

        System.out.println("cveFedVal: " + cveFedVal);
        return utilities.getCveFedRepository().findClaveFederalCatByCvefed(cveFedVal).orElseGet(MotorNominaClaveFederalCatEntity::new);

    }

    public MotorNominaPuestoCatEntity validaPuesto(Cell cell){

        String puestoVal;
        if(cell != null) {
            puestoVal = getStringValue(cell);
            System.out.println("puestoVal: " + puestoVal);
            return utilities.getPuestoRepository().findByName(puestoVal).orElseGet(() -> utilities.getPuestoRepository().save(new MotorNominaPuestoCatEntity(puestoVal)));
        }   else{
            puestoVal = "";
        }

        System.out.println("puestoVal: " + puestoVal);
        return utilities.getPuestoRepository().findByName(puestoVal).orElseGet(MotorNominaPuestoCatEntity::new);

    }

    public MotorNominaCategoriaCatEntity validaCategoria(Cell cell ){

        String categoriaVal;

        if(cell != null) {

            categoriaVal = getStringValue(cell);

            return utilities.getCategoryRepository().findByName(categoriaVal).orElseGet(() -> utilities.getCategoryRepository().save(new MotorNominaCategoriaCatEntity(categoriaVal)));

        }else{
            categoriaVal = "";
        }

        System.out.println("categoriaVal: " + categoriaVal);
        return utilities.getCategoryRepository().findByName(categoriaVal).orElseGet(MotorNominaCategoriaCatEntity::new);

    }


}
