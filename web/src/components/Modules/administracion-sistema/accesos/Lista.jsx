import { Table } from "react-bootstrap";
import AccessService from "../../../../services/access.service";
import { useEffect, useState } from "react";
import { FaEdit } from "react-icons/fa";
import { useNavigate } from "react-router-dom";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";

const generatePaths = (items, parentPath = []) => {
  let paths = [];
  for (const item of items) {
    const currentPath = [...parentPath, item];
    paths.push(currentPath);

    if (item.subItems && item.subItems.length > 0) {
      paths = paths.concat(generatePaths(item.subItems, currentPath));
    }
  }

  return paths;
};

export default function ListaAccesos() {
  const [allPaths, setAllPaths] = useState([]);
  const baseUrl = import.meta.env.VITE_AUTH_SIGN_OUT_REDIRECT_URL || "";
  const navigate = useNavigate();
  usePermissionScreens(PANTALLAS.LISTA_ACCESOS);

  const handleEdit = (menuitemId) => {
    navigate(
      `/administracion-de-sistema/accesos/editar-menuitem/${menuitemId}`
    );
  };

  useEffect(() => {
    const fetchData = async () => {
      const accesses = await AccessService.getAllMenuItems();
      setAllPaths(generatePaths(accesses));
    };

    fetchData();
  }, []);

  return (
    <Table striped bordered hover>
      <thead>
        <tr>
          <th>Secuencia</th>
          <th>Ruta Jerárquica</th>
          <th>Acciones</th>
        </tr>
      </thead>
      <tbody>
        {allPaths.map((path, index) => {
          let accumulatedLink = "";

          return (
            <tr key={index}>
              <td>{path[path.length - 1].secuencia}</td>
              <td>
                {path.map((item, i) => {
                  if (item.link) {
                    accumulatedLink += `/${item.link}`;
                  }

                  const fullUrl = `${baseUrl}${accumulatedLink}`;

                  return (
                    <span key={i}>
                      {i > 0 && " > "}
                      {item.link ? (
                        <a
                          href={fullUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                        >
                          {item.title}
                        </a>
                      ) : (
                        item.title
                      )}
                    </span>
                  );
                })}
              </td>
              <td className="d-flex justify-content-center">
                {/* {path[path.length - 1].id} */}
                <button onClick={() => handleEdit(path[path.length - 1].id)}>
                  <FaEdit />
                </button>
              </td>
            </tr>
          );
        })}
      </tbody>
    </Table>
  );
}
