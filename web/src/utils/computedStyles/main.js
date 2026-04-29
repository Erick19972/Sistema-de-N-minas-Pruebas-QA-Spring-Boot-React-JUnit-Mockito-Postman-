const mainStyles = (theme) => `
    /* Main styles */
    button {
        background-color: var(--${theme}) !important;
    }

    input,
    select,
    textarea {
        border: 2px solid var(--${theme}) !important;
    }

    a {
        color: var(--${theme});
    }

    .wizard-icon-container {
        background-color: var(--${theme}) !important;
    }

    .wizard-icon-container span {
        color: white;
    }

    .form-wizard-steps .stepTitle {
        color: var(--${theme}) !important;
    }

    .smooth-border-left-to-right {
        border: 2px solid var(--${theme}) !important;
    }

    .TabButton {
        background-color: var(--${theme}) !important;
    }

    :root {
        --main-color: var(--${theme});
    }

    .MuiLinearProgress-root {
        background-color: transparent !important;
    }
    
    .MuiLinearProgress-root .MuiLinearProgress-bar {
        background-color: var(--${theme}) !important;
    }
    
    .MuiLinearProgress-root::after {
        content: "custom-loader";
        display: block;
        width: 100%;
        opacity: 0.3;
        color: transparent;
        background-color: var(--${theme}) !important;
    }
    .btn-selector-outline{
        border: 2px solid var(--${theme}) !important;
        background-color: transparent !important;
        color: var(--${theme}) !important;
        min-width: 120px !important;
    }   
    .btn-selector{
        background-color: var(--${theme}) !important;
        color: white !important;
        min-width: 120px !important;
    }
    .calculadora-siapsez:hover {
        color: var(--${theme}) !important;
    }
    .calculadora-siapsez:hover > h1 {
        color: var(--${theme}) !important;
    }
`;

export default mainStyles;