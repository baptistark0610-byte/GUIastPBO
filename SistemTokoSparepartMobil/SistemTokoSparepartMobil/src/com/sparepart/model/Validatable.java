package com.sparepart.model;

/**
 * Interface (Abstraction) untuk kontrak validasi input pada entitas model.
 */
public interface Validatable {
    boolean isValid();
    String getValidationMessage();
}
