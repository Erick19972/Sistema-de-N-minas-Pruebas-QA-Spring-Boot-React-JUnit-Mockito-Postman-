import {
  createTheme,
  Pagination,
  TablePagination,
  ThemeProvider,
} from "@mui/material";
import Card from "@utilitiesComponents/card/Card";
import ActionsToolbar from "./ActionsToolbar";
import { esES } from "@mui/material/locale";
import { useEffect } from "react";
import { loadHook as loadState } from "@utils/lattice-design";
import "../../assets/css/TableContainer.css";

const MUItheme = createTheme(esES);

/**
 * Contenedor para tabla con barra de herramientas, encabezados, cuerpo y paginación
 * @param {Array} tableHeads - Arreglo con encabezados de la tabla
 * @param {Array} opcionesFiltro - Arreglo para mapear opciones de filtro en la barra
 * @param {Object} paginationConfig - Configuración de paginación
 * @param {number} paginationConfig.type - Tipo de paginacion ["md", "lg"]
 * @param {number} paginationConfig.total - Total de registros
 * @param {number} paginationConfig.page - Página actual
 * @param {number} paginationConfig.rowsPerPage - Filas por página
 * @param {function} paginationConfig.handleChangePage - Manejador de cambio de página
 * @param {function} paginationConfig.handleChangeRowsPerPage - Manejador de cambio de filas por página
 * @param {boolean} [actionsTh] - Mostrar columna "Acciones" en encabezado
 * @param {JSX} children - Conjunto de componentes <tr/>
 * @returns {JSX} Contenedor renderizado con tabla, herramientas y paginación
 */
export default function TableContainer({
  id,
  title,
  tableHeads,
  opcionesFiltro,
  customFiltro,
  onSearch,
  paginationConfig,
  actionsTh,
  secondaryActions,
  statusArr,
  children,
  actionButtonClick,
  actionButtonTitle,
  secondActionButtonClick,
  secondActionButtonTitle,
  filterTitle,
  containerClassName,
  withCard = true,
}) {
  const [brandTheme] = loadState("useTheme");

  // useEffect(() => {
  //     console.log(paginationConfig);
  // }, []);

  const tableContent = (
    <div className="mb-3">
      <div className="d-flex">
        {actionButtonTitle && (
          <button onClick={actionButtonClick} className=" btn mb-3 py-2">
            {actionButtonTitle}
          </button>
        )}
        {secondActionButtonTitle && (
          <button
            onClick={secondActionButtonClick}
            className="ms-auto btn mb-3 py-2"
          >
            {secondActionButtonTitle}
          </button>
        )}
      </div>
      {customFiltro}
      {opcionesFiltro && (
        <ActionsToolbar
          opcionesFiltro={opcionesFiltro}
          statusArr={statusArr}
          onSearch={onSearch}
          secondaryActions={secondaryActions}
          filterTitle={filterTitle}
        />
      )}

      <div
        id="TableContainer"
        className={`table-responsive mb-4 ${containerClassName || ""}`}
      >
        <table className="table table-hover">
          <thead>
            <tr className="text-center">
              {tableHeads.map((th) => {
                return (
                  <th key={th} className={`bg-${brandTheme} text-white`}>
                    {th}
                  </th>
                );
              })}
              {actionsTh && (
                <th className={`bg-${brandTheme} text-white text-center`}>
                  Acciones
                </th>
              )}
            </tr>
          </thead>

          <tbody>{children}</tbody>
        </table>
      </div>

      {paginationConfig?.type == "md" && (
        <div className="d-flex justify-content-between w-100 gap-4 pe-3">
          <Pagination
            page={paginationConfig.page ? paginationConfig.page : 1}
            count={
              paginationConfig.total
                ? Math.ceil(paginationConfig.total / 10)
                : 10
            }
            boundaryCount={1}
            siblingCount={0}
            onChange={paginationConfig.handleChange}
          />
          <div className="d-flex gap-2">
            <b>Total:</b>
            <p>{paginationConfig.total}</p>
          </div>
        </div>
      )}

      {paginationConfig?.type == "lg" && (
        <TablePagination
          align="left"
          component="div"
          count={paginationConfig.total ? paginationConfig.total : 0}
          page={paginationConfig.page ? paginationConfig.page : 0}
          rowsPerPage={
            paginationConfig.rowsPerPage ? paginationConfig.rowsPerPage : 10
          }
          onPageChange={
            paginationConfig.handleChangePage
              ? paginationConfig.handleChangePage
              : () => {}
          }
          onRowsPerPageChange={
            paginationConfig.handleChangeRowsPerPage
              ? paginationConfig.handleChangeRowsPerPage
              : () => {}
          }
        />
      )}
    </div>
  );

  return (
    <ThemeProvider theme={MUItheme}>
      <style>{`
                .MuiPagination-root button.Mui-selected {
                    background-color: var(--${brandTheme}) !important;
                }
            `}</style>
      {withCard ? (
        <Card title={title} id={id}>
          {tableContent}
        </Card>
      ) : (
        tableContent
      )}
    </ThemeProvider>
  );
}
