import * as FaIcons from "react-icons/fa";
import * as Fa6Icons from "react-icons/fa6";
import * as MdIcons from "react-icons/md";
import * as BiIcons from "react-icons/bi";
import * as BsIcons from "react-icons/bs";
import * as LuIcons from "react-icons/lu";
import * as LiaIcons from "react-icons/lia";
import * as RiIcons from "react-icons/ri";
import * as Io5Icons from "react-icons/io5";
import { useEffect, useState } from "react";
import FormField from "../../../common/FormField";
import AccessService from "../../../../services/access.service";
import { Card } from "react-bootstrap";
import MenuItem from "../../../common/MenuItem";
import MenuItemsService from "../../../../services/menuitems.service";
import { useNavigate, useParams } from "react-router-dom";
import Swal from "sweetalert2";
import { loadHook as loadState } from "@utils/lattice-design";

export default function FormularioMenuItems() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [menuItems, setMenuItems] = useState([]);
  const [url, setUrl] = useState();
  const [menuItemsFormatted, setMenuItemsFormatted] = useState([]);
  const [isLoading, setIsLoading] = loadState("useLoader");
  const iconLibraries = {
    Fa: [FaIcons, Fa6Icons],
    Md: [MdIcons],
    Bi: [BiIcons],
    Bs: [BsIcons],
    Lu: [LuIcons],
    Lia: [LiaIcons],
    Ri: [RiIcons],
    Io: [Io5Icons],
  };
  const [formData, setFormData] = useState({
    title: "",
    icono: "",
    link: "",
    bgImagen: "",
    secuencia: "",
    parentId: "",
    habilitado: true,
    tipoItem: "",
  });
  const buildFullUrl = (menuItems, currentItem) => {
    const pathSegments = [];

    const findPath = (items, targetId) => {
      for (const item of items) {
        if (item.id == targetId) {
          if (item.link) pathSegments.unshift(item.link);
          if (item.parentId) {
            findPath(menuItems, item.parentId);
          }
          return true;
        }

        if (item.subItems && item.subItems.length > 0) {
          const found = findPath(item.subItems, targetId);
          if (found) {
            if (item.link) pathSegments.unshift(item.link);
            return true;
          }
        }
      }

      return false;
    };

    findPath(menuItems, currentItem.parentId);
    return (
      "/" +
      (pathSegments.join("/")
        ? pathSegments.join("/") + "/"
        : pathSegments.join("/")) +
      currentItem.link
    );
  };

  const extractEnabledItems = (data) => {
    const result = [];

    const traverse = (nodes) => {
      nodes.forEach((node) => {
        if (node.tipoItem === "item" && node.habilitado === true) {
          result.push({
            value: node.id,
            label: node.title,
          });
        }

        if (Array.isArray(node.subItems) && node.subItems.length > 0) {
          traverse(node.subItems);
        }
      });
    };

    traverse(data);
    return result;
  };
  const getIconComponent = (iconName) => {
    if (!iconName || typeof iconName !== "string") {
      console.warn("Icono no definido o no es una cadena:", iconName);
      return "";
    }

    const prefixMatch = iconName.match(/^([A-Z][a-z]{1,2})/);
    const prefix = prefixMatch ? prefixMatch[0] : null;

    const libraries = iconLibraries[prefix];

    if (libraries) {
      for (const lib of libraries) {
        if (lib[iconName]) {
          return lib[iconName];
        }
      }
    }

    console.warn(
      `Icono "${iconName}" no encontrado en las librerías cargadas.`
    );
    return null;
  };

  const handleChange = (e) => {
    let name = e.target.name;
    let value = e.target.value;
    setFormData((prevData) => ({
      ...prevData,
      [name]: value,
    }));
  };

  const handleSubmit = () => {
    setIsLoading(true);
    if (id) {
      MenuItemsService.editMenuItem(id, formData).then((response) => {
        if (response.status === 200) {
          setIsLoading(false);
          Swal.fire({
            position: "center",
            icon: "success",
            title: "Menu Items actualizado correctamente",
            showConfirmButton: false,
            timer: 1500,
          }).then(() => {
            navigate("/administracion-de-sistema/accesos/lista");
          });
        }
      });
    } else {
      MenuItemsService.createMenuItem(formData).then((response) => {
        if (response.status === 200) {
          setIsLoading(false);
          Swal.fire({
            position: "center",
            icon: "success",
            title: "Menu Items creado correctamente",
            showConfirmButton: false,
            timer: 1500,
          }).then(() => {
            navigate("/administracion-de-sistema/accesos/lista");
          });
        }
      });
    }
  };

  useEffect(() => {
    const findItemById = (data, id) => {
      for (const item of data) {
        if (item.id == id) {
          return item;
        }
        if (item.subItems && item.subItems.length > 0) {
          const found = findItemById(item.subItems, id);
          if (found) return found;
        }
      }
      return null;
    };

    const fetchData = async () => {
      const items = await AccessService.getAllMenuItems();
      setMenuItems(items);
      setMenuItemsFormatted(extractEnabledItems(items));

      if (id) {
        const item = findItemById(items, id);
        if (item) {
          setFormData({
            id: item.id || "",
            title: item.title || "",
            icono: item.icono || "",
            link: item.link || "",
            bgImagen: item.bgImagen || "",
            secuencia: item.secuencia || "",
            parentId: item.parentId || "",
            habilitado: item.habilitado ?? true,
            tipoItem: item.tipoItem || "",
          });
        }
      }
    };

    fetchData();
  }, []);

  useEffect(() => {
    if (id) return;

    const findByParentId = (data) => {
      for (const d of data) {
        if (d.id == formData.parentId) {
          return d;
        }
        if (d.subItems && d.subItems.length > 0) {
          const found = findByParentId(d.subItems);
          if (found) return found;
        }
      }
    };

    const nextNumberAvailable = (data) => {
      const ordered = [...data].sort((a, b) => a.secuencia - b.secuencia);
      const lastSecuencia = ordered[ordered.length - 1]?.secuencia ?? 0;
      return lastSecuencia + 1;
    };

    if (
      formData.parentId != "" &&
      formData.parentId != null &&
      menuItems.length > 0
    ) {
      const parent = findByParentId(menuItems);
      console.log(parent);
      if (parent && parent.subItems) {
        setFormData((prevData) => ({
          ...prevData,
          secuencia: nextNumberAvailable(parent.subItems),
        }));
      }
    } else if (menuItems.length > 0) {
      setFormData((prevData) => ({
        ...prevData,
        secuencia: nextNumberAvailable(menuItems),
      }));
    }
  }, [formData.parentId, menuItems]);

  useEffect(() => {
    if (formData.link) {
      const url = buildFullUrl(menuItems, {
        parentId: formData.parentId,
        link: formData.link,
      });
      setUrl(url);
    }
  }, [formData.link, formData.parentId]);

  const IconComponent = getIconComponent(formData.icono);
  return (
    <>
      <FormField
        className="mt-2"
        label="Tipo de Item"
        placeholder="* Selecciona tipo de Item"
        name="tipoItem"
        type="select"
        value={formData.tipoItem}
        options={[
          {
            value: "item",
            label: "MenuItem (boton en menu que contiene otro menu)",
          },
          {
            value: "page",
            label: "Página/Vista (boton en menu que contiene vista)",
          },
          {
            value: "link-page",
            label: "Link (vista que no contiene boton en menu)",
          },
        ]}
        onChange={(e) => handleChange(e)}
      />
      {/* <span>
        Selecciona "Item" si deseas que se vea en los menus
      </span> */}
      <FormField
        className="mt-2"
        label="Titulo"
        placeholder="* Selecciona un título (preferentemente en mayúsculas)"
        name="title"
        value={formData.title}
        onChange={(e) => handleChange(e)}
      />

      <FormField
        className="mt-2"
        label="Item Padre"
        placeholder="/"
        name="parentId"
        type="select"
        value={formData.parentId}
        options={menuItemsFormatted}
        onChange={(e) => handleChange(e)}
      />
      {formData.tipoItem === "item" && (
        <FormField
          className="mt-2"
          label="Ícono"
          placeholder="* Selecciona un Icono de las librerias de abajo"
          name="icono"
          value={formData.icono}
          onChange={(e) => handleChange(e)}
        />
      )}
      <FormField
        className="mt-2"
        label="Link"
        placeholder="* Terminación del link (sin /)"
        name="link"
        value={formData.link}
        onChange={(e) => handleChange(e)}
      />
      <span>
        Si deseas agregar con parametros en la URL, agregalo con la estructura
        :param. Ejemplo: usuarios/:id
      </span>
      {formData.parentId == "" && formData.tipoItem === "item" ? (
        <FormField
          className="mt-2"
          label="Imagen de fondo"
          placeholder="* img/nombre-de-la-imagen.jpg"
          name="bgImagen"
          value={formData.bgImagen}
          onChange={(e) => handleChange(e)}
        />
      ) : (
        ""
      )}
      <FormField
        className="mt-2"
        label="Número de Secuencia"
        placeholder="* Número de Secuencia"
        name="secuencia"
        disabled={true}
        value={formData.secuencia}
      />
      {/* <FormField label="Habilitado" name="habilitado" type="check" /> */}

      {formData.title ? (
        <Card className="my-4 p-3 d-flex align-items-center">
          {formData.tipoItem === "item" && (
            <div className="w-25">
              <h6 className="text-center">Menu Item:</h6>
              <MenuItem
                title={formData.title}
                bgImage={formData.bgImagen}
                icon={
                  IconComponent ? (
                    <IconComponent style={{ transform: "scale(1.3)" }} />
                  ) : (
                    ""
                  )
                }
              />
            </div>
          )}
          {url && (
            <div className="w-50 mt-3">
              <h6 className="text-center">Url:</h6>
              <span>{url}</span>
            </div>
          )}
        </Card>
      ) : (
        ""
      )}
      <div className="w-100 d-flex justify-content-end mt-3">
        <button onClick={handleSubmit}>{id ? "Actualizar" : "Guardar"}</button>
      </div>
    </>
  );
}
