import TableContainer from "@common/TableContainer";
import UserService from "@services/user.service";
import { useEffect, useState } from "react";

const ListaUsuarios = () => {
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [users, setUsers] = useState();

  const handleChangePage = (_, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };
  useEffect(() => {
    const fetchUsers = async () => {
      let users = await UserService.getUsers();
    //   console.log(users);
      setUsers(users);
    };
    fetchUsers();
  }, []);

  return (
    <>
      {users && (
        <TableContainer
          id="usuarios"
          title="Usuarios"
          tableHeads={["ID", "Nombre", "RFC", "Rol"]}
          //   opcionesFiltro={opcionesFiltro}
          actionsTh={false}
          paginationConfig={{
            type: "lg",
            total: users.length,
            page: page,
            rowsPerPage: rowsPerPage,
            handleChangePage: handleChangePage,
            handleChangeRowsPerPage: handleChangeRowsPerPage,
          }}
        >
          {users.map((user) => (
            <tr>
              <td>{user.id}</td>
              <td>{user.nombre}</td>
              <td>{user.rfc}</td>
              <td>{user.rolSistema.nombre}</td>
            </tr>
          ))}
        </TableContainer>
      )}
    </>
  );
};

export default ListaUsuarios;
