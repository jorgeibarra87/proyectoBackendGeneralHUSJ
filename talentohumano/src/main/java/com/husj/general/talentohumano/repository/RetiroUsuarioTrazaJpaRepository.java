package com.husj.general.talentohumano.repository;

import com.husj.general.talentohumano.model.entity.RetiroUsuarioTraza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RetiroUsuarioTrazaJpaRepository extends JpaRepository<RetiroUsuarioTraza, Long> {

    @Query("SELECT t FROM RetiroUsuarioTraza t WHERE t.oculto = false OR t.oculto IS NULL ORDER BY t.fechaRetiro DESC")
    List<RetiroUsuarioTraza> findVisibles();
}
