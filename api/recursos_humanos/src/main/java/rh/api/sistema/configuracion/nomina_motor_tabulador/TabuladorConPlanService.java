package rh.api.sistema.configuracion.nomina_motor_tabulador;


import rh.core.persistence.model.CatPuestoTipoPlaza;
import rh.core.persistence.model.MotorNominaCategoriaCatEntity;
import rh.core.persistence.model.MotorNominaClaveFederalCatEntity;
import rh.core.persistence.model.MotorNominaPuestoCatEntity;
import rh.core.persistence.model.NominaMotorCatModeloEntity;
import rh.core.persistence.model.NominaMotorCatPuestoEntity;
import rh.core.persistence.model.NominaMotorPlazaEntity;
import rh.core.persistence.model.NominaMotorTabuladorBaseConPlan;
import rh.core.persistence.model.NominaMotorTipoPlaza;
import rh.core.persistence.repository.NominaMotorCatModeloRepository;
import rh.core.persistence.repository.NominaMotorPlazaRepository;
import rh.core.persistence.repository.NominaMotorTipoPlazaRepository;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.util.*;

@Service
public class TabuladorConPlanService extends TabuladorConPlanServicePMO {


    @Autowired
    private NominaMotorPlazaRepository nominaMotorPlazaRepository;
  
    @Autowired
    private NominaMotorTipoPlazaRepository tipoPlazaRepository;

     @Autowired
    private NominaMotorCatModeloRepository tipoModeloRepository;

    public List<CatPuestoTipoPlaza> processXSL() {

        try {

            String cveFed = "";
            String puesto = "";
            String categoria = "";
            String modelo = "";
            String tipoPlaza = "";

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\TABULADOR_BASE_202424 sin plan con nivel y modelo_tipoPlaza.xlsx";
           //String fileName = "D:\Proyectos FLOLOP\Documentacion\TAB_BASE_202423_Con_Plan_9999.xlsx";
            FileInputStream fis = new FileInputStream(fileName);
            Workbook workbook = getExcelFileData(fis, fileName);

            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            List<CatPuestoTipoPlaza> lisTabulador = new ArrayList<CatPuestoTipoPlaza>();

            Map<Integer, String> mapPercepciones = new HashMap<>();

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

                    int cellNumber = 1;
                   

                    while (cellIterator.hasNext()) {
                        Cell cell = cellIterator.next();

                         if (rowNumber > 2) {
                            if (cellNumber == 1) {
                                cveFed = getStringValue(cell);
                            } else if (cellNumber == 2) {
                                puesto = getStringValue(cell);
                            } else if (cellNumber == 3) {
                                categoria = getStringValue(cell);
                            } else if (cellNumber == 28) {
                                modelo = getStringValue(cell);
                            } else if (cellNumber == 29) {
                                tipoPlaza = getStringValue(cell);
                              //  System.out.println(" --"+tipoPlaza+"--");
                            }

                        }

                        cellNumber++;

                    }

                    if(!cveFed.isEmpty() && !puesto.isEmpty() && !categoria.isEmpty() && !modelo.isEmpty() && !tipoPlaza.isEmpty()){
                        CatPuestoTipoPlaza rowT = new CatPuestoTipoPlaza();
                        rowT.setCveFed(cveFed);
                        rowT.setPuesto(puesto);
                        rowT.setCategoria(categoria);
                        rowT.setModelo(modelo);
                        rowT.setTipoPlaza(tipoPlaza);

                        lisTabulador.add(rowT);
                    }

                    rowNumber++;

                }

            }

            fis.close();

        /** Codigo para insertar el tipo de plaza, si es PAAE o Docente
         *  */    
        /*     Optional<NominaMotorTipoPlaza> Paae = tipoPlazaRepository.findById(Long.parseLong("1"));
            Optional<NominaMotorTipoPlaza> docente = tipoPlazaRepository.findById(Long.parseLong("2"));

            for(CatPuestoTipoPlaza tmp: lisTabulador){

                List<NominaMotorCatPuestoEntity> catPuesto = nomMotorCatPuestoRepository.listarCatPuesto(tmp.getCategoria(), tmp.getCveFed(), tmp.getPuesto());

                for(NominaMotorCatPuestoEntity pust: catPuesto){
                   List<NominaMotorPlazaEntity> listPlaz =  nominaMotorPlazaRepository.findByPuesto(pust);
                    for(NominaMotorPlazaEntity plaTmp : listPlaz){

                        plaTmp.setTipoPlaza( tmp.getTipoPlaza().equals("Paae") ? Paae.get() : docente.get());
                        //System.out.println("****************");
                        System.out.println(plaTmp);    
                        nominaMotorPlazaRepository.save(plaTmp);
                    }

                }

            } */

