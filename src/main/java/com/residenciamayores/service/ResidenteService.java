package com.residenciamayores.service;

import com.residenciamayores.model.EstadoResidente;
import com.residenciamayores.model.Residente;
import com.residenciamayores.repository.ResidenteRepository;

import java.util.List;

public class ResidenteService {

    private final ResidenteRepository repository = new ResidenteRepository();

    public List<Residente> obtenerTodos() {
        return repository.findAll();
    }

    public List<Residente> filtrar(
            List<Residente> base,
            String texto,
            EstadoResidente estado,
            String habitacionSel
    ) {

        String textoNorm = texto == null ? "" : texto.toLowerCase().trim();

        return base.stream()
                .filter(r -> {

                    // TEXTO
                    boolean okTexto = textoNorm.isBlank()
                            || (r.getNombre() + " " + r.getApellidos() + " " + r.getDni())
                            .toLowerCase()
                            .contains(textoNorm);

                    // ESTADO
                    boolean okEstado = estado == null || r.getEstado() == estado;

                    // HABITACIÓN
                    boolean okHabitacion = true;
                    if (habitacionSel != null) {
                        if ("Sin habitación".equals(habitacionSel)) {
                            okHabitacion = r.getHabitacionActual() == null;
                        } else {
                            okHabitacion =
                                    r.getHabitacionActual() != null
                                            && habitacionSel.equals(
                                            String.valueOf(r.getHabitacionActual().getNumero())
                                    );
                        }
                    }

                    return okTexto && okEstado && okHabitacion;
                })
                .toList();
    }

}
