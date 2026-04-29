/* eslint-disable no-unused-vars */

import React, { useEffect, useState } from "react";
import Card from "../../../utilities/card/Card";
import Table from "../../../utilities/table/Table";
import CustomForm from "../../../utilities/form/CustomForm";
import CustomModal from "../../../utilities/modal/CustomModal";
import useGetRequest from "../../../../hooks/useGetRequest";
import usePostRequest from "../../../../hooks/usePostRequest";
import { Button, Collapse, Row, Col, Form, Select } from "antd";

const ConceptoPercepcion = () => {
  const [conceptoPercepcion, setConceptoPercepcion] = useState([]);

  const [tipoPercepcion, setTipoPercepcion] = useState([]);
  const [claveIntPercepcion, setClaveIntPercepcion] = useState([]);
  const [isEdit, setIsEdit] = useState(false);

  // Estado para controlar la visibilidad del modal de eliminación
  const [openModalEliminar, setOpenModalEliminar] = useState(false);

  // Estado para manejar la información actual de un Concepto de Percepcion en edición/eliminación
  const [currentInfo, setCurrentInfo] = useState(false);

  // Estado para manejar el tipo de renderización (0 = tabla, 1 = agregar, 2 = editar)
  const [typeRender, setTypeRender] = useState(0);

  const [form] = Form.useForm();

  const [tabular, setTabular] = useState([]);
  const [casos, setCasos] = useState([]);
  const [criterios, setCriterios] = useState([]);

  const [dataTipoCategorias, setDataTipoCategorias] = useState([]);
  const [dataCatTipoClaveFederal, setDataCatTipoClaveFederal] = useState([]);
  const [dataCatTipoPuestos, setDataCatTipoPuestos] = useState([]);

  const [loading, setLoading] = useState(false);

  const totalMonto = tabular.reduce(
    (acc, item) => acc + parseFloat(item.monto || 0),
    0
  );

  const { Option } = Select;

  const puesto = Form.useWatch("puesto_name", form);
  const claveFederal = Form.useWatch("cve_fed", form);
  const categoria = Form.useWatch("cat_name", form);

  const sePuedeBuscar = puesto || claveFederal || categoria;

  // Custom hooks
  const {
    getData: obtenerConceptoPercepcion,
    loading: loadingConceptoPercepcionObtenidos,
    error: errorConceptoPercepcionObtenidos,
    response: responseConceptoPercepcionObtenidos,
  } = useGetRequest();

  const {
    getData: obtenerPercepciones,
    loading: loadingPercepcionesObtenidos,
    error: errorPercepcionesObtenidos,
    response: responsePercepcionesObtenidos,
  } = useGetRequest();

  const {
    getData: obtenerCatTipoCategorias,
    loading: loadingCatTipoCategoriasObtenidos,
    error: errorCatTipoCategoriasObtenidos,
    response: responseCatTipoCategoriasObtenidos,
  } = useGetRequest();

  const {
    getData: obtenerCatTipoClaveFederal,
    loading: loadingCatTipoClaveFederalObtenidos,
    error: errorCatTipoClaveFederalObtenidos,
    response: responseCatTipoClaveFederalObtenidos,
  } = useGetRequest();

  const {
    getData: obtenerCatTipoPuestos,
    loading: loadingCatTipoPuestosObtenidos,
    error: errorCatTipoPuestosObtenidos,
    response: responseCatTipoPuestosObtenidos,
  } = useGetRequest();

  const {
    getData: obtenerClaveIntPercepcion,
    loading: loadingClaveIntPercepcionObtenidos,
    error: errorClaveIntPercepcionObtenidos,
    response: responseClaveIntPercepcionObtenidos,
  } = useGetRequest();

  const handleBack = () => {
    setTypeRender(0);
  };

  // Definición de columnas de la tabla
  const columns = [
    {
      header: "Clave Federal",
      accessorKey: "claveFederal",
      filterFn: "includesString",
      cell: ({ getValue }) => {
        const claveid = Number(getValue()); // Convertimos a número
        const claveDesc = dataCatTipoClaveFederal?.find(
          (p) => p.id === claveid
        );
        return claveDesc ? claveDesc.cvefed : "Sin definir";
      },
    },
    {
      header: "Puesto",
      accessorKey: "puesto",
      filterFn: "includesString",
      cell: ({ getValue }) => {
        const puestoId = Number(getValue()); // Convertimos a número
        const puesto = dataCatTipoPuestos?.find((p) => p.id === puestoId);
        return puesto ? puesto.name : "Sin definir";
      },
    },
    {
      header: "Categoria",
      accessorKey: "categoria",
      filterFn: "includesString",
      cell: ({ getValue }) => {
        const categoriaId = Number(getValue()); // Convertimos a número
        const categoria = dataTipoCategorias?.find((p) => p.id === categoriaId);
        return categoria ? categoria.name : "Sin definir";
      },
    },
    {
      header: "Monto",
      accessorKey: "monto",
      filterFn: "includesString",
      cell: ({ getValue }) => {
        const monto = parseFloat(getValue());
        return monto.toLocaleString("es-MX", {
          style: "currency",
          currency: "MXN",
        });
      },
      footer: () =>
        totalMonto.toLocaleString("es-MX", {
          style: "currency",
          currency: "MXN",
        }),
    },
    {
      header: "Descripcion",
      accessorKey: "descripcion",
      filterFn: "includesString",
    },
    {
      header: "Periodicidad",
      accessorKey: "periodicidad",
      filterFn: "includesString",
    },
    {
      header: "Tipo",
      accessorKey: "tipo",
      filterFn: "includesString",
    },
    {
      header: "Formula Descripcion",
      accessorKey: "formulaDescripcion",
      filterFn: "includesString",
    },
    {
      header: "Grava ISR",
      accessorKey: "gravaISR",
      filterFn: "includesString",
    },
    {
      header: "Codigo Estatal",
      accessorKey: "codigoEstatal",
      filterFn: "includesString",
    },
    {
      header: "Codigo Federal",
      accessorKey: "codigoFederal",
      filterFn: "includesString",
    },
  ];

  // Actualiza el estado de 'data' cuando hay una nueva respuesta del servidor
  useEffect(() => {
    if (responseConceptoPercepcionObtenidos) {
      setConceptoPercepcion(responseConceptoPercepcionObtenidos);
    }

    if (responseClaveIntPercepcionObtenidos) {
      // Transformar la respuesta en el formato de opciones para el select
      const options = responseClaveIntPercepcionObtenidos.map((item) => ({
        value: item.clave_interna,
        label: `${item.clave_interna} - ${item.descripcion}`,
      }));
      setClaveIntPercepcion(options);
    }
  }, [
    responseConceptoPercepcionObtenidos,
    responseClaveIntPercepcionObtenidos,
  ]);

  useEffect(() => {
    if (responsePercepcionesObtenidos) {
      const tabularList = responsePercepcionesObtenidos.filter(
        (item) => item.tipo === "TABULAR"
      );
      const casosList = responsePercepcionesObtenidos.filter(
        (item) => item.tipo === "CASOS"
      );
      const creteriosList = responsePercepcionesObtenidos.filter(
        (item) => item.tipo === "CRITERIO"
      );

      setTabular(tabularList);
      setCasos(casosList);
      setCriterios(creteriosList);
    }
  }, [responsePercepcionesObtenidos]);

  const filtrar = (filtros) => {
    setLoading(true);
    const queryParams = new URLSearchParams();

    if (filtros.cat_name)
      queryParams.append("cat_name", decodeURIComponent(filtros.cat_name));
    if (filtros.cve_fed)
      queryParams.append("cve_fed", decodeURIComponent(filtros.cve_fed));
    if (filtros.puesto_name)
      queryParams.append(
        "puesto_name",
        decodeURIComponent(filtros.puesto_name)
      );

    obtenerPercepciones(
      `/recursos_humanos/nomina-concepto-percepciones/obtenerDetallesDePercepcionesPorFiltro?${queryParams.toString()}`
    ).finally(() => {
      setLoading(false);
    });
  };

  // Metodo para obtener todos los bancos
  useEffect(() => {
    obtenerCatTipoCategorias(
      `/recursos_humanos/catalogos-tipo-nomina/cat-tipo-categoria`
    );
  }, []);

  // Metodo para obtener todos los bancos
  useEffect(() => {
    obtenerCatTipoClaveFederal(
      `/recursos_humanos/catalogos-tipo-nomina/cat-tipo-clave`
    );
  }, []);

  // Metodo para obtener todos los bancos
  useEffect(() => {
    obtenerCatTipoPuestos(
      `/recursos_humanos/catalogos-tipo-nomina/cat-tipo-puesto`
    );
  }, []);

  // Actualiza el estado de 'data' cuando hay una nueva respuesta del servidor
  useEffect(() => {
    if (responseCatTipoCategoriasObtenidos) {
      setDataTipoCategorias(responseCatTipoCategoriasObtenidos);
    }
    if (responseCatTipoClaveFederalObtenidos) {
      setDataCatTipoClaveFederal(responseCatTipoClaveFederalObtenidos);
    }
    if (responseCatTipoPuestosObtenidos) {
      setDataCatTipoPuestos(responseCatTipoPuestosObtenidos);
    }
  }, [
    responseCatTipoCategoriasObtenidos,
    responseCatTipoClaveFederalObtenidos,
    responseCatTipoPuestosObtenidos,
  ]);

  const limpiar = () => {
    setTabular([]);
    setCasos([]);
    setCriterios([]);
    setLoading(false);
  };

  return (
    <>
      <div
        style={{ backgroundColor: "lightgray" }}
        className="align-items-center mt-3 mb-4 gap-3 p-3 rounded"
      >
        <Form layout="vertical" form={form} onFinish={filtrar}>
          <Row gutter={16}>
            <Col span={6}>
              <Form.Item label="Clave Federal" name="cve_fed">
                <Select
                  showSearch
                  allowClear
                  placeholder="Selecciona una clave federal"
                  optionFilterProp="children"
                  filterOption={(input, option) =>
                    option?.children
                      ?.toLowerCase()
                      .includes(input.toLowerCase())
                  }
                >
                  {dataCatTipoClaveFederal.map((item) => (
                    <Select.Option key={item.id} value={item.cvefed}>
                      {item.cvefed}
                    </Select.Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item label="Puesto" name="puesto_name">
                <Select
                  showSearch
                  allowClear
                  mode="combobox"
                  placeholder="Selecciona o escribe un puesto"
                  filterOption={(input, option) =>
                    option?.children
                      ?.toLowerCase()
                      .includes(input.toLowerCase())
                  }
                >
                  {dataCatTipoPuestos.map((item) => (
                    <Select.Option key={item.id} value={item.name}>
                      {item.name}
                    </Select.Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item label="Categoría" name="cat_name">
                <Select
                  showSearch
                  allowClear
                  placeholder="Selecciona una categoría"
                  optionFilterProp="children"
                  filterOption={(input, option) =>
                    option?.children
                      ?.toLowerCase()
                      .includes(input.toLowerCase())
                  }
                >
                  {dataTipoCategorias.map((item) => (
                    <Select.Option key={item.id} value={item.name}>
                      {item.name}
                    </Select.Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Row justify="end" gutter={16}>
            <Col>
              <Button
                className="w-100 d-flex justify-content-end mt-3"
                htmlType="submit"
                disabled={!sePuedeBuscar}
              >
                Buscar
              </Button>
            </Col>
            <Col>
              <Button
                className="w-100 d-flex justify-content-end mt-3"
                onClick={() => {
                  form.resetFields();
                  limpiar();
                }}
              >
                Limpiar
              </Button>
            </Col>
          </Row>
        </Form>
      </div>

      <Card
        title={
          typeRender === 1
            ? "Agregar concepto de percepción"
            : typeRender === 2
            ? "Editar concepto de percepción"
            : "Conceptos de percepción"
        }
        back={typeRender === 1 || typeRender === 2 ? handleBack : null}
        show={typeRender === 0}
      >
        {loading && (
          <div className="flex justify-center items-center py-10">
            <p className="text-lg text-gray-600">Cargando...</p>
          </div>
        )}
        {typeRender === 0 &&
          (tabular.length > 0 || casos.length > 0 || criterios.length > 0 ? (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 p-4">
              <div>
                <h2 className="text-lg font-semibold mb-2">Tipo TABULAR</h2>
                <Table
                  tableDesign={"concepto-percepciones"}
                  size="small"
                  data={tabular}
                  columns={columns}
                  pagination={{ pageSize: 5 }}
                  rowKey={(record, index) => index}
                />
                <div style={{ textAlign: "right", marginTop: 16 }}>
                  <strong>Total Monto:</strong>{" "}
                  {totalMonto.toLocaleString("es-MX", {
                    style: "currency",
                    currency: "MXN",
                  })}
                </div>
              </div>

              <div>
                <h2 className="text-lg font-semibold mb-2">Tipo CASOS</h2>
                <Table
                  tableDesign={"concepto-percepciones"}
                  size="small"
                  data={casos}
                  columns={columns}
                  pagination={{ pageSize: 5 }}
                  rowKey={(record, index) => index}
                />
              </div>
              <div>
                <h2 className="text-lg font-semibold mb-2">Tipo Criterio</h2>
                <Table
                  tableDesign={"concepto-percepciones"}
                  size="small"
                  data={criterios}
                  columns={columns}
                  pagination={{ pageSize: 5 }}
                  rowKey={(record, index) => index}
                />
              </div>
            </div>
          ) : (
            <div className="p-4 text-gray-500 italic">
              No hay recursos disponibles.
            </div>
          ))}
      </Card>
    </>
  );
};

export default ConceptoPercepcion;
