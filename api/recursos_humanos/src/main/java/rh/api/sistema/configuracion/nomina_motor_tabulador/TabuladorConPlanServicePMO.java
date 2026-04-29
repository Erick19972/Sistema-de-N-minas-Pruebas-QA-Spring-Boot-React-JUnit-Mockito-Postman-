package rh.api.sistema.configuracion.nomina_motor_tabulador;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;

import rh.core.persistence.model.MotorNominaCategoriaCatEntity;
import rh.core.persistence.model.MotorNominaClaveFederalCatEntity;
import rh.core.persistence.model.MotorNominaPercepcionEntity;
import rh.core.persistence.model.MotorNominaPuestoCatEntity;
import rh.core.persistence.model.NominaMotorCatPuestoEntity;
import rh.core.persistence.model.NominaMotorTabuladorBaseConPlan;
import rh.core.persistence.model.TabuladorPK;
import rh.core.persistence.model.TipoTabuladorEntity;
import rh.core.persistence.repository.MotorNominaCategoryRepository;
import rh.core.persistence.repository.MotorNominaClaveFederalRepository;
import rh.core.persistence.repository.MotorNominaPuestoRepository;
import rh.core.persistence.repository.NominaMotorCatPuestoRepository;
import rh.core.persistence.repository.NominaMotorPerceptionRepository;
import rh.core.persistence.repository.NominaMotorTabuladorConPlanRepository;
import rh.core.persistence.repository.TipoTabuladorRepository;

import java.io.FileInputStream;
import java.util.List;
import java.util.Optional;

public class TabuladorConPlanServicePMO {

    @Autowired
    MotorNominaClaveFederalRepository repositoryCveFed;

    @Autowired
    MotorNominaPuestoRepository repositoryPuesto;

    @Autowired
    MotorNominaCategoryRepository repositoryCategoria;

    @Autowired
    NominaMotorPerceptionRepository repositoryPerception;

    @Autowired
     NominaMotorTabuladorConPlanRepository tabuladorConPlanRepository;

    @Autowired
    NominaMotorCatPuestoRepository nomMotorCatPuestoRepository;

    @Autowired
    TipoTabuladorRepository tabuladoRepoitory;

    public Workbook getExcelFileData(FileInputStream fis, String fileName ) throws Exception{

        //Create Workbook instance for xlsx/xls file input stream

        if(fileName.toLowerCase().endsWith("xlsx")){
            return new XSSFWorkbook(fis);
        }else if(fileName.toLowerCase().endsWith("xls")){
            return new HSSFWorkbook(fis);
        }else {
            throw new Exception("Archivo Incompatible");
        }

    }

    public MotorNominaClaveFederalCatEntity validaCveFed(Cell cell){

        String cveFedVal = getStringValue(cell);

        MotorNominaClaveFederalCatEntity cveFed = repositoryCveFed.findClaveFederalCatByCvefed(cveFedVal).orElseGet(() -> repositoryCveFed.save(new MotorNominaClaveFederalCatEntity(cveFedVal)));

        return cveFed;

    }

    public MotorNominaClaveFederalCatEntity validaCveFed(String cveFedVal){

        //String cveFedVal = getStringValue(cell);
        MotorNominaClaveFederalCatEntity cveFed = repositoryCveFed.findClaveFederalCatByCvefed(cveFedVal).orElseGet(() -> repositoryCveFed.save(new MotorNominaClaveFederalCatEntity(cveFedVal)));

        return cveFed;

    }

    public MotorNominaPuestoCatEntity validaPuesto(Cell cell){

        String puestoVal = getStringValue(cell);

        MotorNominaPuestoCatEntity puesto = repositoryPuesto.findByName(puestoVal).orElseGet(() -> repositoryPuesto.save( new MotorNominaPuestoCatEntity(puestoVal) ));

        return puesto;

    }

    public MotorNominaPuestoCatEntity validaPuesto( String puestoVal){

        MotorNominaPuestoCatEntity puesto = repositoryPuesto.findByName(puestoVal).orElseGet(() -> repositoryPuesto.save( new MotorNominaPuestoCatEntity(puestoVal) ));

        return puesto;

    }

    public MotorNominaCategoriaCatEntity validaCategoria(Cell cell ){

        String categoriaVal = getStringValue(cell);

        MotorNominaCategoriaCatEntity categoria = repositoryCategoria.findByName(categoriaVal).orElseGet(() -> repositoryCategoria.save(new MotorNominaCategoriaCatEntity(categoriaVal)));

        return categoria;
    }

    public MotorNominaCategoriaCatEntity validaCategoria(String categoriaVal ){

        //String categoriaVal = getStringValue(cell);

        MotorNominaCategoriaCatEntity categoria = repositoryCategoria.findByName(categoriaVal).orElseGet(() -> repositoryCategoria.save(new MotorNominaCategoriaCatEntity(categoriaVal)));

        return categoria;
    }


    public NominaMotorCatPuestoEntity validaCatPuesto(MotorNominaClaveFederalCatEntity CvFed, MotorNominaPuestoCatEntity Puesto, MotorNominaCategoriaCatEntity categoria){
        List<NominaMotorCatPuestoEntity> puesto = nomMotorCatPuestoRepository.listarCatPuesto(categoria.getName(), CvFed.getCvefed(),Puesto.getName());
        if(puesto.size() > 0){
            return puesto.get(0);
        } else {
            NominaMotorCatPuestoEntity catPuesto = new NominaMotorCatPuestoEntity();
            catPuesto.setCategoriaId ( (int) (long)categoria.getId()) ;
            catPuesto.setClaveFederalId((int) (long) CvFed.getId());
            catPuesto.setPuestoId((int) (long) Puesto.getId());

            nomMotorCatPuestoRepository.save(catPuesto);

            return null;
        }

    }


