package com.damianpadillaproyectoweb.core_flotas.dto;

public class DepreciacionMarcaDTO {
    private String marca;
    private int cantidadVehiculos;
    private int cantidadReparaciones;
    private double umbralTotalMarca;
    private double costoDepreciacionAcumulado;
    private double porcentajeDepreciacion;
    private String estadoMarca;

    public DepreciacionMarcaDTO(String marca, int cantidadVehiculos, int cantidadReparaciones,
                                double umbralTotalMarca, double costoDepreciacionAcumulado,
                                double porcentajeDepreciacion, String estadoMarca) {
        this.marca = marca;
        this.cantidadVehiculos = cantidadVehiculos;
        this.cantidadReparaciones = cantidadReparaciones;
        this.umbralTotalMarca = umbralTotalMarca;
        this.costoDepreciacionAcumulado = costoDepreciacionAcumulado;
        this.porcentajeDepreciacion = porcentajeDepreciacion;
        this.estadoMarca = estadoMarca;
    }

    public String getMarca() { return marca; }
    public int getCantidadVehiculos() { return cantidadVehiculos; }
    public int getCantidadReparaciones() { return cantidadReparaciones; }
    public double getUmbralTotalMarca() { return umbralTotalMarca; }
    public double getCostoDepreciacionAcumulado() { return costoDepreciacionAcumulado; }
    public double getPorcentajeDepreciacion() { return porcentajeDepreciacion; }
    public String getEstadoMarca() { return estadoMarca; }
}