// Form.jsx
import { useEffect, useState } from "react";
import FormField from "../../../common/FormField";
import AccessService from "../../../../services/access.service";
import UserService from "../../../../services/user.service";
import Swal from "sweetalert2";
import selectFormatter from "../../../../functions/selectFormatter";
import EmpleadoService from "@services/empleado.service";
import ButtonSelector from "@common/ButtonSelector";

export default function FormularioCrearUsuario() {
  const [roles, setRoles] = useState([]);
  const [errorMessage, setErrorMessage] = useState("");
  const [rfcFounded, setRfcFounded] = useState(true);
  const [plazas, setPlazas] = useState([]);
  const [tipoUsuario, setTipoUsuario] = useState("1");
  const [idEmpleado, setIdEmpleado] = useState(null);
  const [saving, setSaving] = useState(false);

  const [formData, setFormData] = useState({
    userId: "",
    rfc: "",
    nombre: "",
    contraseña: "",
    rolSistemaId: "",
    plazaId: "",
  });

  const handleChange = async (e) => {
    const { name } = e.target;
    let { value } = e.target;

    if (name === "rfc") value = value.toUpperCase().trim();

    setFormData((prev) => ({ ...prev, [name]: value }));

    if (name === "rfc") {
      setIdEmpleado(null);

      if (value.length === 13) {
        // ✅ Validación temprana: RFC duplicado (antes de cualquier otra consulta)
        try {
          const existingUsers = await UserService.getUsers();
          const duplicate = Array.isArray(existingUsers)
            ? existingUsers.some(
                (u) => (u?.rfc || "").toUpperCase().trim() === value
              )
            : false;

          if (duplicate) {
            setErrorMessage("Este RFC ya está registrado en el sistema");
            setFormData((prev) => ({ ...prev, nombre: "" }));
            setPlazas([]);
            return; // detenemos el flujo para no consultar empleado/plazas
          }
        } catch {
          // Si falla la consulta de usuarios, no bloqueamos al usuario.
        }

        // Si es Externo, no consultamos empleado/plazas
        if (tipoUsuario === "2") {
          setErrorMessage("");
          setRfcFounded(true);
          return;
        }

        // Consulta de empleado por RFC
        const persona = await EmpleadoService.getEmpleadosPaginados(
          null,
          null,
          value
        );
        if (persona?.content?.length > 0) {
          const empleado = persona.content[0];
          setErrorMessage("");
          setRfcFounded(true);

          const empleadoId = empleado.idNumeroEmpleado;
          setIdEmpleado(empleadoId);

          const dataEmpleado = await EmpleadoService.getPlazasByEmpleadoId(
            empleadoId
          );
          setPlazas(dataEmpleado.plazas_actuales || []);

          setFormData((prev) => ({
            ...prev,
            nombre: `${empleado?.persona?.nombre ?? ""} ${
              empleado?.persona?.primerApellido ?? ""
            } ${empleado?.persona?.segundoApellido ?? ""}`.trim(),
          }));
        } else {
          setErrorMessage("RFC no encontrado");
          setRfcFounded(false);
          setFormData((prev) => ({ ...prev, nombre: "" }));
        }
      } else if (value.length === 0) {
        setErrorMessage("");
        setRfcFounded(true);
      } else {
        setFormData((prev) => ({ ...prev, nombre: "" }));
        setErrorMessage("RFC no válido");
        setRfcFounded(true);
      }
    }
  };

  const handleTipoUsuarioChange = (value) => {
    setTipoUsuario(value);
    setFormData((prev) => ({ ...prev, rfc: "", nombre: "", plazaId: "" }));
    setErrorMessage("");
    setRfcFounded(true);
    setIdEmpleado(null);
    setPlazas([]);
  };

  const handleSubmit = async () => {
    const rfc = (formData.rfc || "").toUpperCase().trim();
    const { nombre, contraseña, rolSistemaId } = formData;

    if (!rfc || !nombre.trim() || !contraseña.trim() || !rolSistemaId) {
      Swal.fire({
        icon: "error",
        title: "Campos incompletos",
        text: "Todos los campos marcados con * son obligatorios.",
      });
      return;
    }

    try {
      setSaving(true);

      // Duplicado por RFC (defensa extra)
      const existingUsers = await UserService.getUsers();
      const exists = Array.isArray(existingUsers)
        ? existingUsers.some((u) => (u?.rfc || "").toUpperCase().trim() === rfc)
        : false;

      if (exists) {
        setSaving(false);
        Swal.fire({
          icon: "warning",
          title: "RFC duplicado",
          text: "Ya existe un usuario registrado con este RFC. Verifica la información.",
        });
        return;
      }

      const dataToSend = {
        ...formData,
        rfc,
        numeroDeEmpleado: tipoUsuario === "1" ? idEmpleado : null,
      };

      const response = await UserService.createUser(dataToSend);

      if (response?.status === 200 || response?.status === 201) {
        Swal.fire({
          position: "center",
          icon: "success",
          title: "Usuario creado correctamente",
          showConfirmButton: false,
          timer: 1500,
        });
        setFormData({
          userId: "",
          rfc: "",
          nombre: "",
          contraseña: "",
          rolSistemaId: "",
          plazaId: "",
        });
        setPlazas([]);
        setIdEmpleado(null);
      } else {
        Swal.fire({
          icon: "error",
          title: "No se pudo crear el usuario",
          text: "Inténtalo de nuevo o contacta a soporte.",
        });
      }
    } catch (error) {
      const status = error?.response?.status;
      if (status === 409 || status === 422) {
        Swal.fire({
          icon: "warning",
          title: "RFC duplicado",
          text: "El RFC ya está registrado. No es posible crear el usuario nuevamente.",
        });
      } else {
        Swal.fire({
          icon: "error",
          title: "Error al guardar",
          text:
            error?.response?.data?.message ||
            error?.message ||
            "Ocurrió un error inesperado.",
        });
      }
    } finally {
      setSaving(false);
    }
  };

  useEffect(() => {
    const fetchData = async () => {
      const roles = await AccessService.getRolesSistema();
      setRoles(roles || []);
    };
    fetchData();
  }, []);

  return (
    <>
      <div className="mb-3">
        <ButtonSelector
          label="Tipo de Usuario"
          options={[
            // { label: "Empleado", value: "1" },
            // { label: "Externo", value: "2" },
          ]}
          value={tipoUsuario}
          allowDeselect={false}
          onChange={handleTipoUsuarioChange}
        />
      </div>

      <FormField
        className={errorMessage ? "" : "mb-2"}
        label="RFC"
        placeholder="* RFC"
        name="rfc"
        type="text"
        maxLength={13}
        value={formData.rfc}
        onChange={handleChange}
      />
      {errorMessage && <span className="text-danger mb-2">*{errorMessage}</span>}

      <FormField
        className="mb-2"
        label="Nombre Completo"
        placeholder="* Nombre Completo"
        name="nombre"
        type="text"
        value={formData.nombre}
        onChange={handleChange}
        disabled={tipoUsuario === "1" ? rfcFounded : false}
      />

      <FormField
        className="mb-2"
        label="Contraseña"
        placeholder="* Contraseña"
        name="contraseña"
        type="password"
        value={formData.contraseña}
        onChange={handleChange}
      />

      <FormField
        className="mb-2"
        label="Rol"
        placeholder="* Selecciona un Rol"
        name="rolSistemaId"
        type="select"
        options={selectFormatter(roles, "id", "nombre")}
        value={formData.rolSistemaId}
        onChange={handleChange}
      />

      {tipoUsuario === "1" && (
        <>
          <hr />
          <FormField
            className="mb-2"
            label="Plaza"
            placeholder={
              plazas.length > 0
                ? "* Selecciona una Plaza"
                : formData.rfc.length === 13
                ? "* El empleado no tiene plazas"
                : "* Ingresa un RFC válido"
            }
            name="plazaId"
            type="select"
            options={selectFormatter(plazas, "plazaConcat", "plazaConcat")}
            value={formData.plazaId}
            onChange={handleChange}
          />
        </>
      )}

      <div className="w-100 d-flex justify-content-end mt-3">
        <button onClick={handleSubmit} disabled={saving}>
          {saving ? "Guardando..." : "Guardar"}
        </button>
      </div>
    </>
  );
}
