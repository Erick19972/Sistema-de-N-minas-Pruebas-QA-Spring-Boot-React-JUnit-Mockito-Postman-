import { parseISO, format } from "date-fns";
import { es } from "date-fns/locale";

function toMXN(amount, includeCurrency = false) {
    if (typeof amount == "undefined") {
        return "N/A";
    }
    const formatted = new Intl.NumberFormat("es-MX", {
        style: "decimal",
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    }).format(amount);

    return includeCurrency
        ? `$${formatted} MXN`
        : `$${formatted}`;
}

function nameCasing(inputString) {
    // Split the string into words
    return inputString
        .split(" ")
        .map(
            (word) =>
                word.charAt(0).toUpperCase() +
                word.slice(1).toLowerCase()
        )
        .join(" ");
}

function capFirstLetter(string) {
    return (
        string.charAt(0).toUpperCase() +
        string.slice(1).toLowerCase()
    );
}

function formatFechaHora(isoString) {
    // Parse the ISO string to a Date object
    const date = parseISO(isoString);

    // Format date part: "dd 'de' MMMM 'de' yyyy"
    const datePart = format(
        date,
        "dd 'de' MMMM 'de' yyyy",
        { locale: es }
    );

    // Format time part: "hh:mm a" (12-hour with am/pm)
    const timePart = format(date, "hh:mm a").toLowerCase();

    // Combine with a dash
    // return {fecha: datePart, hora: timePart}
    return `${datePart} - ${timePart}`;
}

function formatFecha(isoString) {
    // Parse the ISO string to a Date object
    const date = parseISO(isoString);

    // Format date part: "dd 'de' MMMM 'de' yyyy"
    return format(date, "dd 'de' MMMM 'de' yyyy", {
        locale: es,
    });
}

function twoDecimalsFloat(num) {
    return Math.round(num * 100) / 100;
}

function haystackSearch(
    searchTerm,
    keys,
    data,
    dev = false
) {
    if (searchTerm != "") {
        let haystack = "";
        keys.forEach((key) => {
            haystack += `${data[key]}`;
        });
        haystack = haystack.toLowerCase();
        searchTerm = searchTerm.toLowerCase();

        if (dev) {
            console.log(searchTerm, haystack);
        }

        if (haystack.includes(searchTerm)) {
            return true;
        } else {
            return false;
        }
    } else {
        return true;
    }
}

function formatID(id) {
    const idArr = id.split("-");
    const lastPart = idArr[idArr.length - 1];
    return lastPart;
}

// To get the current quincena (fortnight) using date-fns:
// Quincena 1: Jan 1-15, Quincena 2: Jan 16-31, ..., Quincena 24: Dec 16-31
// Returns a string like "202504" for 4th quincena of 2025
function obtenerQuincenaActual() {
    const date = new Date();
    // Get year
    const year = date.getFullYear();
    // Get month (0-based in JS)
    const month = date.getMonth(); // 0 = Jan, 11 = Dec
    // Get day of month
    const day = date.getDate();

    // Each month: 1st quincena = 1-15, 2nd = 16-end
    // Quincena number in year: (month * 2) + (day > 15 ? 2 : 1)
    const quincenaNum = month * 2 + (day > 15 ? 2 : 1);

    // Pad quincenaNum to 2 digits
    const quincenaStr =
        quincenaNum < 10
            ? `0${quincenaNum}`
            : `${quincenaNum}`;

    // Return as string: e.g. "202504"
    return {
        anno: year,
        quincena: quincenaNum,
        str: `${year}${quincenaStr}`
    };
}

export {
    toMXN,
    nameCasing,
    capFirstLetter,
    formatFechaHora,
    formatFecha,
    twoDecimalsFloat,
    haystackSearch,
    formatID,
    obtenerQuincenaActual,
};
