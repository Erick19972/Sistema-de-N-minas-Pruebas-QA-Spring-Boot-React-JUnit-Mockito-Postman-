import FormField from "@common/FormField";
import RecibosNominaService from "@services/nominas/recibos.service";
import Card from "@utilitiesComponents/card/Card";
import { useEffect, useState } from "react";
import { Form } from "react-bootstrap";
import { useNavigate } from "react-router-dom";
import { loadHook as loadState } from "@utils/lattice-design";
import Swal from "sweetalert2";
import ParametrosService from "@services/parametros.service";
import EmpleadoService from "@services/empleado.service";
import PlazaService from "@services/plaza.service";

const FormularioRecibosNomina = () => {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [rfc, setRfc] = useState("");
  const [empleadoName, setEmpleadoName] = useState();
  const [plazas, setPlazas] = useState([]);
  const [plazasOptions, setPlazasOptions] = useState([]);
  const [formData, setFormData] = useState({
    idRegistroEmpleado: "",
    idPlazaNomina: "",
    numeroCheque: "",
    fechaPago: "",
    periodoInicial: "",
    periodoFinal: "",
    filePdf: null,
    fileXml: null,
  });

  const handleChange = (e) => {
    if (e.target.type === "file") {
      setFormData({ ...formData, [e.target.name]: e.target.files[0] });
    } else {
      setFormData({ ...formData, [e.target.name]: e.target.value });
    }
  };

  const handleSubmit = async () => {
    setIsLoading(true);

    const sizeParam = await ParametrosService.getParametroById(15);
    const maxFileSize = parseFloat(sizeParam.valor_parametro) * 1024 * 1024;

    if (formData.filePdf.size > maxFileSize) {
      setIsLoading(false);
      await Swal.fire({
        title: "Archivo PDF demasiado grande",
        text: `El archivo PDF debe pesar menos de ${sizeParam.valor_parametro}MB.`,
        icon: "warning",
        confirmButtonText: "Aceptar",
      });
      return;
    }

    RecibosNominaService.createRecibo(formData)
      .then((response) => {
        setIsLoading(false);
        Swal.fire({
          title: "Recibo de Nómina guardado correctamente",
          icon: "success",
          showCancelButton: false,
          timer: 2000,
        });
        navigate("../administracion-de-sistema/carga-masiva/recibos-nomina");
      })
      .catch((err) => {
        console.error(err);
        setIsLoading(false);
        Swal.fire({
          title: "Ocurrio un error al guardar el recibo",
          text: "Intentalo de nuevo",
          icon: "error",
          showCancelButton: false,
          timer: 2000,
        });
      });
  };

  const fetchEmpleadoByRfc = async (rfc) => {
    const { content = [] } =
      (await EmpleadoService.getEmpleadosPaginados("", "", rfc)) || {};

    if (content.length === 1) {
      const empleado = content[0];
      setFormData((prev) => ({
        ...prev,
        idRegistroEmpleado: empleado.idNumeroEmpleado,
      }));

      const {
        nombre = "",
        primerApellido = "",
        segundoApellido = "",
      } = empleado.persona || {};
      setEmpleadoName(`${nombre} ${primerApellido} ${segundoApellido}`.trim());
    }
  };

  const fetchPlazas = async (id) => {
    if (id) {
      const plazas = await EmpleadoService.getPlazasByEmpleadoId(id);
      console.log(plazas);
      let options = plazas.plazas_actuales.map((p) => {
        return { value: p.id, label: p.plazaConcat };
      });
      setPlazasOptions(options);
    } else {
      const plazas = await PlazaService.getPlazasCapitalHumanoVacante();
      console.log(plazas);
    }
  };

  useEffect(() => {
    if (rfc.length === 13) {
      fetchEmpleadoByRfc(rfc);
    } else {
      setFormData((prev) => ({
        ...prev,
        idRegistroEmpleado: "",
      }));
      setEmpleadoName("");
    }
  }, [rfc]);

  useEffect(() => {
    if (formData.idRegistroEmpleado) {
      fetchPlazas(formData.idRegistroEmpleado);
    }
  }, [formData.idRegistroEmpleado]);

  useEffect(() => {
    fetchPlazas();
  }, []);

  return (
    <Card title="Formulario de Recibos">
      <div className="row d-flex">
        <FormField
          className="col-4"
          label="RFC"
          name="rfc"
          placeholder="Ingresa el RFC del empleado"
          value={rfc}
          onChange={(e) => {
            setRfc(e.target.value);
          }}
          maxLength={13}
        />
      </div>
      {formData.idRegistroEmpleado && (
        <>
          <div className="row">
            <div className="col-md-4">
              <FormField
                label="Empleado"
                name="empleadoName"
                placeholder="Ingrese el id del empleado"
                value={empleadoName}
                disabled
              />
            </div>
            <div className="col-md-4">
              <FormField
                label="Plaza Nomina"
                name="idPlazaNomina"
                type="select"
                options={plazasOptions}
                value={formData.idPlazaNomina}
                onChange={handleChange}
              />
            </div>
            <div className="col-md-4">
              <FormField
                label="# Cheque"
                name="numeroCheque"
                placeholder="Ingrese el número del cheque"
                value={formData.numeroCheque}
                onChange={handleChange}
              />
            </div>
          </div>

          <div className="row">
            <div className="col-md-4">
              <FormField
                label="Fecha de Pago"
                name="fechaPago"
                type="date"
                value={formData.fechaPago}
                onChange={handleChange}
              />
            </div>
            <div className="col-md-4">
              <FormField
                label="Periodo Inicial"
                name="periodoInicial"
                type="date"
                value={formData.periodoInicial}
                onChange={handleChange}
              />
            </div>
            <div className="col-md-4">
              <FormField
                label="Periodo Final"
                name="periodoFinal"
                type="date"
                value={formData.periodoFinal}
                onChange={handleChange}
              />
            </div>
          </div>

          <div className="row">
            <div className="col-md-6">
              <Form.Group>
                <Form.Label style={{ fontWeight: "700" }}>
                  Archivo PDF:{" "}
                </Form.Label>
                <Form.Control
                  type="file"
                  name="filePdf"
                  onChange={handleChange}
                  accept="application/pdf"
                />
              </Form.Group>
            </div>
            <div className="col-md-6">
              <Form.Group>
                <Form.Label style={{ fontWeight: "700" }}>
                  Archivo XML:
                </Form.Label>
                <Form.Control
                  type="file"
                  name="fileXml"
                  onChange={handleChange}
                  accept="application/xml"
                />
              </Form.Group>
            </div>
          </div>

          <hr />

          <div className="d-flex">
            <button className="btn">Cargar carpeta</button>
            <button
              className="btn ms-auto"
              onClick={() =>
                navigate(
                  "../administracion-de-sistema/carga-masiva/recibos-nomina"
                )
              }
            >
              Cancelar
            </button>
            <button className="btn ms-3" onClick={handleSubmit}>
              Guardar
            </button>
          </div>
        </>
      )}
    </Card>
  );
};

export default FormularioRecibosNomina;
