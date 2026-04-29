// GeneracionFolios.jsx
import { Row, Col, Card, Form, InputGroup, Button, Table } from "react-bootstrap";
import { useEffect, useMemo, useState } from "react";
import { folioService } from "@services/folioService";
/**
 * Arma el folio según opciones actuales.
 * @param {Object} p
 * @param {string} p.prefijo
 * @param {string} p.numero
 * @param {number} p.longitud
 * @param {string} p.separador
 * @param {boolean} p.incluirAnio
 * @param {string=} p.sufijo
 * @param {boolean} p.rellenarConCeros
 */
function buildFolio({
    prefijo,
    numero,
    longitud,
    separador,
    incluirAnio,
    sufijo,
    rellenarConCeros,
}) {
    const year = new Date().getFullYear();
    const n = rellenarConCeros
        ? numero.padStart(Number.isFinite(longitud) ? Number(longitud) : 1, "0")
        : numero;

    const parts = [prefijo?.trim()].filter(Boolean);
    if (incluirAnio) parts.push(String(year));
    parts.push(n);

    const folio = parts.join(separador || "-") + (sufijo ? `${separador}${sufijo}` : "");
    return folio.replace(/\s+/g, " ").trim();
}



/**
 * @typedef {Object} RowFolio
 * @property {string} folio
 * @property {"Activo"|"Reservado"|"Usado"} estado
 * @property {string} fecha
 */

