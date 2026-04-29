import { Button, Form } from "react-bootstrap";
import Swal from "sweetalert2";
import dayjs from "dayjs";
import { useEffect, useState } from "react";
import { loadHook } from "@utils/lattice-design";
import { axiosInstance } from "@utils/axios.config";

import DocumentosAdicionalesService from "@services/documentosAdicionales.service";
import { JustificanteService } from "@services/control-asistencia/justificantes.service";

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

export default function FormJustificantes({ empleado, onClose }) {
  const [usuario] = loadHook("useUsuario");
  const [motivos, setMotivos] = useState(null);
  const [currentMotivo, setCurrentMotivo] = useState(null);
  const [porHoras, setPorHoras] = useState(false);

  const [userData, setUserData] = useState({
    carga: "",
    adscripcion: "",
    cct: "",
    jefe: "",
    fecha_inicio: dayjs().format("YYYY-MM-DD"),
    fecha_fin: dayjs().format("YYYY-MM-DD"),
    hora_inicio: dayjs().format("HH:mm"),
    hora_fin: dayjs().format("HH:mm"),
  });

  useEffect(() => {
    try {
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
    } catch (error) {
      console.error("Error al cargar tipos de justificantes:", error);
    }
  }, []);

  const handleSubmit = async () => {
    const {
      carga,
      adscripcion,
      cct,
      jefe,
      fecha_inicio,
      fecha_fin,
      hora_inicio,
      hora_fin,
    } = userData;

    const inicio = porHoras ? hora_inicio : fecha_inicio;
    const fin = porHoras ? hora_fin : fecha_fin;

    try {
      const body = {
        motivo: currentMotivo.label,
        rfc: empleado.persona.rfc,
        nombres: empleado.persona.nombre,
        p_apellido: empleado.persona.primerApellido,
        s_apellido: empleado.persona.segundoApellido,
        carga,
        adscripcion,
        cct,
        jefe,
        hora_inicio: inicio,
        hora_fin: fin,
        prefijo: currentMotivo.prefijo,
      };

      const response = await axiosInstance.post(
        "/recursos_humanos/nomina-motor-utilerias/pdfJustificante",
        body,
        { responseType: "blob" }
      );

      const pdfBlob = new Blob([response.data], { type: "application/pdf" });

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
      const docResponse =
        await DocumentosAdicionalesService.createDocumentoAdicional(formData);

      const justificanteData = {
        empleadoId: empleado.idNumeroEmpleado,
        tipoJustificanteId: currentMotivo.value,
        documentoAdicionalId: docResponse.data.id,
        usuarioCreadorId: usuario.id,
        fechaInicio: fecha_inicio,
        fechaFin: porHoras ? fecha_inicio : fecha_fin,
        horaInicio: porHoras ? hora_inicio : null,
        horaFin: porHoras ? hora_fin : null,
        motivo: `Justificante por: ${currentMotivo.label}`,
      };
      await JustificanteService.create(justificanteData);

      const pdfUrl = URL.createObjectURL(pdfBlob);

      Swal.fire({
        html: `
          <p>El justificante se ha generado y guardado correctamente.</p>
          <iframe src="${pdfUrl}" width="100%" height="500px" style="border:none;"></iframe>
        `,
        width: "80%",
        showConfirmButton: true,
        confirmButtonText: "Descargar Documento",
        showDenyButton: true,
        denyButtonText: "Continuar",
        allowOutsideClick: false,
      }).then((result) => {
        if (result.isConfirmed) {
          const a = document.createElement("a");
          a.href = pdfUrl;
          a.download = `${currentMotivo.label}.pdf`;
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
        }
        onClose();
      });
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

  const handleInputChange = (e) => {
    setUserData((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handlePorHorasChange = (e) => {
    setPorHoras(e.target.checked);
  };

  return (
    <div className="d-flex flex-column gap-3">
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
        <Form.Control type="text" value={empleado.persona.rfc} disabled />
        <Form.Control
          type="text"
          value={`${empleado.persona.nombre} ${empleado.persona.primerApellido}`}
          disabled
        />
        <Form.Control
          type="text"
          onChange={handleInputChange}
          value={userData.carga}
          name="carga"
          placeholder="Carga o Funcion"
        />
        <Form.Control
          type="text"
          onChange={handleInputChange}
          value={userData.adscripcion}
          name="adscripcion"
          placeholder="Adscripción"
        />
        <Form.Control
          type="text"
          onChange={handleInputChange}
          value={userData.cct}
          name="cct"
          placeholder="Clave Centro de Trabajo"
        />
        <Form.Control
          type="text"
          onChange={handleInputChange}
          value={userData.jefe}
          name="jefe"
          placeholder="Nombre de Jefe Inmediato"
        />
      </div>

      <Form.Check
        type="checkbox"
        id="por-horas-check"
        label="Justificante por horas"
        checked={porHoras}
        onChange={handlePorHorasChange}
        className="mb-2"
      />

      <div
        className="d-grid gap-3"
        style={{
          gridTemplateColumns: "repeat(2, 1fr)",
        }}
      >
        {!porHoras ? (
          <>
            <div>
              <p style={{ fontWeight: 700 }}>Fecha Inicio:</p>
              <Form.Control
                type="date"
                name="fecha_inicio"
                value={userData.fecha_inicio}
                onChange={handleInputChange}
              />
            </div>
            <div>
              <p style={{ fontWeight: 700 }}>Fecha Fin:</p>
              <Form.Control
                type="date"
                name="fecha_fin"
                value={userData.fecha_fin}
                onChange={handleInputChange}
              />
            </div>
          </>
        ) : (
          <>
            <div>
              <p style={{ fontWeight: 700 }}>Fecha:</p>
              <Form.Control
                type="date"
                name="fecha_inicio"
                value={userData.fecha_inicio}
                onChange={handleInputChange}
              />
            </div>
            <div></div>
            <div>
              <p style={{ fontWeight: 700 }}>Hora Inicio:</p>
              <Form.Control
                type="time"
                name="hora_inicio"
                value={userData.hora_inicio}
                onChange={handleInputChange}
              />
            </div>
            <div>
              <p style={{ fontWeight: 700 }}>Hora Fin:</p>
              <Form.Control
                type="time"
                name="hora_fin"
                value={userData.hora_fin}
                onChange={handleInputChange}
              />
            </div>
          </>
        )}
      </div>

      <Button onClick={handleSubmit} className="mt-3">
        Generar y Guardar Justificante
      </Button>
    </div>
  );
}
