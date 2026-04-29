import { axiosInstance, createAxiosWithToken } from "@utils/axios.config";

const getRolesSistema = async () => {
  return axiosInstance
    .get("recursos_humanos/api/access/rolsistema")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getAllMenuItems = async () => {
  return axiosInstance
    .get("recursos_humanos/api/access/menuitems?getAll=true")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getMenuItems = async () => {
  return axiosInstance
    .get("recursos_humanos/api/access/menuitems")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getMenuItemsFromPath = async (path, menuItems) => {
  const getLastSegment = (path) => {
    const cleanPath = path.startsWith("/") ? path.slice(1) : path;
    const segments = cleanPath.split("/");
    return segments[segments.length - 1];
  };
  let children = [];

  if (path === "/") {
    children = menuItems.filter((item) => item.parentId === null);
  } else {
    const lastSegment = getLastSegment(path);
    const normalizedPath = lastSegment;
    let parent = menuItems.find((item) => item.link === normalizedPath);
    if (!parent) {
      for (const item of menuItems) {
        if (item.subItems && item.subItems.length > 0) {
          const found = item.subItems.find(
            (subItem) => subItem.link === lastSegment
          );
          if (found) {
            console.log(found);
            parent = found;
            break;
          }
        }
      }
    }
    if (parent && parent.subItems) {
      children = parent.subItems;
    }
  }
  return children;
};

const getAccessesIdFromRol = async (rolId) => {
  const extractAllIds = (items) => {
    let ids = [];

    for (const item of items) {
      ids.push(item.id);
      if (item.subItems && item.subItems.length > 0) {
        ids = ids.concat(extractAllIds(item.subItems));
      }
    }

    return ids;
  };
  const accesses = await getAccessesFromRol(rolId);
  const accessesId = extractAllIds(accesses);
  return accessesId;
};

const getAccessesFromRol = async (rolId) => {
  // const axiosWithToken = await createAxiosWithToken(accessToken);
  return axiosInstance
    .get(`recursos_humanos/api/access/menuitems/${rolId}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const postAccessToRol = (rolId, data) => {
  return axiosInstance.post(
    `recursos_humanos/api/access/rolsistema/${rolId}`,
    data
  );
};

const AccessService = {
  getRolesSistema,
  getAllMenuItems,
  getMenuItems,
  getMenuItemsFromPath,
  getAccessesFromRol,
  getAccessesIdFromRol,
  postAccessToRol,
};

export default AccessService;
