import React from "react";
import "./loader.css";
import { loadHook as loadState } from "@utils/lattice-design";

const Loader = () => {
  const [isLoading] = loadState("useLoader");
  const [theme] = loadState("useTheme")

  if (!isLoading) {
    return null;
  } else {
    return (
      <div className={`loading-container bg-${theme}`}>
        <div className="wave"></div>
      </div>
    );
  }
};

export default Loader;