    public NominaMotorTabuladorBaseConPlan validaMonto17(Cell cell, String percepcionCode, MotorNominaClaveFederalCatEntity cvefed, MotorNominaPuestoCatEntity puesto, MotorNominaCategoriaCatEntity categoria){

        if(cell.getCellType() == CellType.NUMERIC  ){

            percepcionCode = percepcionCode.trim().replaceAll("'", "").replaceAll(".0", "");
            if( percepcionCode.equalsIgnoreCase("15-19") || percepcionCode.equalsIgnoreCase("'15-19") ){
                percepcionCode = "15";
            }

            List<MotorNominaPercepcionEntity> percepcion = repositoryPerception.findAllByCodigoEstatal(percepcionCode);

             System.out.println("percepcionCode::"+percepcionCode);
            if( percepcion != null && percepcion.size() > 0 && percepcionCode.equals("17")) {

                System.out.println("Codigo estatal 17....!!!");

                NominaMotorTabuladorBaseConPlan tabulador = new NominaMotorTabuladorBaseConPlan();
                TabuladorPK pk = new TabuladorPK();
                pk.setCategoriaId(categoria.getId());
                pk.setCveFedId(cvefed.getId());
                pk.setPuestoId(puesto.getId());
                pk.setPercepcionId(percepcion.get(0).getId());


                System.out.println("****************** :: "+pk);

                tabulador.setPk(pk);
                tabulador.setAmmount(cell.getNumericCellValue());
                tabulador.setPuestoConcat(cvefed.getCvefed().replaceAll("\\s+", "") + puesto.getName().replaceAll("\\s+", "") + categoria.getName().replaceAll("\\s+", ""));

                Optional<TipoTabuladorEntity> tabuEnty = tabuladoRepoitory.findById(2);

                tabulador.setPuesto(puesto);
                tabulador.setCategoria(categoria);
                tabulador.setPercepcion(percepcion.get(0));
                tabulador.setCveFed(cvefed);
                tabulador.setTabulador(tabuEnty.isPresent()?tabuEnty.get():null); // tipo de tabulados cp --> con Plan  sp --> sin Plan

                NominaMotorTabuladorBaseConPlan tabuladorTmp =  tabuladorConPlanRepository.findById(tabulador.getId()).orElseGet( () ->  null);

                if(tabuladorTmp == null ) {
                    tabulador = tabuladorConPlanRepository.save(tabulador);
                    System.out.println("****************** :: SAVEEEEE");
                    return tabulador;
                }else{
                    System.out.println("****************** :: "+percepcion.get(0).getId());
                    return tabuladorTmp;
                }

            }else
                return null;
        }

        return null;

    }

    public NominaMotorTabuladorBaseConPlan validaMonto(Cell cell, String percepcionCode, MotorNominaClaveFederalCatEntity cvefed, MotorNominaPuestoCatEntity puesto, MotorNominaCategoriaCatEntity categoria){

        if(cell.getCellType() == CellType.NUMERIC){

            percepcionCode = percepcionCode.trim().replaceAll("'", "").replaceAll(".0", "");
            if( percepcionCode.equalsIgnoreCase("15-19") || percepcionCode.equalsIgnoreCase("'15-19") ){
                percepcionCode = "15";
            }

           List<MotorNominaPercepcionEntity> percepcion = repositoryPerception.findAllByCodigoEstatal(percepcionCode);

             System.out.println("percepcionCode::"+percepcionCode);
            if( percepcion != null && percepcion.size() > 0){

                NominaMotorTabuladorBaseConPlan tabulador = new NominaMotorTabuladorBaseConPlan();
                TabuladorPK pk = new TabuladorPK();
                pk.setCategoriaId(categoria.getId());
                pk.setCveFedId(cvefed.getId());
                pk.setPuestoId(puesto.getId());
                pk.setPercepcionId(percepcion.get(0).getId());
                pk.setTipoTabuladorId((long)(2));

                tabulador.setPk(pk);
                tabulador.setAmmount(cell.getNumericCellValue());
                tabulador.setPuestoConcat(cvefed.getCvefed().replaceAll("\\s+", "") + puesto.getName().replaceAll("\\s+", "") + categoria.getName().replaceAll("\\s+", ""));

                Optional<TipoTabuladorEntity> tabuEnty = tabuladoRepoitory.findById(2);

                tabulador.setPuesto(puesto);
                tabulador.setCategoria(categoria);
                tabulador.setPercepcion(percepcion.get(0));
                tabulador.setCveFed(cvefed);
                tabulador.setTabulador(tabuEnty.isPresent()?tabuEnty.get():null);// tipo de tabulados cp --> con Plan (1)  sp --> sin Plan (2)

                NominaMotorTabuladorBaseConPlan tabuladorTmp =  tabuladorConPlanRepository.findById(tabulador.getId()).orElseGet( () ->  null);

                if(tabuladorTmp == null ) {
                    tabulador = tabuladorConPlanRepository.save(tabulador);
                    return tabulador;
                }else{
                    return tabuladorTmp;
                }

            }else
                return null;
        }

        return null;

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

}
