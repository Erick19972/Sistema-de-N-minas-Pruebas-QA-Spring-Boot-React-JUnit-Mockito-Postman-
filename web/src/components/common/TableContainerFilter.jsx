import {
  createTheme,
  Pagination,
  TablePagination,
  ThemeProvider,
} from "@mui/material";
import Card from "@utilitiesComponents/card/Card";
import { esES } from "@mui/material/locale";
import { loadHook as loadState } from "@utils/lattice-design";

const MUItheme = createTheme(esES);

/**
 * Contenedor para tabla con barra de herramientas, encabezados, cuerpo y paginación
 */
export default function TableContainerFilter({
  id,
  title,
  tableHeads,
  onSearch,
  paginationConfig,
  actionsTh,
  secondaryActions,
  children,
}) {
  const [brandTheme] = loadState("useTheme");

  return (
    <ThemeProvider theme={MUItheme}>
      <style>{`
        .MuiPagination-root button.Mui-selected {
          background-color: var(--${brandTheme}) !important;
        }
      `}</style>

      <Card title={title} id={id}>
        <div className="my-3">

          {/* Renderiza los filtros personalizados */}
          {secondaryActions && (
            <div className="mb-3">
              {secondaryActions}
            </div>
          )}

          <div className="table-responsive mb-4 text-center">
            <table className="table table-hover table-striped">
              <thead>
                <tr>
                  {tableHeads.map((th) => (
                    <th key={th} className={`bg-${brandTheme} text-white`}>
                      {th}
                    </th>
                  ))}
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

          {/* Paginación tipo "md" */}
          {paginationConfig?.type === "md" && (
            <div className="d-flex justify-content-between w-100 gap-4 pe-3">
              <Pagination
                page={paginationConfig.page || 1}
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

          {/* Paginación tipo "lg" */}
          {paginationConfig?.type === "lg" && (
            <TablePagination
              align="left"
              component="div"
              count={paginationConfig.total || 0}
              page={paginationConfig.page || 0}
              rowsPerPage={paginationConfig.rowsPerPage || 10}
              onPageChange={
                paginationConfig.handleChangePage || (() => {})
              }
              onRowsPerPageChange={
                paginationConfig.handleChangeRowsPerPage || (() => {})
              }
            />
          )}
        </div>
      </Card>
    </ThemeProvider>
  );
}
