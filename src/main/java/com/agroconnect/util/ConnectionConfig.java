package com.agroconnect.util;

/**
 * Configuración central de conexión a MySQL.
 * Todos los componentes de la aplicación obtienen la conexión desde aquí.
 */
public interface ConnectionConfig {
    String HOST     = "127.0.0.1";
    String PORT     = "3306";
    String DATABASE = "agroconnect";
    String USER     = "root";
    String PASSWORD = "";

    /** URL JDBC completa lista para usar con DriverManager */
    String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
               + "?useSSL=false"
               + "&serverTimezone=UTC"
               + "&characterEncoding=UTF-8"
               + "&allowPublicKeyRetrieval=true"
               + "&useUnicode=true";
}
