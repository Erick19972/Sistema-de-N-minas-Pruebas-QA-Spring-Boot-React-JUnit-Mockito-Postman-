import { useLocation } from "react-router-dom";
import MenuItems from "../../../common/MenuItems";
export default function CentrosTrabajo() {
  const { pathname } = useLocation();
  return <MenuItems path={pathname} />;
}
