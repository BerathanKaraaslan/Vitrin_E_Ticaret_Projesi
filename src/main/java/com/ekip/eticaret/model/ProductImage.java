package com.ekip.eticaret.model;

/** Fotoğrafın kendisi veritabanında saklanır; dosya sistemi yoluna ihtiyaç yoktur. */
public record ProductImage(String contentType, String fileName, byte[] data, int width, int height) { }
