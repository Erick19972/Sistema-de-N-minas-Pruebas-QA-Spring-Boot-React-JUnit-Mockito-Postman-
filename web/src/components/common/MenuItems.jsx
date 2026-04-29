import * as FaIcons from "react-icons/fa";
import * as Fa6Icons from "react-icons/fa6";
import * as MdIcons from "react-icons/md";
import * as BiIcons from "react-icons/bi";
import * as BsIcons from "react-icons/bs";
import * as LuIcons from "react-icons/lu";
import * as LiaIcons from "react-icons/lia";
import * as RiIcons from "react-icons/ri";
import * as Io5Icons from "react-icons/io5";

import React, { useEffect, useState } from "react";
import AccessService from "../../services/access.service";
import MenuItem from "../common/MenuItem";
import { loadHook as loadState } from "@utils/lattice-design";
import { useLocation } from "react-router-dom";
import { useAuthContext } from "@asgardeo/auth-react";
import LoaderFullWidth from "./LoaderFullWidth";

const MenuItems = ({
    className,
    id = "GridMenuContainer",
}) => {
    const [loading, setLoading] = useState(true);
    const { pathname } = useLocation();
    const [menuItems, setMenuItems] = useState([]);
    const [usuarioSIAPSEZ, setUsuarioSIAPSEZ] =
        loadState("useUsuario");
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

    const { getAccessToken } = useAuthContext();

    const getIconComponent = (iconName) => {
        if (!iconName || typeof iconName !== "string") {
            // console.warn("Icono no definido o no es una cadena:", iconName);
            return "";
        }

        const prefixMatch = iconName.match(
            /^([A-Z][a-z]{1,2})/
        );
        const prefix = prefixMatch ? prefixMatch[0] : null;

        const libraries = iconLibraries[prefix];

        if (libraries) {
            for (const lib of libraries) {
                if (lib[iconName]) {
                    return lib[iconName];
                }
            }
        }

        // console.warn(
        //   `Icono "${iconName}" no encontrado en las librerías cargadas.`
        // );
        return null;
    };

    useEffect(() => {
        const fetchMenuItems = async () => {
            if (usuarioSIAPSEZ.rolSistema.id) {
                let menuItemsFromRol =
                    await AccessService.getAccessesFromRol(
                        usuarioSIAPSEZ.rolSistema.id
                    );
                let menuItems =
                    await AccessService.getMenuItemsFromPath(
                        pathname,
                        menuItemsFromRol
                    );
                setMenuItems(menuItems);
            } else {
                let menuItemsDefault =
                    await AccessService.getMenuItems();
                let menuItems =
                    await AccessService.getMenuItemsFromPath(
                        pathname,
                        menuItemsDefault
                    );
                setMenuItems(menuItems);
            }
        };

        fetchMenuItems().then(() => {
            setLoading(false);
        });
    }, [pathname, usuarioSIAPSEZ]);

    return (
        <>
            {loading && (
                <div className="h-100 w-100 d-flex justify-content-center align-items-center">
                    <LoaderFullWidth msg="Cargando..." />
                </div>
            )}
            {!loading && (
                <div
                    id={id}
                    className={className}
                >
                    {menuItems &&
                        menuItems.length > 0 &&
                        menuItems
                            .filter(
                                (item) =>
                                    item.tipoItem !==
                                        "link-page" &&
                                    item.habilitado == true
                            )
                            .map((item) => {
                                const IconComponent =
                                    getIconComponent(
                                        item.icono
                                    );

                                return (
                                    <React.Fragment
                                        key={item.id}
                                    >
                                        <MenuItem
                                            linkTo={
                                                item.link
                                            }
                                            title={
                                                item.title
                                            }
                                            icon={
                                                IconComponent ? (
                                                    <IconComponent
                                                        style={{
                                                            transform:
                                                                "scale(1.3)",
                                                        }}
                                                    />
                                                ) : (
                                                    ""
                                                )
                                            }
                                            bgImage={
                                                item.bgImagen
                                            }
                                        />
                                    </React.Fragment>
                                );
                            })}

                    {/* <MenuItem
    title={"ADMINISTRACIÓN DE PERSONAL"}
    icon={<BsPeopleFill />}
    linkTo={"/administracion-de-personal"}
  /> */}
                </div>
            )}
        </>
    );
};

export default MenuItems;
