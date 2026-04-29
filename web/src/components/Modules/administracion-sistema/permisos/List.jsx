import { useEffect, useState } from 'react';
import { axiosInstance } from '@utils/axios.config';
import { FaKey } from 'react-icons/fa'
import { loadHook as loadState } from '@utils/lattice-design'; 

const groupLabels = {
  users: 'Permisos de Usuarios',
  documents: 'Permisos de Documentos',
  procedures: 'Permisos de Trámites',
};

const jsonData = [
  {
    "id": 1,
    "name": "view-users",
    "description": "Ver usuarios",
    "group": "users"
  },
  {
    "id": 2,
    "name": "edit-users",
    "description": "Editar usuarios",
    "group": "users"
  },
  {
    "id": 3,
    "name": "view-documents",
    "description": "Ver documentos",
    "group": "documents"
  },
  {
    "id": 4,
    "name": "edit-documents",
    "description": "Editar documentos",
    "group": "documents"
  },
  {
    "id": 5,
    "name": "submit-procedures",
    "description": "Enviar trámites",
    "group": "procedures"
  }
]


const PermissionsList = () => {
  const [permissions, setPermissions] = useState([]);
  const [groupedPermissions, setGroupedPermissions] = useState({});
  const [loading, setLoading] = loadState("useLoader");
  const [error, setError] = useState(null);

  const groupBy = (array, key) =>
    array.reduce((result, item) => {
      const group = item[key] || 'otros';
      if (!result[group]) result[group] = [];
      result[group].push(item);
      return result;
    }, {});

  useEffect(() => {
    const fetchPermissions = async () => {
        const grouped = groupBy(jsonData, 'group');
        setPermissions(jsonData);
        setGroupedPermissions(grouped);
    //   try {
    //     const response = await axiosInstance.get('/api/permissions');
    //   } catch (err) {
    //     setError('No se pudieron cargar los permisos');
    //   } finally {
    //     setLoading(false);
    //   }
    };

    fetchPermissions();
  }, []);

  return (
    <div>
      {Object.entries(groupedPermissions).map(([group, permissions]) => (
        <div key={group} className="mb-8">
          <h2 className="text-xl font-semibold mb-2">
            {groupLabels[group] || `Grupo: ${group}`}
          </h2>
          <table className="w-full border border-gray-300 mb-4">
            <thead className="bg-gray-100">
              <tr>
                <th className="text-left p-2 border-b">ID</th>
                <th className="text-left p-2 border-b">Nombre</th>
                <th className="text-left p-2 border-b">Descripción</th>
              </tr>
            </thead>
            <tbody>
              {permissions.map((permission) => (
                <tr key={permission.id} className="border-b">
                  <td className="p-2">{permission.id}</td>
                  <td className="p-2">{permission.name}</td>
                  <td className="p-2">{permission.description}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ))}
    </div>
  );
};

export default PermissionsList;
