import { Button, Form } from "react-bootstrap";
import Swal from "sweetalert2";
import dayjs from "dayjs";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom"; // <-- IMPORTADO
import { loadHook } from "@utils/lattice-design";
import { axiosInstance } from "@utils/axios.config";

import DocumentosAdicionalesService from "@services/documentosAdicionales.service";
import fupService from "@services/fupService";
import { JustificanteService } from "@services/control-asistencia/justificantes.service";

export default function FormJustificantes() {
  const navigate = useNavigate(); // <-- AÑADIDO
  const [usuario] = loadHook("useUsuario");
  const [motivos, setMotivos] = useState(null);
  const [currentMotivo, setCurrentMotivo] = useState(null);
  const [userData, setUserData] = useState({
    carga: "",
    adscripcion: "",
    cct: "",
    jefe: "",
    hora_inicio: dayjs().format("YYYY-MM-DD"),
    hora_fin: dayjs().format("YYYY-MM-DD"),
  });

  useEffect(() => {
    try {
      if (usuario) {
        axiosInstance
          .get("/recursos_humanos/catalogos/tipos-justificantes")
          .then((cat) => {
            const motivos = cat.data.map((mot) => ({
              value: mot.id,
              label: mot.nombre,
              orden: mot.orden,
              prefijo: mot.prefijo,
              dias: rangeInfo.dias.includes(mot.nombre),
              hora: rangeInfo.horas.includes(mot.nombre),
            }));
            setMotivos(motivos);
            setCurrentMotivo(motivos[0]);
          });
      }
    } catch (error) {
      console.error("Error al cargar tipos de justificantes:", error);
    }
  }, [usuario]);

  const handleSubmit = async () => {
    const { carga, adscripcion, cct, jefe, hora_inicio, hora_fin } = userData;
    try {
      // Generar PDF
      const body = {
        motivo: currentMotivo.label,
        rfc: usuario.rfc,
        nombres: usuario.nombre,
        p_apellido: "",
        s_apellido: "",
        carga,
        adscripcion,
        cct,
        jefe,
        hora_inicio,
        hora_fin,
        prefijo: currentMotivo.prefijo,
      };

      const response = await axiosInstance.post(
        "/recursos_humanos/nomina-motor-utilerias/pdfJustificante",
        body,
        { responseType: "blob" }
      );

      const pdfBlob = new Blob([response.data], { type: "application/pdf" });

      // Obtener info del empleado
      const { content } = await fupService.getEmpleadoPorRFC(usuario.rfc);
      const empleado = content[0];

      if (!empleado) {
        throw new Error(
          "No se pudo obtener la información del empleado desde fupService."
        );
      }

      // Guardar documento adicional
      const file = new File([pdfBlob], `${currentMotivo.label}.pdf`, {
        type: "application/pdf",
      });
      const formData = new FormData();
      formData.append("idNumeroEmpleado", empleado.idNumeroEmpleado);
      formData.append("numeroEmpleado", empleado.numeroEmpleado);
      formData.append("tipoDocumentoId", 45);
      formData.append("usuarioCargaId", usuario.id);
      formData.append("archivo", file);
      formData.append("monto", 0.0);
      await DocumentosAdicionalesService.createDocumentoAdicional(formData);

      // Crear registro de justificante
      const justificanteData = {
        empleadoId: empleado.idNumeroEmpleado,
        tipoJustificanteId: currentMotivo.value,
        usuarioCreadorId: usuario.id,
        fechaInicio: hora_inicio,
        fechaFin: hora_fin,
        motivo: `Justificante por: ${currentMotivo.label}`,
      };
      await JustificanteService.create(justificanteData);

      // --- INICIO DE MODIFICACIÓN EN LA ALERTA ---
      const pdfUrl = URL.createObjectURL(pdfBlob);

      Swal.fire({
        html: `
          <p>El justificante se ha generado y guardado correctamente.</p>
          <iframe src="${pdfUrl}" width="100%" height="500px" style="border:none;"></iframe>
        `,
        width: "80%",

        // Configuración de los botones
        showConfirmButton: true,
        confirmButtonText: "Descargar Documento",
        showDenyButton: true,
        denyButtonText: "Continuar",

        allowOutsideClick: false, // Evita que se cierre al hacer clic fuera
      }).then((result) => {
        // Si el usuario hace clic en "Descargar Documento"
        if (result.isConfirmed) {
          const a = document.createElement("a");
          a.href = pdfUrl;
          a.download = `${currentMotivo.label}.pdf`;
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
        }

        // Para cualquier otra acción (Continuar, cerrar, Esc), se redirige
        // Asegúrate que esta sea la ruta correcta a tu listado
        navigate("/portal-empleado/justificantes");
      });
      // --- FIN DE MODIFICACIÓN EN LA ALERTA ---
    } catch (error) {
      console.error("Error al generar o guardar el justificante:", error);
      Swal.fire({
        title: "Error",
        text: "No se pudo generar o guardar el justificante. Por favor, verifica los datos e intenta de nuevo.",
        icon: "error",
      });
    }
  };

  function updateMotivo(e) {
    const selected = e.target.value;
    const obj = motivos.find((mot) => selected == mot.value);
    setCurrentMotivo(obj);
  }

  return (
    <div className="w-50 d-flex flex-column gap-3">
      <div>
        <p style={{ fontWeight: 700 }} className="mb-3">
          Motivo:
        </p>
        {motivos && (
          <Form.Select
            defaultValue={motivos?.[0].value}
            onChange={updateMotivo}
          >
            {motivos.map((mot, idx) => (
              <option key={idx} value={mot.value}>
                {mot.label}
              </option>
            ))}
          </Form.Select>
        )}
      </div>

      <div
        className="d-grid gap-3 my-3"
        style={{
          gridTemplateColumns: "repeat(2, 1fr)",
        }}
      >
        {usuario && (
          <>
            <Form.Control type="text" value={usuario.rfc} disabled />
            <Form.Control type="text" value={usuario.nombre} disabled />
          </>
        )}
        <Form.Control
          type="text"
          onChange={(e) =>
            setUserData((prev) => ({
              ...prev,
              [e.target.name]: e.target.value,
            }))
          }
          value={userData.carga}
          name="carga"
          placeholder="Carga o Funcion"
        />
        <Form.Control
          type="text"
          onChange={(e) =>
            setUserData((prev) => ({
              ...prev,
              [e.target.name]: e.target.value,
            }))
          }
          value={userData.adscripcion}
          name="adscripcion"
          placeholder="Adscripción"
        />
        <Form.Control
          type="text"
          onChange={(e) =>
            setUserData((prev) => ({
              ...prev,
              [e.target.name]: e.target.value,
            }))
          }
          value={userData.cct}
          name="cct"
          placeholder="Clave Centro de Trabajo"
        />
        <Form.Control
          type="text"
          onChange={(e) =>
            setUserData((prev) => ({
              ...prev,
              [e.target.name]: e.target.value,
            }))
          }
          value={userData.jefe}
          name="jefe"
          placeholder="Nombre de Jefe Inmediato"
        />

        {currentMotivo && currentMotivo.dias && (
          <>
            <div>
              <p style={{ fontWeight: 700 }}>Fecha Inicio:</p>
              <Form.Control type="date" />
            </div>
            <div>
              <p style={{ fontWeight: 700 }}>Fecha Fin:</p>
              <Form.Control type="date" />
            </div>
          </>
        )}

        {currentMotivo && currentMotivo.hora && (
          <>
            <div>
              <p style={{ fontWeight: 700 }}>Hora Inicio:</p>
              <Form.Control type="time" />
            </div>
            <div>
              <p style={{ fontWeight: 700 }}>Hora Fin:</p>
              <Form.Control type="time" />
            </div>
          </>
        )}
      </div>

      <Button onClick={handleSubmit}>Descargar Formato</Button>
    </div>
  );
}

// ... (constante rangeInfo sin cambios)
const rangeInfo = {
  horas: [
    "Pase de entrada",
    "Pase de salida",
    "Lactancia",
    "Falla del sistema de registro de asistencia",
    "Falla en la lectura de huella digital",
    "Falla de luz",
  ],
  dias: [
    "Permiso por evento",
    "Comisión por servicio",
    "Consulta médica",
    "Cuidados maternales",
    "Licencia médica",
    "Incapacidad por gravidez",
    "Incapacidad médica",
    "Licencia sin goce de sueldo",
    "Permiso económico",
    "Permiso matrimonial",
    "Permiso por defunción",
    "Beca comisión",
    "Día inhábil",
    "Toma de edificio",
    "Contingencia ambiental",
    "Evento institucional",
    "Vacaciones",
    "Receso escolar",
    "Falla del sistema de registro de asistencia",
    "Cuidados familiares",
    "Cuidados paternales",
    "Asistir a honores a la bandera",
    "En proceso de cambio de adscripción",
    "Falla en la lectura de huella digital",
    "Reunión o comisión sindical",
    "Permiso por el día del servidor público",
    "Falla de luz",
    "Para crianza de hijos menores de 2 años",
    "Licencia pre-pensionaria",
  ],
};