export default function GeneracionFolios() {
    // ---- estado del formulario (sin tipos TS)

    const [descripcion, setDescripcion] = useState("Formato Único Nuevo");
    const [numerica, setNumerica] = useState(false);
    const [incremental, setIncremental] = useState(1);
    const [fechaReinicio, setFechaReinicio] = useState(""); // "YYYY-MM-DD" o ""
    const [crearNuevoTipo, setCrearNuevoTipo] = useState(false);

    const [prefijo, setPrefijo] = useState("ZAC");
    const [numeroInicial, setNumeroInicial] = useState("0001");
    const [longitudNumerica, setLongitudNumerica] = useState(6);
    const [separador, setSeparador] = useState("-");
    const [sufijo, setSufijo] = useState("");
    const [rellenarConCeros, setRellenarConCeros] = useState(true);
    const [incluirAnio, setIncluirAnio] = useState(true);
    const [ambito, setAmbito] = useState("Área");
    const [reiniciarCadaAnio, setReiniciarCadaAnio] = useState(true);

    // estados
    const [tiposFolio, setTiposFolio] = useState([]);
    const [tipoId, setTipoId] = useState(null);
    const [previewNext, setPreviewNext] = useState(null);
    const [mostrarTabla, setMostrarTabla] = useState(true);


    // loading general y loading del botón "Siguiente folio"
    const [loading, setLoading] = useState(false);
    const [loadingNext, setLoadingNext] = useState(false);

    // cargar tipos
    useEffect(() => {
        const fetchTiposFolio = async () => {
            try {
                setLoading(true);
                const data = await folioService.listarTiposFolio();
                const conPrefijo = data.filter(i => i.prefijo && i.prefijo.trim() !== "");
                const opciones = conPrefijo.map(i => ({ label: i.prefijo, value: i.id }));
                setTiposFolio(opciones);

                // valor por defecto si no hay selección
                if (!tipoId && opciones.length > 0) {
                    setTipoId(opciones[0].value);
                }
            } catch (e) {
                console.error("Error al cargar tipos de folio:", e);
            } finally {
                setLoading(false);
            }
        };

        fetchTiposFolio();
    }, []);

    // si cambia el tipo, limpia el preview
    useEffect(() => {
        setPreviewNext(null);
    }, [tipoId]);

    // handler del select
    const handleChangeTipo = (e) => {
        setTipoId(Number(e.target.value));
    };

    // handler del botón "Siguiente folio"
    const handlePreviewNext = async () => {
        if (!tipoId) return;
        try {
            setLoadingNext(true);
            const data = await folioService.obtenerSiguienteFolio(tipoId);
            setPreviewNext(data);
            setMostrarTabla(false); // 👈 oculta la tabla normal
        } catch (err) {
            console.error("Error al previsualizar siguiente folio:", err);
            setPreviewNext(null);
        } finally {
            setLoadingNext(false);
        }
    };




    /** @type {[RowFolio[], Function]} */
    const [rows, setRows] = useState([]);

    const preview = useMemo(
        () =>
            buildFolio({
                prefijo,
                numero: numeroInicial,
                longitud: Number(longitudNumerica) || 1,
                separador,
                incluirAnio,
                sufijo,
                rellenarConCeros,
            }),
        [prefijo, numeroInicial, longitudNumerica, separador, incluirAnio, sufijo, rellenarConCeros]
    );

    const handleGenerar = async () => {
        try {
            const apiFolio = await folioService.generarPorTipoId(tipoId);
            console.log("[FOLIO API] tipoId:", tipoId, "→", apiFolio);
            const fecha = new Date().toLocaleDateString();
            setRows(r => [{ folio: String(apiFolio), estado: "Activo", fecha }, ...r]);
            // ... tu lógica para incrementar numeroInicial
        } catch (e) {
            console.error("[FOLIO API][ERROR]:", e?.response?.data ?? e.message);
        }
    };





    // Asegúrate de tener importado el servicio:
    // import { folioService } from "@services/folio.service";


    const handleCrearTipoFolio = async () => {
        setLoading(true);
        try {
            const payload = {
                descripcion: (descripcion ?? "").trim(),
                prefijo: (prefijo ?? "").trim().toUpperCase(),
                folioInicial: parseInt(String(numeroInicial).replace(/\D/g, ""), 10) || 0,
                longitud: Number(longitudNumerica) || 1,
                numerica: Boolean(numerica),
                sufijo: (sufijo ?? "").trim() ? (sufijo ?? "").trim().toUpperCase() : null,
                separador: (separador ?? "").trim().slice(0, 1) || "", // "" | "-" | "/"
                incremental: Math.max(1, Number(incremental) || 1),
                fechaReinicio: (fechaReinicio ?? "").trim() ? fechaReinicio : null, // "YYYY-MM-DD" | null
            };

            await folioService.crearFolio(payload);

            // Feedback + reset ligero
            alert("Tipo de folio creado correctamente.");
            setCrearNuevoTipo(false);
            setSufijo("");
            setSeparador("");
        } catch (e) {
            console.error("[folio][crear] ERROR:", e?.response?.data ?? e.message);
            alert(`No se pudo crear el tipo de folio: ${e?.response?.data ?? e.message}`);
        } finally {
            setLoading(false);
        }
    };







    const handleGuardarConfig = async () => {
        setLoading(true);
        try {
            const payload = {
                descripcion: (descripcion ?? "").trim(),
                prefijo: (prefijo ?? "").trim().toUpperCase(),
                folioInicial: parseInt(String(numeroInicial).replace(/\D/g, ""), 10) || 0,
                longitud: Number(longitudNumerica) || 1,
                numerica: Boolean(numerica),
                sufijo: (sufijo ?? "").trim() ? (sufijo ?? "").trim().toUpperCase() : null,
                separador: (separador ?? "").trim().slice(0, 1) || "",
                incremental: Number(incremental) || 1,
                fechaReinicio: (fechaReinicio ?? "").trim() ? fechaReinicio : null,
            };
            await folioService.guardarConfig(payload);
            alert("Configuración guardada.");
            setCrearNuevoTipo(false);
        } catch (e) {
            alert(`No se pudo guardar: ${e?.response?.data ?? e.message}`);
        } finally {
            setLoading(false);
        }
    };


    const handleCancelar = () => {
        setPrefijo("ZAC");
        setNumeroInicial("0001");
        setLongitudNumerica(6);
        setSeparador("-");
        setSufijo("");
        setRellenarConCeros(true);
        setIncluirAnio(true);
        setAmbito("Área");
        setReiniciarCadaAnio(true);
    };

    return (
        <div className="container-fluid py-3">
            <div className="text-muted mb-3" style={{ fontSize: ".95rem" }}></div>

            <h1 className="mb-4" style={{ fontWeight: 700 }}>Generación de Folios</h1>

            <Row xs={1} lg={2} className="g-4">
                <Col>
                    <Card className="h-100">
                        <Card.Body>
                            <Form className="d-grid gap-3">

                                {/* Toggle para crear nuevo tipo */}
                                <Form.Check
                                    id="crearNuevoTipo"
                                    type="checkbox"
                                    label="Crear nuevo tipo de folio"
                                    checked={crearNuevoTipo}
                                    onChange={(e) => setCrearNuevoTipo(e.target.checked)}
                                />

                                {/* ======= MODO NORMAL (Generar) ======= */}
                                {!crearNuevoTipo && (
                                    <>
                                        <Form.Group controlId="tipoFolio">
                                            <Form.Label>Tipo de folio</Form.Label>
                                            <Form.Select
                                                value={tipoId}
                                                onChange={(e) => setTipoId(Number(e.target.value))}
                                                disabled={loading}
                                            >
                                                {tiposFolio.map((o) => (
                                                    <option key={o.value} value={o.value}>
                                                        {o.label}
                                                    </option>
                                                ))}
                                            </Form.Select>
                                        </Form.Group>

                                        <div className="d-flex gap-3 pt-2">
                                            <Button variant="primary" onClick={handleGenerar} disabled={loading}>
                                                {loading ? "Generando..." : "Generar"}
                                            </Button>
                                            <Button variant="outline-secondary" onClick={handleCancelar} disabled={loading}>
                                                Cancelar
                                            </Button>
                                            {/* 🔹 Nuevo botón: calcular siguiente */}
                                            <Button
                                                variant="success"
                                                onClick={handlePreviewNext}
                                                disabled={loadingNext || !tipoId}
                                            >
                                                {loadingNext ? "Calculando..." : "Calcular siguiente"}
                                            </Button>
                                        </div>
                                    </>
                                )}

                                {/* ======= MODO CREAR NUEVO TIPO (sólo campos del request) ======= */}
                                {crearNuevoTipo && (
                                    <>
                                        <Form.Group controlId="descripcion">
                                            <Form.Label>Descripción</Form.Label>
                                            <Form.Control
                                                value={descripcion}
                                                onChange={(e) => setDescripcion(e.target.value)}
                                                placeholder="Formato Único Nuevo"
                                                disabled={loading}
                                            />
                                        </Form.Group>

                                        <Form.Group controlId="prefijo">
                                            <Form.Label>Prefijo</Form.Label>
                                            <Form.Control
                                                value={prefijo}
                                                onChange={(e) => setPrefijo(e.target.value.toUpperCase())}
                                                placeholder="ZAC"
                                                disabled={loading}
                                            />
                                        </Form.Group>

                                        <Row className="g-3">
                                            <Col md={6}>
                                                <Form.Group controlId="numeroInicial">
                                                    <Form.Label>Folio inicial</Form.Label>
                                                    <Form.Control
                                                        value={numeroInicial}
                                                        onChange={(e) => setNumeroInicial(e.target.value.replace(/\D/g, ""))}
                                                        placeholder="0001"
                                                        inputMode="numeric"
                                                        disabled={loading}
                                                    />
                                                </Form.Group>
                                            </Col>
                                            <Col md={6}>
                                                <Form.Group controlId="longitudNumerica">
                                                    <Form.Label>Longitud numérica</Form.Label>
                                                    <Form.Control
                                                        value={longitudNumerica}
                                                        onChange={(e) =>
                                                            setLongitudNumerica(Math.max(1, parseInt(e.target.value || "1", 10)))
                                                        }
                                                        type="number"
                                                        min={1}
                                                        step={1}
                                                        placeholder="6"
                                                        disabled={loading}
                                                    />
                                                </Form.Group>
                                            </Col>
                                        </Row>

                                        <Row className="g-3">
                                            <Col md={6}>
                                                <Form.Group controlId="separador">
                                                    <Form.Label>Separador</Form.Label>
                                                    <InputGroup>
                                                        <Form.Control
                                                            value={separador}
                                                            onChange={(e) =>
                                                                setSeparador(e.target.value.replace(/\s/g, "").slice(0, 1))
                                                            }
                                                            placeholder="-"
                                                            maxLength={1}
                                                            disabled={loading}
                                                        />
                                                    </InputGroup>
                                                </Form.Group>
                                            </Col>
                                            <Col md={6}>
                                                <Form.Group controlId="sufijo">
                                                    <Form.Label>Sufijo (opcional)</Form.Label>
                                                    <Form.Control
                                                        value={sufijo}
                                                        onChange={(e) => setSufijo(e.target.value.toUpperCase())}
                                                        placeholder=""
                                                        disabled={loading}
                                                    />
                                                </Form.Group>
                                            </Col>
                                        </Row>

                                        <Row className="g-3">
                                            <Col md={6}>
                                                <Form.Group controlId="incremental">
                                                    <Form.Label>Incremento</Form.Label>
                                                    <Form.Control
                                                        type="number"
                                                        min={1}
                                                        step={1}
                                                        value={incremental}
                                                        onChange={(e) =>
                                                            setIncremental(Math.max(1, parseInt(e.target.value || "1", 10)))
                                                        }
                                                        placeholder="1"
                                                        disabled={loading}
                                                    />
                                                </Form.Group>
                                            </Col>
                                            <Col md={6}>
                                                <Form.Group controlId="numerica">
                                                    <Form.Label>¿Numérica?</Form.Label>
                                                    <div>
                                                        <Form.Check
                                                            id="numericaCheck"
                                                            type="checkbox"
                                                            label="La parte variable del folio es numérica"
                                                            checked={numerica}
                                                            onChange={(e) => setNumerica(e.target.checked)}
                                                            disabled={loading}
                                                        />
                                                    </div>
                                                </Form.Group>
                                            </Col>
                                        </Row>

                                        <Row className="g-3">
                                            <Col md={6}>
                                                <Form.Group controlId="fechaReinicio">
                                                    <Form.Label>Fecha de reinicio (opcional)</Form.Label>
                                                    <Form.Control
                                                        type="date"
                                                        value={fechaReinicio}
                                                        onChange={(e) => setFechaReinicio(e.target.value)}
                                                        disabled={loading}
                                                    />
                                                    <Form.Text className="text-muted">
                                                        Si se deja vacío, se enviará <code>null</code>.
                                                    </Form.Text>
                                                </Form.Group>
                                            </Col>
                                        </Row>

                                        <div className="d-flex gap-3 pt-2">
                                            <Button variant="success" onClick={handleCrearTipoFolio} disabled={loading}>
                                                {loading ? "Guardando..." : "Crear Tipo de Folio"}
                                            </Button>
                                        </div>
                                    </>
                                )}
                            </Form>
                        </Card.Body>
                    </Card>
                </Col>

                <Col>
                    <Card className="mb-3">
                        <Card.Body>
                            <div className="mb-2 text-muted">Vista Previa</div>
                            <h3 className="m-0 fw-bold">{previewNext?.siguienteFolio || preview || "—"}</h3>
                        </Card.Body>
                    </Card>

                    {/* 🔹 Mostrar tabla normal o preview según el estado */}
                    {mostrarTabla ? (
                        <Card>
                            <Card.Body>
                                <div className="mb-3 fw-semibold">Tabla de folios generados</div>
                                <Table responsive bordered hover size="sm">
                                    <thead>
                                        <tr>
                                            <th>Folio</th>
                                            <th>Estado</th>
                                            <th>Fecha de Generación</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {rows.length === 0 ? (
                                            <tr>
                                                <td colSpan={3} className="text-center text-muted">— Sin registros —</td>
                                            </tr>
                                        ) : (
                                            rows.map((r, i) => (
                                                <tr key={i}>
                                                    <td className="fw-semibold">{r.folio}</td>
                                                    <td>{r.estado}</td>
                                                    <td>{r.fecha}</td>
                                                </tr>
                                            ))
                                        )}
                                    </tbody>
                                </Table>
                            </Card.Body>
                        </Card>
                    ) : (
                        <Card>
                            <Card.Body>
                                <div className="mb-3 fw-semibold">Siguiente folio calculado</div>
                                {previewNext ? (
                                    <Table bordered hover size="sm">
                                        <thead>
                                            <tr>
                                                <th>Tipo ID</th>
                                                <th>Siguiente Folio</th>
                                                <th>Consecutivo</th>
                                                <th>Año</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <tr>
                                                <td>{previewNext.tipoId}</td>
                                                <td className="fw-semibold">{previewNext.siguienteFolio}</td>
                                                <td>{previewNext.siguienteConsecutivo}</td>
                                                <td>{previewNext.anio}</td>
                                            </tr>
                                        </tbody>
                                    </Table>
                                ) : (
                                    <div className="text-center text-muted">— Sin datos —</div>
                                )}
                                <div className="text-end mt-3">
                                    <Button
                                        variant="outline-secondary"
                                        size="sm"
                                        onClick={() => setMostrarTabla(true)}
                                    >
                                        Volver a tabla
                                    </Button>
                                </div>
                            </Card.Body>
                        </Card>
                    )}
                </Col>

            </Row>
        </div>
    );

}
