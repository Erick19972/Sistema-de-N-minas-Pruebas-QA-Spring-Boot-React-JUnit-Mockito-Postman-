import { Link, useLocation } from "react-router-dom";
import MenuItems from "../../../../common/MenuItems";
export default function CapitalHumano() {
  const { pathname } = useLocation();
  return <MenuItems path={pathname} />;
}