import { axiosInstance } from "@utils/axios.config";

const createMenuItem = (data) => {
  return axiosInstance.post("recursos_humanos/api/menuitems", data);
};

const editMenuItem = (menuitemId, data) => {
  return axiosInstance.post(
    `recursos_humanos/api/menuitems/${menuitemId}`,
    data
  );
};

const MenuItemsService = { createMenuItem, editMenuItem };

export default MenuItemsService;
