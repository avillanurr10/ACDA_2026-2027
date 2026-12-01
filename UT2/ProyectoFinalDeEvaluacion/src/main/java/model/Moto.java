package model;

import java.math.BigDecimal;

public class Moto {
    private int id;
    private String marca;
    private String modelo;
    private int cilindrada;
    private BigDecimal precio;
    private int stock;

    public Moto(int id, String marca, String modelo, int cilindrada, BigDecimal precio, int stock) {
        this.id = id;
        this.marca = marca;
        this.modelo = modelo;
        this.cilindrada = cilindrada;
        this.precio = precio;
        this.stock = stock;
    }

    public Moto(String marca, String modelo, int cilindrada, BigDecimal precio, int stock) {
        this(0, marca, modelo, cilindrada, precio, stock);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        this.cilindrada = cilindrada;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public String toString() {
        return "#%d | %s %s | %d cc | %s € | Stock: %d".formatted(id, marca, modelo, cilindrada, precio, stock);
    }
}
