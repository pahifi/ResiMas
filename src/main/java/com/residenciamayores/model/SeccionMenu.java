package com.residenciamayores.model;

public enum SeccionMenu {

    RESIDENTES(
            "Residentes",
            "ResidentesView.fxml",
            """
M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5s-3 1.34-3 3 1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5C15 14.17 10.33 13 8 13zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z
"""

    ),

    HABITACIONES(
            "Habitaciones",
            "HabitacionesView.fxml",
            """
M21 10.5V7c0-1.1-.9-2-2-2H5C3.9 5 3 5.9 3 7v3.5c0 .83.67 1.5 1.5 1.5H5v-1h14v1h.5c.83 0 1.5-.67 1.5-1.5zM5 7h14v3H5V7zm16 6H3v6h2v-2h14v2h2v-6z
"""
    ),

    HISTORIALCLINICO(
            "Historial clínico",
            "HistorialClinicoView.fxml",
            """
M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zm1 7V3.5L18.5 9H15zM8 13h8v2H8v-2zm0 4h8v2H8v-2zm0-8h4v2H8V9z
"""
    ),

    MEDICACION(
            "Medicación",
            "MedicacionView.fxml",
            """
M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-2 11h-3v3h-4v-3H7v-4h3V7h4v3h3v4z
"""
    ),

    USUARIOS(
            "Usuarios",
            "UsuariosView.fxml",
            """
M15.5 12c2.21 0 4-1.79 4-4S17.71 4 15.5 4s-4 1.79-4 4 1.79 4 4 4zM4 18c0-2.67 5.33-4 8-4 .34 0 .7.02 1.08.06C12.39 14.86 12 15.9 12 17c0 .35.04.69.1 1H4zm16.23-1.73.77-.55-.77-.55.07-.94-.91-.3-.3-.91-.94.07-.55-.77-.55.77-.94-.07-.3.91-.91.3.07.94-.77.55.77.55-.07.94.91.3.3.91.94-.07.55.77.55-.77.94.07.3-.91.91-.3-.07-.94zM18 17c0-.55.45-1 1-1s1 .45 1 1-.45 1-1 1-1-.45-1-1z
"""
    ),

    FACTURACION(
            "Facturación",
            "FacturacionView.fxml",
            """
M19 2H5c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 6h12v2H6V6zm0 4h12v2H6v-2zm0 4h8v2H6v-2z
"""
    ),

    ESTADISTICAS(
            "Estadísticas",
            "EstadisticasView.fxml",
            """
M5 9h3v10H5V9zm5-4h3v14h-3V5zm5 7h3v7h-3v-7zm5-9h3v16h-3V3z
"""
    ),
    VACIA(
            "Vacia",
            "vacia.fxml",
            """
M5 9h3v10H5V9zm5-4h3v14h-3V5zm5 7h3v7h-3v-7zm5-9h3v16h-3V3z
"""
    );

    public final String texto;
    public final String fxml;
    public final String svg;

    SeccionMenu(String texto, String fxml, String svg) {
        this.texto = texto;
        this.fxml = fxml;
        this.svg = svg;
    }
}
