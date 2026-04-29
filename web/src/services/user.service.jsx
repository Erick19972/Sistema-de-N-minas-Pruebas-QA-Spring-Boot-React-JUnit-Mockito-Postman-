import { axiosInstance, createAxiosWithToken } from "@utils/axios.config";

const getUserById = async (userId) => {
    return axiosInstance
        .get(`recursos_humanos/api/usuarios/${userId}`)
        .then((response) => {
            return response.data;
        })
        .catch((err) => {
            console.error(err);
            return null;
        });
};
const getUsers = async () => {
    return axiosInstance
        .get("recursos_humanos/api/usuarios")
        .then((response) => {
            return response.data;
        })
        .catch((err) => {
            console.error(err);
            return [];
        });
};
const editUser = (userId, data) => {
    return axiosInstance.put(
        `recursos_humanos/api/usuarios/${userId}`,
        data
    );
};
const createUser = (data) => {
    return axiosInstance.post(
        "recursos_humanos/api/usuarios",
        data
    );
};
const authLogin = () => async (data) => {
//   const axiosWithToken = await createAxiosWithToken(accessTocken);
  return axiosInstance.post("recursos_humanos/api/usuarios/auth/login", data);
};

const UserService = {
    getUserById,
    getUsers,
    editUser,
    createUser,
    authLogin,
};

export default UserService;
