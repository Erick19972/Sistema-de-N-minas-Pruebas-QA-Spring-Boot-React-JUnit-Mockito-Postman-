import React, { useEffect, useState } from "react";
import { Form } from "react-bootstrap";
import Swal from "sweetalert2";
import FormField from "../../../common/FormField";
import AccessService from "../../../../services/access.service";
import { loadHook as loadState } from "@utils/lattice-design";
import selectFormatter from "../../../../functions/selectFormatter";

export default function FormularioAsignarPermisos() {
  const [roles, setRoles] = useState([]);
  const [selectedRol, setSelectedRol] = useState();
  const [permissionsGrouped, setPermissionsGrouped] = useState({});
  const [selectedPermissions, setSelectedPermissions] = useState([]);
  const [isLoading, setIsLoading] = loadState("useLoader");

  useEffect(() => {
    const fetchData = async () => {
      const roles = await AccessService.getRolesSistema();
      //   const permissions = await AccessService.getAllPermissionsGrouped(); // nuevo servicio
      const permissions = {
        Usuarios: [
          { id: 1, name: "Ver usuarios" },
          { id: 2, name: "Crear usuarios" },
        ],
        Documentos: [
          { id: 3, name: "Ver documentos" },
          { id: 4, name: "Eliminar documentos" },
        ],
        Trámites: [
          { id: 5, name: "Crear trámite" },
          { id: 6, name: "Aprobar trámite" },
        ],
      };

      setRoles(roles);
      setPermissionsGrouped(permissions);
    };

    fetchData();
  }, []);

  useEffect(() => {
    const fetchPermissions = async () => {
    //   const permissionsId = await AccessService.getPermissionsFromRol(
    //     selectedRol
    //   );
    //   setSelectedPermissions(permissionsId);
    };
    // if (selectedRol) fetchPermissions();
  }, [selectedRol]);

  const handleCheckboxChange = (id) => {
    setSelectedPermissions((prev) =>
      prev.includes(id) ? prev.filter((permId) => permId !== id) : [...prev, id]
    );
  };

  const handleSubmit = async () => {
    setIsLoading(true);
    const response = await AccessService.assignPermissionsToRol(selectedRol, {
      rolSistemaId: selectedRol,
      permissions: selectedPermissions,
    });
    if (response.status === 200) {
      setIsLoading(false);
      Swal.fire({
        position: "center",
        icon: "success",
        title: "Permisos asignados correctamente",
        showConfirmButton: false,
        timer: 1500,
      });
    }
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
        placeholder="Selecciona un rol"
      />

      <br />
      <h6>Permisos por categoría:</h6>
      {Object.entries(permissionsGrouped).map(([group, perms], index) => (
        <div key={group}>
          {index > 0 && <hr />}
          <h6 className="text-primary">{group}</h6>
          {perms.map((perm) => (
            <Form.Check
              key={perm.id}
              label={perm.name}
              type="checkbox"
              checked={selectedPermissions.includes(perm.id)}
              onChange={() => handleCheckboxChange(perm.id)}
            />
          ))}
        </div>
      ))}

      <div className="w-100 d-flex justify-content-end mt-3">
        <button onClick={handleSubmit}>Guardar</button>
      </div>
    </>
  );
}
