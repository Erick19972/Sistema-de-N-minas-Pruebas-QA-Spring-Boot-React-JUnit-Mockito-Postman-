import { useEffect } from "react";
import { Link } from "react-router-dom";
import { loadHook as loadState } from "@utils/lattice-design";

export default function MenuItem({ title, icon, linkTo, bgImage}) {
  const [theme] = loadState("useTheme")
  return (
    <Link to={linkTo} className="menuNewItem rounded position-relative" style={{backgroundImage: `url(${bgImage})`, backgroundSize: "cover", backgroundPosition: "center", height:"6rem"}}>
      <div className={`black-curtain rounded w-100 h-100 position-absolute`} />
      <div className={`fade-bg rounded w-100 h-100 bg-${theme} position-absolute`} />
      <div className={`contenedor position-relative`} style={{
        padding: "0 0 0 2rem",
      }}>
          <p className="mb-2" style={{ fontSize: "1.7rem" }}>
            {icon}
          </p>
          <p
            style={{
              width: "70%",
              marginLeft: "0.8rem",
              marginRight: icon ? "1.3rem" : "0.8rem",
              lineHeight: "1.4rem",
              fontSize: "1rem",
              paddingLeft: "0.3rem",
            }}
          >
            {title}
          </p>
        </div>
    </Link>
  );
}
