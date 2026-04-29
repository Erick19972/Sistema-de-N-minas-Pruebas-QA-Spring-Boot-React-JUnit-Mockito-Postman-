package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import java.util.List;

public class Campo {

    private String nombre;
    private String tipo;
    private String valor;
    List<Atributo> atributos;

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return this.tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getValor() {
        return this.valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public List<Atributo> getAtributos() {
        return this.atributos;
    }

    public void setAtributos(List<Atributo> atributos) {
        this.atributos = atributos;
    }

    public String toString() {
        return "Campo{nombre='" + this.nombre + '\'' + ", tipo='" + this.tipo + '\'' + ", valor='" + this.valor + '\'' + ", atributos=" + this.atributos + '}';
    }
}
