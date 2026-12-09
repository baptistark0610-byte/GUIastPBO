package com.sparepart.model;

/**
 * Subclass dari Person (Inheritance) yang merepresentasikan akun login Admin / Petugas.
 */
public class User extends Person {

    private String username;
    private String password;
    private String role; // "ADMIN" atau "PETUGAS"

    public User() {
        super();
    }

    public User(int id, String username, String password, String namaLengkap, String role) {
        super(id, namaLengkap);
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String getRoleInfo() {
        return "Akun Sistem [" + role + "] - " + getNama() + " (@" + username + ")";
    }

    @Override
    public boolean isValid() {
        return getValidationMessage().isEmpty();
    }

    @Override
    public String getValidationMessage() {
        if (username == null || username.trim().isEmpty()) {
            return "Username tidak boleh kosong!";
        }
        if (username.trim().length() < 3) {
            return "Username minimal 3 karakter!";
        }
        if (password == null || password.trim().isEmpty()) {
            return "Password tidak boleh kosong!";
        }
        if (password.trim().length() < 4) {
            return "Password minimal 4 karakter!";
        }
        if (getNama() == null || getNama().trim().isEmpty()) {
            return "Nama lengkap tidak boleh kosong!";
        }
        if (role == null || (!role.equals("ADMIN") && !role.equals("PETUGAS"))) {
            return "Role harus ADMIN atau PETUGAS!";
        }
        return "";
    }
}
