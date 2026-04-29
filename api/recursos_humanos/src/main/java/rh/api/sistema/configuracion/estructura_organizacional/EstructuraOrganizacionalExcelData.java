package rh.api.sistema.configuracion.estructura_organizacional;

import com.poiji.annotation.ExcelCellName;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EstructuraOrganizacionalExcelData {

    @ExcelCellName("CATEGORIA")
    private String categoria;

    @ExcelCellName("FUNCION")
    private String funcion;

    @ExcelCellName("PERSONAL")
    private String personal;

    @ExcelCellName("TIPO")
    private String tipo;

    @ExcelCellName("1")
    private Integer uno;

    @ExcelCellName("2")
    private Integer dos;

    @ExcelCellName("3")
    private Integer tres;

    @ExcelCellName("4")
    private Integer cuatro;

    @ExcelCellName("5")
    private Integer cinco;

    @ExcelCellName("6")
    private Integer seis;

    @ExcelCellName("7")
    private Integer siete;

    @ExcelCellName("8")
    private Integer ocho;

    @ExcelCellName("9")
    private Integer nueve;

    @ExcelCellName("10")
    private Integer diez;

    @ExcelCellName("11")
    private Integer once;

    @ExcelCellName("12")
    private Integer doce;

    @ExcelCellName("13")
    private Integer trece;

    @ExcelCellName("14")
    private Integer catorce;

    @ExcelCellName("15")
    private Integer quince;

    @ExcelCellName("16")
    private Integer dieciseis;

    @ExcelCellName("17")
    private Integer diecisiete;

    @ExcelCellName("18")
    private Integer dieciocho;

    @ExcelCellName("19")
    private Integer diecinueve;

    @ExcelCellName("20")
    private Integer veinte;

}
