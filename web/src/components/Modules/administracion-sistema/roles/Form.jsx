import { useEffect, useState } from "react";
import FormField from "../../../common/FormField";
import AccessService from "../../../../services/access.service";
import UserService from "../../../../services/user.service";
import { loadHook as loadState } from "@utils/lattice-design";
import Swal from "sweetalert2";
import selectFormatter from "../../../../functions/selectFormatter";
export default function FormularioAsignarRoles() {
  const [roles, setRoles] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [selectedRol, setSelectedRol] = useState();
  const [selectedUsuario, setSelectedUsuario] = useState();
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [usuarioSIAPSEZ, setUsuarioSIAPSEZ] = loadState("useUsuario");

  const handleSubmit = () => {
    setIsLoading(true);
    let usuarioData = usuarios.find((u) => u.id == selectedUsuario);

    UserService.editUser(selectedUsuario, {
      ...usuarioData,
      rolSistemaId: selectedRol,
    })
      .then((response) => {
        if (response.status === 200) {
          setUsuarioSIAPSEZ(response.data);
          setIsLoading(false);
          Swal.fire({
            position: "center",
            icon: "success",
            title: "Usuario actualizado correctamente",
            showConfirmButton: false,
            timer: 1500,
          });
        }
      })
      .catch((err) => console.error("Error: ", err));
  };

  useEffect(() => {
    const fetchData = async () => {
      const roles = await AccessService.getRolesSistema();
      const users = await UserService.getUsers();
      setRoles(roles);
      setUsuarios(users);
    };

    fetchData();
  }, []);

  useEffect(() => {
    if (selectedUsuario) {
      console.log(selectedUsuario);
      const usuario = usuarios.find((u) => u.id == selectedUsuario);
      console.log(usuario);
      if (usuario?.rolSistema?.id) {
        setSelectedRol(usuario.rolSistema.id);
      } else {
        setSelectedRol("");
      }
    } else {
      setSelectedRol("");
    }
  }, [selectedUsuario, usuarios]);

  return (
    <>
      <FormField
        label="Usuario"
        type="select"
        placeholder="Selecciona un usuario"
        value={selectedUsuario}
        onChange={(e) => setSelectedUsuario(e.target.value)}
        options={selectFormatter(usuarios, "id", "nombre")}
      />
      <FormField
        className="mt-3"
        label="Roles"
        type="select"
        placeholder="Selecciona un rol"
        value={selectedRol}
        onChange={(e) => setSelectedRol(e.target.value)}
        options={selectFormatter(roles, "id", "nombre")}
      />
      <div className="w-100 d-flex justify-content-end mt-3">
        <button onClick={handleSubmit}>Guardar</button>
      </div>
    </>
  );
}
