import { FormControl, InputLabel, MenuItem, Select } from "@mui/material";
import { useEffect, useState } from "react";
import { Button, Form } from "react-bootstrap";

/**
 * Barra de herramientas con input:text para búsqueda, select para tipo de filtro y opciones para exportar tablas
 * @param {Array} opcionesFiltro - Arreglo para mapear opciones de filtro
 * @returns {JSX} Barra de Herramientas con multiples opciones y acciones
 */
export default function ActionsToolbar({
  opcionesFiltro,
  onSearch,
  secondaryActions,
  statusArr,
  filterTitle,
}) {
  const initialFiltro = opcionesFiltro[0].value;
  const [filtroOpt, setFiltroOpt] = useState(initialFiltro);
  const [filtroValue, setFiltroValue] = useState(
    (initialFiltro == "estatusId" && `${statusArr[0].value}`) ||
      (initialFiltro == "estatus" && "null") ||
      ""
  );

  useEffect(() => {
    if (filtroOpt != "estatus" && filtroOpt != "estatusId") {
      setFiltroValue("");
    }
  }, [filtroOpt]);

  return (
    <div className="ActionsToolbar d-flex gap-3 w-100 justify-content-between mb-2">
      <div className="d-flex align-items-center gap-2 w-50">
        {filtroOpt == "estatus" && (
          <Form.Group>
            <Form.Label className="fw-bold">{filterTitle}</Form.Label>
            <Form.Select
              className="mb-4"
              value={filtroValue}
              onChange={(e) => {
                setFiltroValue(e.target.value);
              }}
              style={{ width: "20rem", height: "3.4rem" }}
            >
              {/* <option value="">Todos</option> */}
              <option value="null">Pendientes</option>
              <option value="true">Validado</option>
              <option value="false">Rechazado</option>
            </Form.Select>
          </Form.Group>
        )}
        {filtroOpt == "estatusId" && (
          <Form.Group>
            <Form.Label className="fw-bold">{filterTitle}</Form.Label>
            <Form.Select
              className="mb-4"
              value={filtroValue}
              onChange={(e) => {
                setFiltroValue(e.target.value);
              }}
              style={{ width: "20rem", height: "3.4rem" }}
            >
              {statusArr &&
                statusArr.map((statusObj, idx) => {
                  return (
                    <option key={idx} value={statusObj.value}>
                      {statusObj.title}
                    </option>
                  );
                })}
            </Form.Select>
          </Form.Group>
        )}
        {filtroOpt != "estatus" && filtroOpt != "estatusId" && (
          <Form.Group>
            <Form.Label className="fw-bold">{filterTitle}</Form.Label>
            <Form.Control
              className="mb-4"
              type="text"
              placeholder="Escribe aquí"
              value={filtroValue}
              onChange={(e) => {
                setFiltroValue(e.target.value);
              }}
              style={{ width: "20rem", height: "3.4rem" }}
              onKeyUp={(e) => {
                if (e.key == "Enter") {
                  onSearch(filtroOpt, filtroValue);
                }
              }}
            />
          </Form.Group>
        )}

        <Button
          style={{ height: "3.4rem", boxShadow: "none" }}
          onClick={() => {
            onSearch(filtroOpt, filtroValue);
          }}
        >
          Buscar
        </Button>
        <FiltrosSelect
          opcionesFiltro={opcionesFiltro}
          filtroOpt={filtroOpt}
          setFiltroOpt={setFiltroOpt}
        />
      </div>

      <div className="SecondaryActions d-flex align-items-start gap-2">
        {secondaryActions}
        {/* <Button>PDF</Button>
                <Button>Excel</Button> */}
      </div>
      {/* <SecondaryActions /> */}
    </div>
  );
}

/**
 * Sub-Componente para seleccionar el filtro
 * @param {Array} filtros - Arreglo con objetos
 * @param {Object} filtros[filtro] - Arreglo con claves {value, title} para opciones de SELECT
 * @returns {JSX} SELECT para elegir el tipo de filtro
 */
function FiltrosSelect({ opcionesFiltro, filtroOpt, setFiltroOpt }) {
  const handleChange = (event) => {
    setFiltroOpt(event.target.value);
  };

  return (
    <FormControl sx={{ width: "8rem" }}>
      <InputLabel id="demo-simple-select-label">Filtro</InputLabel>
      <Select
        labelId="demo-simple-select-label"
        id="demo-simple-select"
        value={filtroOpt}
        label="Filtro"
        onChange={handleChange}
      >
        {opcionesFiltro.map((f) => {
          return (
            <MenuItem key={f.value} value={f.value}>
              {f.title}
            </MenuItem>
          );
        })}
      </Select>
    </FormControl>
  );
}
