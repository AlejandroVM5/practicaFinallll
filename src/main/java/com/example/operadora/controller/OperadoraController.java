package com.example.operadora.controller;

import com.example.operadora.dto.ProcesarSolicitudRequest;
import com.example.operadora.dto.RegistroSolicitudRequest;
import com.example.operadora.entity.*;
import com.example.operadora.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@CrossOrigin
@RequestMapping("/api/operadora")
public class OperadoraController {

    private final ClienteRepository clienteRepository;
    private final LineaRepository lineaRepository;
    private final LineaServicioRepository lineaServicioRepository;
    private final ReciboRepository reciboRepository;
    private final ConsumoRepository consumoRepository;
    private final PlanRepository planRepository;
    private final SolicitudCambioPlanRepository solicitudRepository;

    public OperadoraController(ClienteRepository clienteRepository,
                               LineaRepository lineaRepository,
                               LineaServicioRepository lineaServicioRepository,
                               ReciboRepository reciboRepository,
                               ConsumoRepository consumoRepository,
                               PlanRepository planRepository,
                               SolicitudCambioPlanRepository solicitudRepository) {
        this.clienteRepository = clienteRepository;
        this.lineaRepository = lineaRepository;
        this.lineaServicioRepository = lineaServicioRepository;
        this.reciboRepository = reciboRepository;
        this.consumoRepository = consumoRepository;
        this.planRepository = planRepository;
        this.solicitudRepository = solicitudRepository;
    }