            for(CatPuestoTipoPlaza tmp: lisTabulador){
                List<NominaMotorCatPuestoEntity> catPuesto = nomMotorCatPuestoRepository.listarCatPuesto(tmp.getCategoria(), tmp.getCveFed(), tmp.getPuesto());

                for(NominaMotorCatPuestoEntity pust: catPuesto){
                    //NominaMotorCatModeloEntity modDb = tipoModeloRepository.getById(pust.getModeloId());

                    if( (tmp.getModelo().equals("BASICO TELESECUNDARIA") || tmp.getModelo().equals("BASICO") ) 
                                && tmp.getTipoPlaza().equals("docente")){
                                    pust.setModeloId(2);            
                          }
                    if( (tmp.getModelo().equals("BASICO TELESECUNDARIA") || tmp.getModelo().equals("BASICO") ) 
                                && tmp.getTipoPlaza().equals("Paae")){
                                    pust.setModeloId(3);            
                          }
                    if( tmp.getModelo().equals("EMSYS")  && tmp.getTipoPlaza().equals("docente")){
                                    pust.setModeloId(4);            
                          }
                    if( tmp.getModelo().equals("EMSYS")  && tmp.getTipoPlaza().equals("Paae")){
                                    pust.setModeloId(5);            
                          }

                        nomMotorCatPuestoRepository.save(pust);
                    //modDb.setSubNombre(tmp.getModelo());
                } // end for

            }



            return lisTabulador;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public List<NominaMotorTabuladorBaseConPlan> tabuladorDataProces() {

        try {

            String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\TABULADOR_BASE_202424 sin plan con nivel y modelo.xlsx";
           //String fileName = "D:\\Proyectos FLOLOP\\Documentacion\\TAB_BASE_202423_Con_Plan_9999.xlsx";
            FileInputStream fis = new FileInputStream(fileName);
            Workbook workbook = getExcelFileData(fis, fileName);

            int numberOfSheets = workbook.getNumberOfSheets();

            System.out.println("NumberSheets: " + numberOfSheets);

            List<NominaMotorTabuladorBaseConPlan> lisTabulador = new ArrayList<NominaMotorTabuladorBaseConPlan>();

            Map<Integer, String> mapPercepciones = new HashMap<>();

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

                    int cellNumber = 1;
                    MotorNominaClaveFederalCatEntity cvefed = null;
                    MotorNominaPuestoCatEntity puesto = null;
                    MotorNominaCategoriaCatEntity categoria = null;

                    while (cellIterator.hasNext()) {
                        Cell cell = cellIterator.next();

                        if (rowNumber == 1 && cellNumber > 3) {

                            mapPercepciones.put(cellNumber, getStringValue(cell));

                        } else if (rowNumber > 2) {

                            if (cellNumber == 1) {
                                cvefed = validaCveFed(cell);
                            } else if (cellNumber == 2) {
                                puesto = validaPuesto(cell);
                            } else if (cellNumber == 3) {
                                categoria = validaCategoria(cell);
                            } else if (cellNumber > 3) {
                                NominaMotorTabuladorBaseConPlan tab = validaMonto(cell, mapPercepciones.get(cellNumber), cvefed,
                                        puesto, categoria);
                                if (tab != null) {
                                    lisTabulador.add(tab);
                                }
                            }
                        }

                        cellNumber++;

                    }

                    rowNumber++;

                }

            }

            fis.close();
            return lisTabulador;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }
/*
    public List<TabuladorBaseConPlan> getListTabuladorByPuestoAndPlaza(String puestoCaoncat) {

        List<TabuladorBaseConPlan> lst = tabuladorConPlanRepository.findByPuestoConcat(puestoCaoncat)
                .orElseThrow(() -> new IllegalArgumentException("Sin Resultados"));

        return lst.stream().filter((t) -> t.getAmmount() != 0).toList();

    }

    public boolean getComparacionesPuesto() {
        ReadFile_Comparacion compra = new ReadFile_Comparacion();
        compra.informacionListas();
        return true;
    }

    public boolean repoblarCatPuestos() {
        ReadFile_Comparacion compra = new ReadFile_Comparacion();
        List<PuestosDTO> list_tabe_cp = compra.descriptionArchivos_tabe_cp();

        //List<PuestosDTO> list_tabe_sp = compra.descriptionArchivos_tabe_sp();

    //    List<PuestosDTO> list_tabi_sp = compra.descriptionArchivos_tabi_sp();

        ClaveFederalCat cvefed = null;
        PuestoCat puesto = null;
        CategoriaCat categoria = null;

        for (PuestosDTO tmpPuesto : list_tabe_cp) {

            cvefed = validaCveFed(tmpPuesto.getCvefed());
            puesto = validaPuesto(tmpPuesto.getPuesto());
            categoria = validaCategoria(tmpPuesto.getCat());
            System.out.println("Registrados 3 datos...");

            NominaMotorCatPuestoEntity puestoTmp = validaCatPuesto(cvefed, puesto, categoria);

        } 

        return true;
    }
*/
}
