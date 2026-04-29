package sif.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.core.io.ResourceLoader;
import org.springframework.http.ResponseEntity;

import rh.api.sistema.configuracion.fup.FupService;
import rh.api.sistema.configuracion.fup.interfaces.FupData;
import rh.core.persistence.model.FupEntity;
import rh.core.persistence.model.MovimientosFupEntity;
import rh.core.persistence.model.RecursoFupEntity;
import rh.core.persistence.model.SustituidoFupEntity;
import rh.core.utils.HtmlToPdfConverter;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FupServiceTest {

    /*@Mock
    private ResourceLoader resourceLoader;

    @Mock
    private HtmlToPdfConverter htmlToPdfConverter;

    @Spy
    @InjectMocks
    private FupService fupService;

    private FupData fupData;

    @BeforeEach
    void setUp() {
        fupData = new FupData();

        // Datos del FUP principal
        FupEntity fup = new FupEntity();
        fup.setEmpleadoId(2025000001);
        fup.setRegion("SUR");
        fup.setTipoNomina("QUINCENAL");
        fup.setFecha(java.sql.Date.valueOf(java.time.LocalDate.now()));
        fup.setNuevoCentroDeTrabajo("CT001");
        fup.setRfc("RFC123456789");
        fup.setPrimerApellido("Pérez");
        fup.setSegundoApellido("López");
        fup.setNombre("Juan");
        fup.setAsignacionPerciboReduccionConcepto("BONO");
        fup.setAsignacionPerciboReduccionImporte("1500.00");
        fup.setCompensacionPartida(1234.0);
        fup.setCompensacionTotal(3000.0);
        fup.setCompensacionImpuesto(500.0);
        fup.setCompensacionTotalAPagar(2500.0);
        fup.setCompensacionDesde(java.time.LocalDate.now().minusMonths(1).toString());
        fup.setCompensacionHasta(java.time.LocalDate.now().toString());
        fup.setObservaciones("Empleado destacado.");
        fupData.setFup(fup);

        // Datos del movimiento
        MovimientosFupEntity movimiento = new MovimientosFupEntity();
        movimiento.setTipoMovimientoId("1");
        movimiento.setClaveFederal("789654");
        movimiento.setPuesto("Coordinador Administrativo");
        movimiento.setCat("B2");
        movimiento.setDesde("2025-04-15");
        movimiento.setHasta("2025-10-15");
        movimiento.setDocumentacionAnexa("Oficio de comisión, Formato RH-02");
        fupData.setMovimientosFupEntities(List.of(movimiento));

        // Datos del sustituido
        SustituidoFupEntity sustituto = new SustituidoFupEntity();
        sustituto.setNumeroEmpleado(98765);
        sustituto.setTipoNomina("Extraordinaria");
        sustituto.setRfc("UVW321654ZYX");
        sustituto.setCurp("UVWX910123ZYX");
        sustituto.setPrimerApellido("Torres");
        sustituto.setSegundoApellido("Morales");
        sustituto.setNombre("Héctor");
        sustituto.setMotivo("Incapacidad médica");
        sustituto.setDesde("2025-04-01");
        sustituto.setHasta("2025-06-30");
        fupData.setSustituidoFupEntities(List.of(sustituto));

        // Datos del recurso
        RecursoFupEntity recurso = new RecursoFupEntity();
        recurso.setNumeroEmpleado(13579);
        recurso.setTipoNomina("Extraordinaria");
        recurso.setRfc("QRS246810TUV");
        recurso.setCurp("QRSA920456TUV");
        recurso.setPrimerApellido("Mendoza");
        recurso.setSegundoApellido("Vega");
        recurso.setNombre("Ana");
        recurso.setMotivo("Apoyo interinstitucional");
        recurso.setDesde("2025-04-15");
        recurso.setHasta("2025-10-15");
        fupData.setRecursoFupEntities(List.of(recurso));

        // Stub del método leerArchivoFUP para usar plantilla local
        lenient().doReturn(leerDesdeMiCompuArchivoFUP()).when(fupService).leerArchivoFUP();
    }

    public String leerDesdeMiCompuArchivoFUP() {
        try {
            File archivo = new File(
                    "C:\\Users\\frank\\OneDrive\\Desktop\\Sitema de Nominas\\Sistema de Nominas 2\\siapsez\\rh\\api\\recursos_humanos\\src\\main\\resources\\reportes\\FUP01.html");
            FileReader fr = new FileReader(archivo);
            BufferedReader br = new BufferedReader(fr);

            StringBuilder contenido = new StringBuilder();
            String linea;
            while ((linea = br.readLine()) != null) {
                contenido.append(linea).append("\n");
            }

            return contenido.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }

    }

    @Test
    void validaCreacionDePDF_conSpyYPlantillaHTML() throws Exception {

        fupService.generaFupPDFEnRuta(fupData, "C:\\Users\\frank\\OneDrive\\Documentos\\DocumentosPDF");

    }*/

    @Test
    void deberiaCambiarFechaNumeroaLetras(){

        String pattern = "dd/MM/yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);

        String fecha = simpleDateFormat.format(new Date());

        System.out.println(convertirFechaEnLetras(fecha));

    }

    public String convertirFechaEnLetras(String fechaInicial) {
        try {

            DateTimeFormatter formatterEntrada = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            // Parseamos el String a LocalDate
            LocalDate fecha = LocalDate.parse(fechaInicial, formatterEntrada);

            // Formateador de salida con formato mexicano
            DateTimeFormatter formatterSalida = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("es", "MX"));

            // Formateamos la fecha
            String fechaFormateada = fecha.format(formatterSalida);

            return fechaFormateada;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
