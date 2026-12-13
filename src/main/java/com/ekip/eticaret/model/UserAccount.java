package com.ekip.eticaret.model;

public record UserAccount(long id, String fullName, String email, String phone,
                          String address, String passwordHash, Role role,
                          boolean active, long authVersion) { }
