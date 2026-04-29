import { useEffect, useState, useMemo } from "react";
import { Button, Form, Modal } from "react-bootstrap";
import { LinearProgress } from "@mui/material";
import Swal from "sweetalert2";
import { FaTrash } from "react-icons/fa6";
import PlazaService from "@services/plaza.service";
import TableContainer from "@common/TableContainer";

export default function DividirPlazaModal({ show, handleClose, plaza }) {
  const [isModalLoading, setIsModalLoading] = useState(false);
  const [plazasDivididas, setPlazasDivididas] = useState([]);
  const [nombrePuestoEditable, setNombrePuestoEditable] = useState("");
  const [dropdownPuestoAbierto, setDropdownPuestoAbierto] = useState(false);
  const [modo, setModo] = useState("descompactar");
  const [divisiones, setDivisiones] = useState([]);
  const [puedeAgregarFila, setPuedeAgregarFila] = useState(false);
  const [plazasSeleccionadas, setPlazasSeleccionadas] = useState(new Set());

  useEffect(() => {
    if (plaza) {
      const handleOpenDividir = async () => {
        setNombrePuestoEditable(plaza.puestoName || "");
        setIsModalLoading(true);
        setPlazasDivididas([]);
        setDivisiones([]);
        setModo("descompactar");

        try {
          const divisionesCargadas = await PlazaService.getPlazaDivisiones(
            plaza.plaza_id
          );
          if (divisionesCargadas && divisionesCargadas.length > 0) {
            setPlazasDivididas(divisionesCargadas);
            setPuedeAgregarFila(false);
          } else {
            setPuedeAgregarFila(true);
          }
        } catch (error) {
          console.error("Error al obtener las divisiones:", error);
          setPuedeAgregarFila(true);
        } finally {
          setIsModalLoading(false);
        }
      };

      handleOpenDividir();
    }
  }, [plaza]);

  const horasTotalesPlaza = Number(plaza?.horas || 0);

  const horasYaAsignadas = plazasDivididas.reduce(
    (acc, div) => acc + Number(div.horas || 0),
    0
  );
  const horasNuevasAsignadas = divisiones.reduce(
    (acc, div) => acc + Number(div.horas || 0),
    0
  );

  const { horasDisponibles, horasRestantes } = useMemo(() => {
    const disponibles = horasTotalesPlaza - horasYaAsignadas;
    const restantes = disponibles - horasNuevasAsignadas;
    return { horasDisponibles: disponibles, horasRestantes: restantes };
  }, [horasTotalesPlaza, horasYaAsignadas, horasNuevasAsignadas]);

  //COMPACTAR
  const handleToggleSeleccion = (id) => {
    const newSelection = new Set(plazasSeleccionadas);
    if (newSelection.has(id)) {
      newSelection.delete(id);
    } else {
      newSelection.add(id);
    }
    setPlazasSeleccionadas(newSelection);
  };

  const totalHorasCompactadas = useMemo(() => {
    return plazasDivididas
      .filter((p) => plazasSeleccionadas.has(p.id))
      .reduce((acc, p) => acc + Number(p.horas), 0);
  }, [plazasDivididas, plazasSeleccionadas]);

  const handleChangeModo = () => {
    const nuevoModo = modo === "descompactar" ? "compactar" : "descompactar";
    let hayCambios = false;

    if (modo === "descompactar" && divisiones.length > 0) {
      hayCambios = true;
    }
    if (modo === "compactar" && plazasSeleccionadas.size > 0) {
      hayCambios = true;
    }

    if (hayCambios) {
      Swal.fire({
        title: "Descartar cambios",
        text: "Hay cambios sin guardar. Si cambias de modo, se perderán. ¿Deseas continuar?",
        icon: "warning",
        showCancelButton: true,
        confirmButtonText: "Sí, continuar",
        cancelButtonText: "Cancelar",
      }).then((result) => {
        if (result.isConfirmed) {
          setDivisiones([]);
          setPlazasSeleccionadas(new Set());
          setModo(nuevoModo);
        }
      });
    } else {
      setModo(nuevoModo);
    }
  };

  const handleGuardarCambios = () => {
    if (modo === "descompactar") {
      if (horasRestantes < 0) {
        Swal.fire(
          "Error",
          "Las horas asignadas exceden las disponibles.",
          "error"
        );
        return;
      }
      console.log("Guardando nuevas divisiones (descompactación):", divisiones);
      Swal.fire(
        "Éxito",
        "Nuevas divisiones guardadas.",
        "success"
      );
    } else if (modo === "compactar") {
      if (plazasSeleccionadas.size < 2) {
        Swal.fire(
          "Error",
          "Debes seleccionar al menos dos plazas para compactar.",
          "error"
        );
        return;
      }
      const nuevaPlazaCompactada = {
        id: `compactada-${Date.now()}`,
        puestoName: nombrePuestoEditable,
        horas: totalHorasCompactadas,
      };

      const plazasNoSeleccionadas = plazasDivididas.filter(
        (p) => !plazasSeleccionadas.has(p.id)
      );

      setPlazasSeleccionadas(new Set());
      setModo("descompactar");
      console.log(
        "Guardando compactación de plazas con IDs:",
        Array.from(plazasSeleccionadas)
      );
      console.log("Total de horas compactadas:", totalHorasCompactadas);
      Swal.fire(
        "Éxito",
        `Plazas compactadas con un total de ${totalHorasCompactadas} horas (simulación).`,
        "success"
      );
    }
    handleClose();
  };

  const handleDesmontar = (index) => {
    const plazaADesmontar = plazasDivididas[index];
    Swal.fire({
      title: "¿Estás seguro?",
      text: `Se desmontará la plaza "${nombrePuestoEditable}" con ${plazaADesmontar.horas} horas.`,
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, desmontar",
      cancelButtonText: "Cancelar",
    }).then((result) => {
      if (result.isConfirmed) {
        const nuevasPlazas = [...plazasDivididas];
        nuevasPlazas.splice(index, 1);
        setPlazasDivididas(nuevasPlazas);
        setPuedeAgregarFila(true);

        Swal.fire(
          "¡Desmontado!",
          "La plaza ha sido desmontada y las horas están disponibles.",
          "success"
        );
      }
    });
  };

  const handleAgregarFila = () => {
    const ultimaFila = divisiones[divisiones.length - 1];
    if (
      divisiones.length > 0 &&
      (!ultimaFila.horas || Number(ultimaFila.horas) <= 0)
    ) {
      Swal.fire({
        icon: "error",
        title: "Acción inválida",
        text: "Debes ingresar un valor mayor a cero en las horas de la fila actual antes de agregar una nueva.",
      });
      return;
    }
    setDivisiones([...divisiones, { puesto: nombrePuestoEditable, horas: "" }]);
  };

  const handleInputChange = (index, field, value) => {
    const nuevasDivisiones = [...divisiones];
    nuevasDivisiones[index][field] = value;
    setDivisiones(nuevasDivisiones);
  };

  const handleEliminarFila = (index) => {
    const nuevasDivisiones = [...divisiones];
    nuevasDivisiones.splice(index, 1);
    setDivisiones(nuevasDivisiones);
  };

  const handleDividir = async () => {
    const puestosValidos = (plazaSeleccionada?.puestosRelacionados || []).map(
      (p) => p.puestoName
    );
    if (!puestosValidos.includes(nombrePuestoEditable)) {
      Swal.fire({
        icon: "error",
        title: "Puesto inválido",
        text: `El puesto "${nombrePuestoEditable}" no corresponde a la clave federal de esta plaza.`,
      });
      return;
    }

    if (horasRestantes < 0) {
      Swal.fire({
        icon: "error",
        title: "Horas excedidas",
        text: `Estás intentando asignar ${horasNuevasAsignadas} horas, pero solo tienes ${horasDisponibles} disponibles.`,
      });
      return;
    }

    const payload = {
      horasTotales: horasNuevasAsignadas,
      presupuestoTotal: totalPresupuesto,
      plazas: divisiones.map((fila) => ({
        horas: Number(fila.horas),
        presupuesto: Number(fila.presupuesto),
      })),
    };

    try {
      const response = await PlazaService.dividirPlazaManual(payload);
      console.log("✅ Resultado de la división:");
      console.table(response);
      setShowDividirModal(false);
      setDivisiones([{ puesto: "", horas: "", presupuesto: "" }]);
      alert("División realizada correctamente.");
    } catch (error) {
      console.error("❌ Error al dividir la plaza:", error);
      alert("Ocurrió un error al dividir la plaza.");
    }
  };

  if (!plaza) {
    return null;
  }

  const cabecerasTablaCompactar = [" ", "Puesto", "Horas"];
  const cabecerasTablaDescompactar = ["Puesto", "Horas", ""];

  return (
    <Modal show={show} onHide={handleClose} size="lg" centered>
      <Modal.Header closeButton>
        <Modal.Title>Dividir plaza presupuestal</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        <div style={{ minWidth: "750px", padding: "1rem" }}>
          {isModalLoading && <LinearProgress />}

          <div className="row mb-3">
            <div className="col-md-8">
              <p className="mb-1">
                <strong>Centro de Trabajo:</strong> {plaza.claveCct || "—"}
              </p>
              <p className="mb-1">
                <strong>Clave Federal:</strong> {plaza.cvefed || "—"}
              </p>
              <p className="mb-1">
                <strong>Puesto:</strong> {nombrePuestoEditable || "—"}
              </p>
              <p className="mb-1">
                <strong>Categoría:</strong> {plaza.categoriaName || "—"}
              </p>
            </div>
            <div className="col-md-4 text-md-end">
              <h6 className="fw-bold">
                {modo === "compactar"
                  ? "Total Horas a Compactar"
                  : "Horas Disponibles"}
              </h6>
              <p className="fs-4">
                {modo === "compactar" ? totalHorasCompactadas : horasRestantes}
              </p>
            </div>
          </div>
          <div className="mt-3 mb-3">
            <Button
              variant="dark"
              className="w-100 "
              onClick={handleChangeModo}
            >
              {modo === "descompactar" ? "Compactar" : "Descompactar"}
            </Button>
          </div>
          <hr />
          {plazasDivididas.length > 0 && (
            <div className="mb-3">
              <TableContainer
                id="PlazasAsignadas"
                tableHeads={
                  modo === "compactar"
                    ? cabecerasTablaCompactar
                    : cabecerasTablaDescompactar
                }
                withCard={false}
              >
                {plazasDivididas.map((division, index) => (
                  <tr key={division.id || index}>
                    {modo === "compactar" && (
                      <td className="text-center">
                        <Form.Check
                          type="checkbox"
                          checked={plazasSeleccionadas.has(division.id)}
                          onChange={() => handleToggleSeleccion(division.id)}
                        />
                      </td>
                    )}
                    <td>{nombrePuestoEditable}</td>
                    <td>{division.horas || "0"}</td>
                    {modo === "descompactar" && (
                      <td className="text-center">
                        <Button
                          variant="outline-danger"
                          size="sm"
                          onClick={() => handleDesmontar(index)}
                        >
                          Descompactar
                        </Button>
                      </td>
                    )}
                  </tr>
                ))}
              </TableContainer>
            </div>
          )}
          {modo === "descompactar" && (
            <>
              {divisiones.map((fila, index) => (
                <div key={index} className="d-flex align-items-center mb-2">
                  <Form.Control
                    type="text"
                    value={nombrePuestoEditable}
                    readOnly
                    className="me-3"
                  />
                  <Form.Control
                    type="number"
                    placeholder="Horas"
                    value={fila.horas}
                    onChange={(e) =>
                      handleInputChange(index, "horas", e.target.value)
                    }
                    style={{ width: "120px" }}
                    className="me-3"
                  />
                  <Button
                    variant="outline-danger"
                    onClick={() => handleEliminarFila(index)}
                    className="d-flex align-items-center justify-content-center"
                    style={{ width: "40px", height: "40px" }}
                  >
                    <FaTrash />
                  </Button>
                </div>
              ))}

              {puedeAgregarFila && (
                <div className="mt-3">
                  <Button
                    variant="dark"
                    className="w-100"
                    onClick={handleAgregarFila}
                  >
                    + Nueva fila
                  </Button>
                </div>
              )}
            </>
          )}
        </div>
        {(modo === "compactar" || puedeAgregarFila) && (
          <Form.Group className="mt-4" style={{ position: "relative" }}>
            <Form.Label className="fw-bold">
              Editar Nombre del Puesto
            </Form.Label>
            <Form.Control
              type="text"
              value={nombrePuestoEditable}
              onChange={(e) => setNombrePuestoEditable(e.target.value)}
              onFocus={() => setDropdownPuestoAbierto(true)}
              onBlur={() =>
                setTimeout(() => setDropdownPuestoAbierto(false), 150)
              }
            />
            {dropdownPuestoAbierto && (
              <ul
                style={{
                  position: "absolute",
                  top: "100%",
                  left: 0,
                  right: 0,
                  maxHeight: "200px",
                  overflowY: "auto",
                  backgroundColor: "#fff",
                  border: "1px solid #ccc",
                  borderRadius: "4px",
                  zIndex: 1050,
                  padding: "4px 0",
                  listStyle: "none",
                }}
              >
                {(plaza?.puestosRelacionados || [])
                  .filter((p) =>
                    p.puestoName
                      .toLowerCase()
                      .includes(nombrePuestoEditable.toLowerCase())
                  )
                  .map((puesto, i) => (
                    <li
                      key={i}
                      onMouseDown={() =>
                        setNombrePuestoEditable(puesto.puestoName)
                      }
                      className="px-3 py-2"
                      style={{ cursor: "pointer" }}
                      onMouseEnter={(e) =>
                        (e.currentTarget.style.backgroundColor = "#f0f0f0")
                      }
                      onMouseLeave={(e) =>
                        (e.currentTarget.style.backgroundColor = "transparent")
                      }
                    >
                      {puesto.puestoName}
                    </li>
                  ))}
              </ul>
            )}
          </Form.Group>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button variant="secondary" onClick={handleClose}>
          Cerrar
        </Button>
        <Button variant="primary" onClick={handleGuardarCambios}>
          {modo === "compactar" ? "Compactar Plaza" : "Descompactar Plaza"}
        </Button>
      </Modal.Footer>
    </Modal>
  );
}
