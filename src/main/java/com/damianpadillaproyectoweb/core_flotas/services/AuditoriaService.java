package com.damianpadillaproyectoweb.core_flotas.services;

import com.damianpadillaproyectoweb.core_flotas.dto.AuditoriaVehiculoDTO;
import com.damianpadillaproyectoweb.core_flotas.dto.DetalleAuditoriaItemDTO;
import com.damianpadillaproyectoweb.core_flotas.dto.ResumenFlotaDTO;
import com.damianpadillaproyectoweb.core_flotas.models.*;
import com.damianpadillaproyectoweb.core_flotas.repositories.InstitucionRepository;
import com.damianpadillaproyectoweb.core_flotas.repositories.ReparacionRepository;
import com.damianpadillaproyectoweb.core_flotas.repositories.VehiculoRepository;
import org.springframework.stereotype.Service;
import com.damianpadillaproyectoweb.core_flotas.dto.DepreciacionMarcaDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuditoriaService {

    private static final double PENALIZACION_REINCIDENCIA = 50.0;

    private final VehiculoRepository vehiculoRepository;
    private final ReparacionRepository reparacionRepository;
    private final InstitucionRepository institucionRepository;

    public AuditoriaService(
            VehiculoRepository vehiculoRepository,
            ReparacionRepository reparacionRepository,
            InstitucionRepository institucionRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.reparacionRepository = reparacionRepository;
        this.institucionRepository = institucionRepository;
    }

    public List<AuditoriaVehiculoDTO> auditarFlota(
            Integer institucionId, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Vehiculo> vehiculos = (institucionId != null)
                ? vehiculoRepository.findByInstitucionId(institucionId)
                : vehiculoRepository.findAll();

        List<AuditoriaVehiculoDTO> resultado = new ArrayList<>();

        // FOR-EACH NIVEL 1: Recorre la tabla VEHICULOS
        vehiculos.forEach(vehiculo -> {
            resultado.add(evaluarVehiculo(vehiculo, fechaInicio, fechaFin));
        });

        return resultado;
    }

    public ResumenFlotaDTO obtenerResumenFlota(
            Integer institucionId, LocalDate fechaInicio, LocalDate fechaFin) {
        List<AuditoriaVehiculoDTO> auditorias = auditarFlota(institucionId, fechaInicio, fechaFin);

        String nombreInstitucion = "Consolidado Global";
        if (institucionId != null) {
            nombreInstitucion = institucionRepository.findById(institucionId)
                    .map(Institucion::getRazonSocial)
                    .orElse("Institución #" + institucionId);
        }

        double ahorroTotal = 0.0;
        double perdidasTotales = 0.0;
        int rentables = 0;
        int observacion = 0;
        int darDeBaja = 0;

        for (AuditoriaVehiculoDTO item : auditorias) {
            ahorroTotal += item.getAhorroSeguros();
            perdidasTotales += item.getGastoNeto();

            switch (item.getEstadoSugerido()) {
                case "RENTABLE" -> rentables++;
                case "EN OBSERVACIÓN" -> observacion++;
                default -> darDeBaja++;
            }
        }

        return new ResumenFlotaDTO(
                nombreInstitucion,
                auditorias.size(),
                redondear(ahorroTotal),
                redondear(perdidasTotales),
                rentables,
                observacion,
                darDeBaja
        );
    }

    private AuditoriaVehiculoDTO evaluarVehiculo(
            Vehiculo vehiculo, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Reparacion> reparaciones = (fechaInicio != null && fechaFin != null)
                ? reparacionRepository.findByVehiculoIdAndFechaIngresoBetweenOrderByFechaIngresoAsc(
                vehiculo.getId(), fechaInicio, fechaFin)
                : reparacionRepository.findByVehiculoIdOrderByFechaIngresoAsc(vehiculo.getId());

        Map<Integer, Integer> historialFallasPorRepuesto = new HashMap<>();
        List<DetalleAuditoriaItemDTO> desglose = new ArrayList<>();

        final double[] ahorroPotencialSeguros = {0.0};
        final double[] gastoTotalAcumulado = {0.0};
        final int[] alertasSobrecosto = {0};

        // FOR-EACH NIVEL 2 (ANIDADO): Recorre la tabla REPARACIONES de cada vehículo
        reparaciones.forEach(rep -> {
            if (rep.getEstado() != EstadoReparacion.CANCELADO && rep.getDetalles() != null) {

                // FOR-EACH NIVEL 3 (ANIDADO): Recorre DETALLE_REPARACION y compara contra REPUESTOS
                rep.getDetalles().forEach(det -> {
                    double precioCobrado = det.getPrecioUnitario();
                    double precioCatalogo = (det.getRepuesto().getPrecioBase() != null)
                            ? det.getRepuesto().getPrecioBase()
                            : precioCobrado;

                    // COMPARACIÓN ENTRE TABLAS 1: Precio cobrado en Detalle vs. Precio base en Repuesto
                    if (precioCobrado > precioCatalogo) {
                        alertasSobrecosto[0]++;
                    }

                    double costoBase = redondear(det.getCantidad() * precioCobrado);
                    boolean cubierto = Boolean.TRUE.equals(det.getCubiertoPorSeguro());

                    double coberturaMonto = cubierto ? costoBase : 0.0;
                    int porcentajeCobertura = cubierto ? 100 : 0;
                    double gastoNetoItem = cubierto ? 0.0 : costoBase;

                    Integer repuestoId = det.getRepuesto().getId();
                    int fallasPrevias = historialFallasPorRepuesto.getOrDefault(repuestoId, 0);
                    double penalizacion = fallasPrevias * PENALIZACION_REINCIDENCIA;
                    historialFallasPorRepuesto.put(repuestoId, fallasPrevias + 1);

                    double gastoRealItem = redondear(gastoNetoItem + penalizacion);

                    ahorroPotencialSeguros[0] += coberturaMonto;
                    gastoTotalAcumulado[0] += gastoRealItem;

                    desglose.add(new DetalleAuditoriaItemDTO(
                            rep.getFechaIngreso(),
                            det.getRepuesto().getNombre(),
                            det.getCantidad(),
                            costoBase,
                            coberturaMonto,
                            porcentajeCobertura,
                            penalizacion,
                            gastoRealItem
                    ));
                });
            }
        });

        // COMPARACIÓN ENTRE TABLAS 2: Cobertura acumulada vs. Tope de la tabla POLIZA
        Poliza poliza = vehiculo.getPoliza();
        double topePoliza = (poliza != null && poliza.getMontoCobertura() != null)
                ? poliza.getMontoCobertura()
                : 0.0;

        double ahorroRealSeguros = (topePoliza > 0)
                ? Math.min(ahorroPotencialSeguros[0], topePoliza)
                : ahorroPotencialSeguros[0];
        double excedenteSinCobertura = Math.max(0.0, ahorroPotencialSeguros[0] - ahorroRealSeguros);
        double gastoFinalInstitucion = redondear(gastoTotalAcumulado[0] + excedenteSinCobertura);

        // COMPARACIÓN ENTRE TABLAS 3: Gasto acumulado vs. Campo nuevo PRESUPUESTO_ANUAL y UMBRAL en VEHICULO
        double umbral = (vehiculo.getUmbralDepreciacion() != null) ? vehiculo.getUmbralDepreciacion() : 0.0;
        double presupuesto = (vehiculo.getPresupuestoAnual() != null && vehiculo.getPresupuestoAnual() > 0)
                ? vehiculo.getPresupuestoAnual()
                : redondear(umbral * 0.50);

        double balancePresupuesto = redondear(presupuesto - gastoFinalInstitucion);
        double porcentajeRiesgo = (umbral > 0)
                ? redondear((gastoFinalInstitucion / umbral) * 100.0)
                : 0.0;

        String estadoSugerido = clasificarRentabilidad(porcentajeRiesgo);

        String hallazgoComparativo = "Dentro de presupuesto y póliza";
        if (excedenteSinCobertura > 0) {
            hallazgoComparativo = "Excede cobertura póliza (+$" + redondear(excedenteSinCobertura) + ")";
        } else if (balancePresupuesto < 0) {
            hallazgoComparativo = "Déficit presupuesto (-$" + redondear(Math.abs(balancePresupuesto)) + ")";
        } else if (alertasSobrecosto[0] > 0) {
            hallazgoComparativo = alertasSobrecosto[0] + " ítem(s) sobre precio catálogo";
        }

        String nombreInstitucion = (vehiculo.getInstitucion() != null)
                ? vehiculo.getInstitucion().getRazonSocial()
                : "Sin asignar";
        String nombreAseguradora = (poliza != null && poliza.getAseguradora() != null)
                ? poliza.getAseguradora().getNombre()
                : "Sin aseguradora";

        return new AuditoriaVehiculoDTO(
                vehiculo.getId(),
                vehiculo.getPlaca(),
                vehiculo.getModelo(),
                nombreInstitucion,
                (poliza != null) ? poliza.getNumeroPoliza() : "N/A",
                nombreAseguradora,
                redondear(umbral),
                presupuesto,
                balancePresupuesto,
                hallazgoComparativo,
                redondear(ahorroRealSeguros),
                gastoFinalInstitucion,
                porcentajeRiesgo,
                estadoSugerido,
                reparaciones.size(),
                desglose
        );
    }

    private String clasificarRentabilidad(double porcentajeRiesgo) {
        if (porcentajeRiesgo >= 100.0) {
            return "DAR DE BAJA";
        }
        if (porcentajeRiesgo >= 80.0) {
            return "EN OBSERVACIÓN";
        }
        return "RENTABLE";
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public List<DepreciacionMarcaDTO> auditarDepreciacionPorMarca(Integer institucionId, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Vehiculo> todosVehiculos = vehiculoRepository.findAll();
        List<Reparacion> todasReparaciones = reparacionRepository.findAll();

        Map<String, Integer> conteoVehiculos = new HashMap<>();
        Map<String, Integer> conteoReparaciones = new HashMap<>();
        Map<String, Double> sumaUmbrales = new HashMap<>();
        Map<String, Double> sumaDepreciacion = new HashMap<>();

        // 1er forEach: Recorre vehículos y extrae la MARCA (primera palabra de modelo)
        todosVehiculos.forEach(v -> {
            if (institucionId != null && (v.getInstitucion() == null || !v.getInstitucion().getId().equals(institucionId))) {
                return;
            }
            String modeloRaw = (v.getModelo() != null && !v.getModelo().trim().isEmpty())
                    ? v.getModelo().trim() : "SIN_MARCA";
            String marca = modeloRaw.split("\\s+")[0].toUpperCase();

            conteoVehiculos.put(marca, conteoVehiculos.getOrDefault(marca, 0) + 1);
            double umbral = (v.getUmbralDepreciacion() != null) ? v.getUmbralDepreciacion() : 0.0;
            sumaUmbrales.put(marca, sumaUmbrales.getOrDefault(marca, 0.0) + umbral);

            // 2do forEach: Filtra reparaciones del vehículo dentro del rango de fechas
            todasReparaciones.forEach(rep -> {
                if (rep.getVehiculo() == null || !rep.getVehiculo().getId().equals(v.getId())) {
                    return;
                }
                if (rep.getEstado() != null && "CANCELADO".equalsIgnoreCase(rep.getEstado().name())) {
                    return;
                }
                LocalDate fechaRep = rep.getFechaIngreso();
                if (fechaRep != null) {
                    if (fechaInicio != null && fechaRep.isBefore(fechaInicio)) return;
                    if (fechaFin != null && fechaRep.isAfter(fechaFin)) return;
                }

                conteoReparaciones.put(marca, conteoReparaciones.getOrDefault(marca, 0) + 1);

                // 3er forEach: Suma el desgaste/costo de cada repuesto de esa orden
                if (rep.getDetalles() != null) {
                    rep.getDetalles().forEach(det -> {
                        double costoItem = det.getPrecioUnitario() * det.getCantidad();
                        sumaDepreciacion.put(marca, sumaDepreciacion.getOrDefault(marca, 0.0) + costoItem);
                    });
                }
            });
        });

        List<DepreciacionMarcaDTO> resultado = new ArrayList<>();
        conteoVehiculos.keySet().forEach(marca -> {
            int cantAutos = conteoVehiculos.getOrDefault(marca, 0);
            int cantReps = conteoReparaciones.getOrDefault(marca, 0);
            double umbralTotal = redondear(sumaUmbrales.getOrDefault(marca, 0.0));
            double costoDep = redondear(sumaDepreciacion.getOrDefault(marca, 0.0));
            double pctDep = (umbralTotal > 0) ? redondear((costoDep / umbralTotal) * 100.0) : 0.0;
            String estado = clasificarRentabilidad(pctDep);

            resultado.add(new DepreciacionMarcaDTO(
                    marca, cantAutos, cantReps, umbralTotal, costoDep, pctDep, estado
            ));
        });

        resultado.sort((a, b) -> Double.compare(b.getCostoDepreciacionAcumulado(), a.getCostoDepreciacionAcumulado()));
        return resultado;
    }
}