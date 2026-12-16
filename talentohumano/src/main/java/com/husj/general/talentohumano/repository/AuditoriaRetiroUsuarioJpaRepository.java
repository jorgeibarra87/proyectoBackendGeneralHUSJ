package com.husj.general.talentohumano.repository;

import com.husj.general.talentohumano.model.entity.AuditoriaRetiroUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuditoriaRetiroUsuarioJpaRepository extends JpaRepository<AuditoriaRetiroUsuario, Long> {

    @Query("SELECT a FROM AuditoriaRetiroUsuario a WHERE a.oculto = false OR a.oculto IS NULL ORDER BY a.fechaRegistro DESC")
    List<AuditoriaRetiroUsuario> findVisibles();
}
