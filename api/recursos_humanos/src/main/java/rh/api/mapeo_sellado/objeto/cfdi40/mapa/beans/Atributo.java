package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

public class Atributo {

    private String nombre;
    private String tipo;
    private String valor;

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
    }

    public String toString() {
        return "Atributo :: {nombre='" + this.nombre + '\'' + ", tipo='" + this.tipo + '\'' + ", valor='" + this.valor + '\'' + '}';
    }
}
