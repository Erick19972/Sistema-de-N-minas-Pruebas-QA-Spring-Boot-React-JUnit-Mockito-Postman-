import { useState, useEffect } from "react";

let lattice_grid = {};
const allowedEntryFiles = [
    "_app.jsx", // Next.js custom App (already in your list)
    "main.jsx", // Vite/React entry (already in your list)
    "index.jsx", // Common Vite/React/Next.js entry
    "app.jsx", // Alternative for custom App in Next.js or Vite
    "_app.tsx", // Next.js with TypeScript
    "main.tsx", // Vite/React with TypeScript
    "index.tsx", // Common Vite/React/Next.js with TypeScript
    "app.tsx", // Alternative for custom App with TypeScript
    "index.js", // Default entry for many setups (Webpack, Vite, Next.js)
    "main.js", // Alternative Vite/React entry
    "app.js", // Common Webpack or custom entry
    "index.ts", // TypeScript entry
    "main.ts", // TypeScript entry
    "app.ts", // TypeScript entry
    "loader.js", // Possible Babel/Webpack loader entry (as you mentioned)
];

// SharedState: Creates a mini context for shared state
export function SharedState(initialState) {
    let sharedState = initialState;
    let listeners = [];

    // Detect caller function
    // const callerFunction = detectCallerFunction();
    // console.log(`SharedState called by: ${callerFunction || "unknown"}`);

    const setSharedState = (newState) => {
        sharedState =
            typeof newState === "function" ? newState(sharedState) : newState;
        // console.log("SharedState: State updated", sharedState);
        listeners.forEach((listener) => listener(sharedState));
    };

    function useSharedContext() {
        const [state, setState] = useState(sharedState);

        useEffect(() => {
            listeners.push(setState);
            setState(sharedState);
            return () => {
                listeners = listeners.filter(
                    (listener) => listener !== setState
                );
            };
        }, []);

        return [state, setSharedState];
    }

    useSharedContext.reset = () => {
        sharedState = initialState;
        listeners.forEach((listener) => listener(sharedState));
        // listeners = [];
        // Keep Listeners active because we are only resetting values
    };

    useSharedContext.initialState = initialState;
    return useSharedContext;
}

// AppContext: Initializes app-wide Context
export function AppContext(config) {
    // -- Verify if lattice_grid has been initialized. Can only be initialized once.
    if (lattice_grid.initialized) {
        throw new Error(
            "AppContext can only be called once. It should be called in an entry-level file like _app.jsx or main.jsx."
        );
    }

    // -- Veryify that the Caller File is an entry-level File. Can only be called at entry-level
    // const callerFile = detectCallerFile();
    // if (!callerFile || !allowedEntryFiles.includes(callerFile)) {
    //     throw new Error(
    //         `AppContext can only be called in entry-level files: ${allowedEntryFiles.join(
    //             ", "
    //         )}. It was called from ${callerFile || "an unknown file"}.`
    //     );
    // }

    // - Load Config into the Lattice Grid
    Object.entries(config).forEach(([key, singleton]) => {
        lattice_grid[key] = {
            hook: singleton,
            initialState: singleton.initialState,
        };
    });

    // return lattice_grid;
    lattice_grid.initialized = true;
}

// loadHook: Dynamically access App-Wide hooks by name
export function loadHook(hookName) {
    const hookEntry = lattice_grid[hookName];
    if (hookEntry) {
        return hookEntry.hook();
    }

    const initialState = hookEntry?.initialState;
    if (initialState === undefined) {
        return [undefined, () => {}];
    }
    return [initialState, () => {}];
}

// Helper: Detect caller file from stack trace
function detectCallerFile() {
    const stack = new Error().stack || "";
    const stackLines = stack.split("\n");
    let callerFile = null;

    for (const line of stackLines) {
        const match = line.match(
            /at .+?\(?(.+?\.(?:jsx|js|ts|tsx))(?:\?.*)?(?:\:\d+\:\d+)?\)?$/
        );
        if (match) {
            callerFile = match[1].split("?")[0].split("/").pop();
        }
    }

    return callerFile;
}
