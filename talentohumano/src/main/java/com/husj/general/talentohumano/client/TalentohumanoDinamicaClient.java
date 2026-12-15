package com.husj.general.talentohumano.client;

public interface TalentohumanoDinamicaClient {

    int retirarUsuario(String documento);

    int activarUsuario(String documento);

    String buscarNombreUsuario(String documento);
}
