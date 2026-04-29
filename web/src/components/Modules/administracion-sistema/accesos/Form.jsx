import FormField from "../../../common/FormField";
import { Form } from "react-bootstrap";
import React, { useEffect, useState } from "react";
import AccessService from "../../../../services/access.service";
import Swal from "sweetalert2";
import { loadHook as loadState } from "@utils/lattice-design";
import selectFormatter from "../../../../functions/selectFormatter";
import { BsFillShieldLockFill } from "react-icons/bs";
import PermisosServices from "@services/permisos.service";
import ModalPermisos from "../permisos/ModalPermisos";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { use } from "react";

export default function FormularioAccesos() {
  const [showModalPermisos, setShowModalPermisos] = useState(false);
  const [permisos, setPermisos] = useState([]);
  const [accesses, setAccesses] = useState([]);
  const [roles, setRoles] = useState([]);
  const [selectedRol, setSelectedRol] = useState();
  const [selectedAccesses, setSelectedAccesses] = useState([]);
  const [selectedPermisos, setSelectedPermisos] = useState([]);
  const [viewPermisos, setViewPermisos] = useState([]);
  const [isLoading, setIsLoading] = loadState("useLoader");
  usePermissionScreens([PANTALLAS.SINCRONIZAR_ACCESOS, PANTALLAS.SINCRONIZAR_PERMISOS]);

  useEffect(() => {
    const fetchData = async () => {
      const roles = await AccessService.getRolesSistema();
      const accesses = await AccessService.getAllMenuItems();
      const permisos = await PermisosServices.getAllPermisos();
      const permisosAgrupados = agruparPorPantallas(permisos);
      setRoles(roles);
      setAccesses(accesses);
      setPermisos(permisosAgrupados);
    };

    fetchData();
  }, []);

  useEffect(() => {
    const fetchAccessesId = async () => {
      const accessesId = await AccessService.getAccessesIdFromRol(selectedRol);
      setSelectedAccesses(accessesId);
      const permisosId = await PermisosServices.getPermisosIdByRolId(
        selectedRol
      );
      setSelectedPermisos(permisosId);
    };
    if (selectedRol) {
      fetchAccessesId();
    }
  }, [selectedRol]);

  const agruparPorPantallas = (permisos) => {
    const agrupados = {};

    permisos.forEach((permiso) => {
      const itemId = permiso.pantalla.itemId;

      if (!agrupados[itemId]) {
        agrupados[itemId] = {
          itemId,
          permisos: [],
        };
      }

      agrupados[itemId].permisos.push(permiso);
    });

    return Object.values(agrupados);
  };

  const handleCheckboxChange = (id) => {
    setSelectedAccesses((prevSelected) =>
      prevSelected.includes(id)
        ? prevSelected.filter((itemId) => itemId !== id)
        : [...prevSelected, id]
    );
  };

  const handleSubmit = async () => {
    try {
      setIsLoading(true);
      console.log(selectedPermisos);
      const permisosResponse = await PermisosServices.postPermisosToRol(
        selectedRol,
        { permisosIds: selectedPermisos }
      );

      if (permisosResponse.status !== 200) {
        throw new Error("No fue posible asignar los permisos.");
      }

      const accesosResponse = await AccessService.postAccessToRol(selectedRol, {
        rolSistemaId: selectedRol,
        lstMenus: selectedAccesses,
      });

      if (accesosResponse.status !== 200) {
        throw new Error("Los accesos no se pudieron asignar correctamente.");
      }

      Swal.fire({
        position: "center",
        icon: "success",
        title: "Accesos y Permisos asignados correctamente",
        showConfirmButton: false,
        timer: 1500,
      });
    } catch (error) {
      Swal.fire({
        icon: "error",
        title: "Error",
        text: error.message || "Ocurrió un error inesperado",
      });
    } finally {
      setIsLoading(false);
    }
  };

  const handlePermisos = async (permisos) => {
    setViewPermisos(permisos);
    setShowModalPermisos(true);
  };

  const handleCloseModalPermisos = async () => {
    setViewPermisos([]);
    setShowModalPermisos(false);
  };

  const CheckboxItems = ({ items, selectedAccesses, onToggle, indent = 2 }) => {
    return items.map((item) => {
      // console.log(item);
      return item.habilitado == true ? (
        <div key={item.id} className={`ps-${indent}`}>
          <div className="d-flex align-items-center">
            <Form.Check
              inline
              label={item.title}
              type="checkbox"
              id={`menuItem${item.id}`}
              checked={selectedAccesses.includes(item.id)}
              onChange={() => onToggle(item.id)}
            />

            {/* Ícono con acción */}

            {permisos?.some((p) => p.itemId == item.id) && (
              <BsFillShieldLockFill
                size={16}
                style={{ cursor: "pointer" }}
                onClick={() => {
                  const permisosRelacionados =
                    permisos.find((p) => p.itemId == item.id)?.permisos || [];
                  handlePermisos(permisosRelacionados);
                }}
              />
            )}
          </div>

          {/* Subitems */}
          {item.subItems && item.subItems.length > 0 && (
            <CheckboxItems
              items={item.subItems}
              selectedAccesses={selectedAccesses}
              onToggle={onToggle}
              indent={Math.min(indent + 2, 5)}
            />
          )}
        </div>
      ) : null;
    });
  };

  return (
    <>
      <FormField
        label="Rol"
        name="rolName"
        type="select"
        options={selectFormatter(roles, "id", "nombre")}
        value={selectedRol}
        onChange={(e) => setSelectedRol(e.target.value)}
        placeholder="Seleciona un rol"
      />
      <br />
      <h6>Accesos:</h6>
      {accesses?.map((item, index) => (
        <div key={item.id}>
          {index > 0 && <hr />}
          <CheckboxItems
            items={[item]}
            selectedAccesses={selectedAccesses}
            onToggle={handleCheckboxChange}
          />
        </div>
      ))}

      <div className="w-100 d-flex justify-content-end mt-3">
        <button onClick={handleSubmit}>Guardar</button>
      </div>
      <ModalPermisos
        show={showModalPermisos}
        handleClose={handleCloseModalPermisos}
        permisos={viewPermisos}
        selectedPermisos={selectedPermisos}
        setSelectedPermisos={setSelectedPermisos}
      />
    </>
  );
}
