package com.husj.general.traslados.repository;

import com.husj.general.traslados.model.entity.TrasladoQuitado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrasladoQuitadoJpaRepository extends JpaRepository<TrasladoQuitado, String> {

    List<TrasladoQuitado> findAllByOrderByFechaQuitadoDesc();
}
