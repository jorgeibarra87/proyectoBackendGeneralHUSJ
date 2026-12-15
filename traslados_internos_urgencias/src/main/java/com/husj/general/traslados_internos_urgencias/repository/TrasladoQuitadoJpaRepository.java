package com.husj.general.traslados_internos_urgencias.repository;

import com.husj.general.traslados_internos_urgencias.model.entity.TrasladoQuitado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrasladoQuitadoJpaRepository extends JpaRepository<TrasladoQuitado, String> {

    List<TrasladoQuitado> findAllByOrderByFechaQuitadoDesc();
}
