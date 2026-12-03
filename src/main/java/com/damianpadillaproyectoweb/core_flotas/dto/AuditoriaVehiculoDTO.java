package com.damianpadillaproyectoweb.core_flotas.dto;

import java.util.List;

public class AuditoriaVehiculoDTO {

    private Integer vehiculoId;
    private String placa;
    private String modelo;
    private String institucionNombre;
    private String numeroPoliza;
    private String aseguradoraNombre;
    private Double umbralDepreciacion;
    private Double presupuestoAnual;
    private Double balancePresupuesto;
    private String hallazgoComparativo;
    private Double ahorroSeguros;
    private Double gastoNeto;
    private Double porcentajeRiesgo;
    private String estadoSugerido;
    private Integer totalReparaciones;
    private List<DetalleAuditoriaItemDTO> detalles;

    public AuditoriaVehiculoDTO(
            Integer vehiculoId,
            String placa,
            String modelo,
            String institucionNombre,
            String numeroPoliza,
            String aseguradoraNombre,
            Double umbralDepreciacion,
            Double presupuestoAnual,
            Double balancePresupuesto,
            String hallazgoComparativo,
            Double ahorroSeguros,
            Double gastoNeto,
            Double porcentajeRiesgo,
            String estadoSugerido,
            Integer totalReparaciones,
            List<DetalleAuditoriaItemDTO> detalles) {
        this.vehiculoId = vehiculoId;
        this.placa = placa;
        this.modelo = modelo;
        this.institucionNombre = institucionNombre;
        this.numeroPoliza = numeroPoliza;
        this.aseguradoraNombre = aseguradoraNombre;
        this.umbralDepreciacion = umbralDepreciacion;
        this.presupuestoAnual = presupuestoAnual;
        this.balancePresupuesto = balancePresupuesto;
        this.hallazgoComparativo = hallazgoComparativo;
        this.ahorroSeguros = ahorroSeguros;
        this.gastoNeto = gastoNeto;
        this.porcentajeRiesgo = porcentajeRiesgo;
        this.estadoSugerido = estadoSugerido;
        this.totalReparaciones = totalReparaciones;
        this.detalles = detalles;
    }

    public Integer getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(Integer vehiculoId) { this.vehiculoId = vehiculoId; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getInstitucionNombre() { return institucionNombre; }
    public void setInstitucionNombre(String institucionNombre) { this.institucionNombre = institucionNombre; }

    public String getNumeroPoliza() { return numeroPoliza; }
    public void setNumeroPoliza(String numeroPoliza) { this.numeroPoliza = numeroPoliza; }

    public String getAseguradoraNombre() { return aseguradoraNombre; }
    public void setAseguradoraNombre(String aseguradoraNombre) { this.aseguradoraNombre = aseguradoraNombre; }

    public Double getUmbralDepreciacion() { return umbralDepreciacion; }
    public void setUmbralDepreciacion(Double umbralDepreciacion) { this.umbralDepreciacion = umbralDepreciacion; }

    public Double getPresupuestoAnual() { return presupuestoAnual; }
    public void setPresupuestoAnual(Double presupuestoAnual) { this.presupuestoAnual = presupuestoAnual; }

    public Double getBalancePresupuesto() { return balancePresupuesto; }
    public void setBalancePresupuesto(Double balancePresupuesto) { this.balancePresupuesto = balancePresupuesto; }

    public String getHallazgoComparativo() { return hallazgoComparativo; }
    public void setHallazgoComparativo(String hallazgoComparativo) { this.hallazgoComparativo = hallazgoComparativo; }

    public Double getAhorroSeguros() { return ahorroSeguros; }
    public void setAhorroSeguros(Double ahorroSeguros) { this.ahorroSeguros = ahorroSeguros; }

    public Double getGastoNeto() { return gastoNeto; }
    public void setGastoNeto(Double gastoNeto) { this.gastoNeto = gastoNeto; }

    public Double getPorcentajeRiesgo() { return porcentajeRiesgo; }
    public void setPorcentajeRiesgo(Double porcentajeRiesgo) { this.porcentajeRiesgo = porcentajeRiesgo; }

    public String getEstadoSugerido() { return estadoSugerido; }
    public void setEstadoSugerido(String estadoSugerido) { this.estadoSugerido = estadoSugerido; }

    public Integer getTotalReparaciones() { return totalReparaciones; }
    public void setTotalReparaciones(Integer totalReparaciones) { this.totalReparaciones = totalReparaciones; }

    public List<DetalleAuditoriaItemDTO> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleAuditoriaItemDTO> detalles) { this.detalles = detalles; }
}