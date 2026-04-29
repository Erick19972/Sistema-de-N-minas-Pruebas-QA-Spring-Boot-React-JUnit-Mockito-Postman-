import { useState, useEffect } from "react";
import Card from "@utilitiesComponents/card/Card";
import FormField from "@common/FormField";
import { useNavigate, useParams } from "react-router-dom";
import { Button, Form } from "react-bootstrap";
import Swal from "sweetalert2";
import ConfiguracionNominaService from "@services/nominas/configuracion.nomina";
import { usePermission } from "@hooks/usePermission";
import { loadHook as loadState } from "@utils/lattice-design";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";

const FormularioParametroNomina = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(false);
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.CREAR_PARAMETRO);

  const [formData, setFormData] = useState({
    clave: "",
    descripcion: null,
    valor: "",
    tipodato: "TEXTO",
    desde: "",
    hasta: "",
    salarioMinimo: "",
    salarioMinimoMensual: "",
    valorUmaMensual: "",
    estatus: "",
  });

  useEffect(() => {
    if (id) {
      const cargarParametro = async () => {
        setIsLoading(true);
        try {
          const data = await ConfiguracionNominaService.getParametrosNominaById(
            id
          );
          setFormData(data);
          setFormData({
            clave: data.clave,
            descripcion: data.descripcion,
            valor: data.valor,
            tipodato: data.tipodato,
            desde: data.desde,
            hasta: data.hasta,
            salarioMinimo: data.salarioMinimo || "",
            salarioMinimoMensual: data.salarioMinimoMensual || "",
            valorUmaMensual: data.valorUmaMensual || "",
            estatus: data.estatus ? true : false,
          });
        } catch (error) {
          console.error("Error al cargar el parámetro:", error);
          Swal.fire(
            "Error",
            "No se pudo cargar la información del parámetro.",
            "error"
          );
        } finally {
          setIsLoading(false);
        }
      };
      cargarParametro();
    }
  }, [id]);

  // Maneja los cambios en cualquier campo del formulario
  const handleChange = ({ target }) => {
    const { name, value, type, checked } = target;
    const finalValue = type === "checkbox" ? checked : value;
    setFormData((prev) => ({
      ...prev,
      [name]: finalValue,
    }));
  };

  // Maneja el envío del formulario
  const handleSubmit = async (event) => {
    event.preventDefault();
    setIsLoading(true);

    const payload = {
      clave: formData.clave,
      tipodato: formData.tipodato,
      valor: formData.valor,
      descripcion: formData.descripcion || null,
      desde: Number(formData.desde) || null,
      hasta: Number(formData.hasta) || null,
      salarioMinimo: formData.salarioMinimo || null,
      salarioMinimoMensual: formData.salarioMinimoMensual || null,
      valorUmaMensual: formData.valorUmaMensual || null,
      estatus: formData.estatus ? 1 : 0,
    };

    try {
      if (id) {
        await ConfiguracionNominaService.updateParametroNomina(id, payload);
        console.log("Actualizando parámetro:", id, payload);
        Swal.fire(
          "¡Actualizado!",
          "El parámetro ha sido actualizado correctamente.",
          "success"
        );
      } else {
        await ConfiguracionNominaService.createParametroNomina(payload);
        console.log("Creando nuevo parámetro:", payload);
        Swal.fire(
          "¡Guardado!",
          "El nuevo parámetro ha sido creado correctamente.",
          "success"
        );
      }
      navigate("/nomina/configuracion-de-nomina/parametros-de-nomina");
    } catch (error) {
      console.error("Error al guardar el parámetro:", error);
      Swal.fire("Error", "Ocurrió un error al guardar el parámetro.", "error");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card
      title={id ? "Editar Parámetro de Nómina" : "Crear Parámetro de Nómina"}
    >
      <form onSubmit={handleSubmit}>
        <div className="row">
          <FormField
            label="Clave"
            name="clave"
            type="text"
            placeholder="Clave del Parámetro"
            value={formData.clave}
            onChange={handleChange}
            classContent="col-12 col-md-6 mb-3"
            required
          />
          <FormField
            label="Valor"
            name="valor"
            type={formData.tipodato == "TEXTO" ? "text" : "number"}
            placeholder="Valor del Parámetro"
            value={formData.valor}
            onChange={handleChange}
            classContent="col-12 col-md-6 mb-3"
            required
          />
          <FormField
            label="Descripción"
            name="descripcion"
            type="text"
            placeholder="Descripción del Parámetro"
            rows={3}
            value={formData.descripcion}
            onChange={handleChange}
            classContent="col-12 mb-3"
          />
          <FormField
            label="Tipo de Dato"
            name="tipodato"
            type="select"
            options={[
              { value: "TEXTO", label: "Texto" },
              { value: "NUMERICO", label: "Numérico" },
            ]}
            value={formData.tipodato}
            onChange={handleChange}
            classContent="col-12 col-md-4 mb-3"
          />
          <FormField
            label="Desde"
            name="desde"
            type="number"
            placeholder="Desde (Valor Mínimo)"
            value={formData.desde}
            onChange={handleChange}
            classContent="col-12 col-md-4 mb-3"
          />
          <FormField
            label="Hasta"
            name="hasta"
            type="number"
            placeholder="Hasta (Valor Máximo)"
            value={formData.hasta}
            onChange={handleChange}
            classContent="col-12 col-md-4 mb-3"
          />
          <FormField
            label="Valor UMA Mensual"
            name="valorUmaMensual"
            type="number"
            placeholder="Valor UMA Mensual"
            value={formData.valorUmaMensual}
            onChange={handleChange}
            classContent="col-12 col-md-4 mb-3"
          />
          <FormField
            label="Salario Mínimo Mensual"
            name="salarioMinimoMensual"
            type="number"
            placeholder="Salario Mínimo Mensual"
            value={formData.salarioMinimoMensual}
            onChange={handleChange}
            classContent="col-12 col-md-4 mb-3"
          />
          <div className="col-12 mb-4 mt-3">
            <Form.Group className="border p-3 rounded bg-light">
              <Form.Check
                type="switch"
                id="estatus-switch"
                name="estatus"
                label="Estatus del Parámetro (Inactivo / Activo)"
                checked={formData.estatus}
                onChange={handleChange}
              />
            </Form.Group>
          </div>
        </div>
        <hr className="my-4" />
        <div className="d-flex justify-content-end">
          <Button
            variant="secondary"
            className="me-3"
            onClick={() =>
              navigate("/nomina/configuracion-de-nomina/parametros-de-nomina")
            }
          >
            Cancelar
          </Button>
          {can("Alta Parámetro de Nómina") && (
            <Button type="submit" variant="primary" disabled={isLoading}>
              {isLoading ? "Guardando..." : id ? "Actualizar" : "Guardar"}
            </Button>
          )}
        </div>
      </form>
    </Card>
  );
};

export default FormularioParametroNomina;
