package com.sparepart.model;

/**
 * Abstract Class (Abstraction & Inheritance) sebagai induk dari User dan Pelanggan.
 * Menerapkan Encapsulation dengan atribut private dan getter/setter.
 */
public abstract class Person implements Validatable {

    private int id;
    private String nama;

    public Person() {
    }

    public Person(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    // Abstract method yang wajib di-override oleh subclass (Polymorphism)
    public abstract String getRoleInfo();
}
