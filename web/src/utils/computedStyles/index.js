import mainStyles from "./main";
import agGridStyles from "./agGrid";

const computedStyles = (theme) =>
    `${mainStyles(theme)}
    ${agGridStyles(theme)}`;

export default computedStyles;
