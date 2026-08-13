package com.vanbora.api.modules.school.service;

import com.vanbora.api.modules.school.dto.SchoolResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Catálogo global de escolas (visão do responsável). O cadastro de escolas
 * (por CEP) é uma operação de transportador e permanece apenas na
 * vanbora-transportador-api; aqui só existe a busca de leitura usada para o
 * responsável escolher a escola do dependente ao cadastrar/contratar.
 */
public interface SchoolService {

    /** Busca paginada por nome (query vazia = todas), ordenada por nome. */
    Page<SchoolResponse> search(String query, Pageable pageable);
}
