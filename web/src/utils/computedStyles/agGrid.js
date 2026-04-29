const agGridStyles = (theme) => `
    /* AgGrid styles */
    /* Header background */
    .ag-header {
        background-color: var(--${theme}); /* Replace with your desired bg color */
    }

    /* Header text color */
    .ag-header-cell-label {
        color: white;
    }

    .ag-header-cell-resize {
    &:after {
        background-color: white;
        opacity: 0.3;
    }

    .ag-icon-filter {
        color: white !important;
    }

    .ag-icon-menu-alt {
        color: white !important;
    }
`;

export default agGridStyles;