    // =========================================================================
    // a. Resumen de cuenta del cliente (1.5 puntos)
    // GET /api/operadora/clientes/{idCliente}/resumen
    // =========================================================================
    @GetMapping("/clientes/{idCliente}/resumen")
    public ResponseEntity<Map<String, Object>> obtenerResumenCliente(@PathVariable("idCliente") String idStr) {
        int idCliente;
        try {
            idCliente = Integer.parseInt(idStr);
            if (idCliente <= 0) {
                return error(HttpStatus.BAD_REQUEST, "El identificador del cliente debe ser un entero positivo");
            }
        } catch (NumberFormatException e) {
            return error(HttpStatus.BAD_REQUEST, "El identificador del cliente debe ser numérico");
        }

        Optional<Cliente> optCliente = clienteRepository.findById(idCliente);
        if (optCliente.isEmpty()) {
            return error(HttpStatus.NOT_FOUND, "Cliente no encontrado");
        }

        Cliente cliente = optCliente.get();
        List<Linea> lineas = lineaRepository.findByCliente_IdCliente(idCliente);

        int totalLineas = lineas.size();
        int lineasActivas = 0;
        List<Map<String, Object>> listaLineasDto = new ArrayList<>();

        for (Linea linea : lineas) {
            if ("ACTIVA".equalsIgnoreCase(linea.getEstado())) {
                lineasActivas++;
            }

            List<LineaServicio> lsList = lineaServicioRepository.findByLinea_IdLinea(linea.getIdLinea());
            List<String> serviciosNombres = new ArrayList<>();
            for (LineaServicio ls : lsList) {
                serviciosNombres.add(ls.getServicio().getNombre());
            }

            Map<String, Object> lineaMap = new LinkedHashMap<>();
            lineaMap.put("numero", linea.getNumero());
            lineaMap.put("plan", linea.getPlan().getNombre());
            lineaMap.put("estado", linea.getEstado());
            lineaMap.put("serviciosAdicionales", serviciosNombres);
            listaLineasDto.add(lineaMap);
        }

        List<Recibo> recibosPendientes = reciboRepository.findByLinea_Cliente_IdClienteAndEstado(idCliente, "PENDIENTE");
        BigDecimal montoPendiente = BigDecimal.ZERO;
        for (Recibo r : recibosPendientes) {
            montoPendiente = montoPendiente.add(r.getMonto());
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("nombreCompleto", cliente.getNombres() + " " + cliente.getApellidos());
        data.put("cantidadTotalLineas", totalLineas);
        data.put("cantidadLineasActivas", lineasActivas);
        data.put("montoTotalRecibosPendientes", montoPendiente.setScale(2, RoundingMode.HALF_UP));
        data.put("lineas", listaLineasDto);

        return success(HttpStatus.OK, data);
    }

    // =========================================================================
    // b. Consulta de consumo (1.5 puntos)
    // GET /api/operadora/consumos?mes=11&anio=2026&estado=EXCEDIDO
    // =========================================================================
    @GetMapping("/consumos")
    public ResponseEntity<Map<String, Object>> consultarConsumos(
            @RequestParam(value = "mes", required = false) String mesStr,
            @RequestParam(value = "anio", required = false) String anioStr,
            @RequestParam(value = "estado", required = false) String estadoFiltro) {

        if (mesStr == null || mesStr.isBlank() || anioStr == null || anioStr.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, "Los parámetros 'mes' y 'anio' son obligatorios");
        }

        int mes;
        int anio;
        try {
            mes = Integer.parseInt(mesStr.trim());
            anio = Integer.parseInt(anioStr.trim());
        } catch (NumberFormatException e) {
            return error(HttpStatus.BAD_REQUEST, "Los parámetros 'mes' y 'anio' deben ser números enteros");
        }

        if (mes < 1 || mes > 12) {
            return error(HttpStatus.BAD_REQUEST, "El parámetro 'mes' debe estar entre 1 y 12");
        }
        if (anio <= 0) {
            return error(HttpStatus.BAD_REQUEST, "El parámetro 'anio' debe ser un número positivo");
        }

        String filtroNormalizado = null;
        if (estadoFiltro != null && !estadoFiltro.isBlank()) {
            filtroNormalizado = estadoFiltro.trim().toUpperCase();
            if (!filtroNormalizado.equals("NORMAL") && !filtroNormalizado.equals("ALERTA") && !filtroNormalizado.equals("EXCEDIDO")) {
                return error(HttpStatus.BAD_REQUEST, "El parámetro 'estado' solo permite los valores: NORMAL, ALERTA o EXCEDIDO");
            }
        }

        List<Consumo> consumos = consumoRepository.findByMesAndAnio(mes, anio);
        List<Map<String, Object>> resultados = new ArrayList<>();

        BigDecimal ochenta = new BigDecimal("80");
        BigDecimal cien = new BigDecimal("100");

        for (Consumo c : consumos) {
            Linea linea = c.getLinea();
            Cliente cliente = linea.getCliente();
            Plan plan = linea.getPlan();

            BigDecimal gbContratados = BigDecimal.valueOf(plan.getGbIncluidos());
            BigDecimal gbConsumidos = c.getGbConsumidos();

            BigDecimal porcentajeExacto = gbConsumidos
                    .multiply(cien)
                    .divide(gbContratados, 4, RoundingMode.HALF_UP);

            String estadoConsumo;
            if (porcentajeExacto.compareTo(ochenta) < 0) {
                estadoConsumo = "NORMAL";
            } else if (porcentajeExacto.compareTo(cien) <= 0) {
                estadoConsumo = "ALERTA";
            } else {
                estadoConsumo = "EXCEDIDO";
            }

            if (filtroNormalizado != null && !filtroNormalizado.equals(estadoConsumo)) {
                continue;
            }

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("numero", linea.getNumero());
            item.put("cliente", cliente.getNombres() + " " + cliente.getApellidos());
            item.put("plan", plan.getNombre());
            item.put("gbContratados", plan.getGbIncluidos());
            item.put("gbConsumidos", gbConsumidos.setScale(2, RoundingMode.HALF_UP));
            item.put("porcentajeConsumo", porcentajeExacto.setScale(2, RoundingMode.HALF_UP));
            item.put("estadoConsumo", estadoConsumo);
            resultados.add(item);
        }

        // Ordenar de mayor a menor porcentaje de consumo
        resultados.sort((a, b) -> {
            BigDecimal pa = (BigDecimal) a.get("porcentajeConsumo");
            BigDecimal pb = (BigDecimal) b.get("porcentajeConsumo");
            return pb.compareTo(pa);
        });

        return success(HttpStatus.OK, resultados);
    }

    // =========================================================================
    // c. Registro de solicitud de cambio de plan (1.5 puntos)
    // POST /api/operadora/solicitudes-cambio-plan
    // =========================================================================
    @PostMapping(value = "/solicitudes-cambio-plan", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> registrarSolicitudCambioPlan(@RequestBody RegistroSolicitudRequest req) {
        if (req == null || req.getNumero() == null || req.getNumero().isBlank() || req.getIdNuevoPlan() == null) {
            return error(HttpStatus.BAD_REQUEST, "Los parámetros 'numero' e 'idNuevoPlan' son obligatorios");
        }

        Optional<Linea> optLinea = lineaRepository.findByNumero(req.getNumero().trim());
        if (optLinea.isEmpty()) {
            return error(HttpStatus.NOT_FOUND, "La línea telefónica no existe");
        }

        Linea linea = optLinea.get();
        if (!"ACTIVA".equalsIgnoreCase(linea.getEstado())) {
            return error(HttpStatus.BAD_REQUEST, "La línea telefónica no se encuentra ACTIVA");
        }

        Optional<Plan> optNuevoPlan = planRepository.findById(req.getIdNuevoPlan());
        if (optNuevoPlan.isEmpty()) {
            return error(HttpStatus.NOT_FOUND, "El nuevo plan solicitado no existe");
        }

        Plan nuevoPlan = optNuevoPlan.get();
        if (linea.getPlan().getIdPlan().equals(nuevoPlan.getIdPlan())) {
            return error(HttpStatus.BAD_REQUEST, "El nuevo plan debe ser diferente al plan contratado actualmente");
        }

        Integer idCliente = linea.getCliente().getIdCliente();
        if (reciboRepository.existsByLinea_Cliente_IdClienteAndEstado(idCliente, "PENDIENTE")) {
            return error(HttpStatus.CONFLICT, "El cliente tiene recibos pendientes de pago");
        }

        if (solicitudRepository.existsByLinea_IdLineaAndEstado(linea.getIdLinea(), "PENDIENTE")) {
            return error(HttpStatus.CONFLICT, "La línea ya cuenta con una solicitud de cambio de plan PENDIENTE");
        }

        SolicitudCambioPlan solicitud = new SolicitudCambioPlan();
        solicitud.setLinea(linea);
        solicitud.setPlanActual(linea.getPlan());
        solicitud.setNuevoPlan(nuevoPlan);
        solicitud.setFechaSolicitud(LocalDateTime.now());
        solicitud.setFechaProcesamiento(null);
        solicitud.setEstado("PENDIENTE");

        SolicitudCambioPlan guardada = solicitudRepository.save(solicitud);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("idSolicitud", guardada.getIdSolicitud());
        data.put("numero", linea.getNumero());
        data.put("planActual", linea.getPlan().getNombre());
        data.put("planSolicitado", nuevoPlan.getNombre());
        data.put("estado", guardada.getEstado());

        return success(HttpStatus.CREATED, data);
    }

    // =========================================================================
    // d. Procesamiento de solicitud de cambio de plan (1.5 puntos)
    // PUT /api/operadora/solicitudes-cambio-plan/{idSolicitud}
    // =========================================================================
    @Transactional
    @PutMapping(value = "/solicitudes-cambio-plan/{idSolicitud}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> procesarSolicitudCambioPlan(
            @PathVariable("idSolicitud") String idStr,
            @RequestBody ProcesarSolicitudRequest req) {

        int idSolicitud;
        try {
            idSolicitud = Integer.parseInt(idStr);
            if (idSolicitud <= 0) {
                return error(HttpStatus.BAD_REQUEST, "El identificador de la solicitud debe ser un entero positivo");
            }
        } catch (NumberFormatException e) {
            return error(HttpStatus.BAD_REQUEST, "El identificador de la solicitud debe ser numérico");
        }

        if (req == null || req.getAccion() == null || req.getAccion().isBlank()) {
            return error(HttpStatus.BAD_REQUEST, "El parámetro 'accion' es obligatorio (APROBAR o RECHAZAR)");
        }

        String accion = req.getAccion().trim().toUpperCase();
        if (!accion.equals("APROBAR") && !accion.equals("RECHAZAR")) {
            return error(HttpStatus.BAD_REQUEST, "La acción debe ser APROBAR o RECHAZAR");
        }

        Optional<SolicitudCambioPlan> optSolicitud = solicitudRepository.findById(idSolicitud);
        if (optSolicitud.isEmpty()) {
            return error(HttpStatus.NOT_FOUND, "Solicitud de cambio de plan no encontrada");
        }

        SolicitudCambioPlan solicitud = optSolicitud.get();
        if (!"PENDIENTE".equalsIgnoreCase(solicitud.getEstado())) {
            return error(HttpStatus.CONFLICT, "Solo se pueden procesar solicitudes en estado PENDIENTE");
        }

        Linea linea = solicitud.getLinea();
        if (accion.equals("APROBAR")) {
            linea.setPlan(solicitud.getNuevoPlan());
            lineaRepository.save(linea);
            solicitud.setEstado("APROBADO");
        } else {
            solicitud.setEstado("RECHAZADO");
        }

        solicitud.setFechaProcesamiento(LocalDateTime.now());
        solicitudRepository.save(solicitud);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("idSolicitud", solicitud.getIdSolicitud());
        data.put("numero", linea.getNumero());
        data.put("estadoFinal", solicitud.getEstado());
        data.put("planVigente", linea.getPlan().getNombre());

        return success(HttpStatus.OK, data);
    }

    // Manejo de JSON vacío o mal formado
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido() {
        return error(HttpStatus.BAD_REQUEST, "El cuerpo de la petición JSON es obligatorio y debe tener formato válido");
    }

    private ResponseEntity<Map<String, Object>> success(HttpStatus status, Object data) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "success");
        body.put("data", data);
        return ResponseEntity.status(status).body(body);
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String msg) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "error");
        body.put("msg", msg);
        return ResponseEntity.status(status).body(body);
    }
}
