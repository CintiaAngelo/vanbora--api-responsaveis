package com.vanbora.api.modules.school;

import com.vanbora.api.modules.school.dto.SchoolResponse;
import com.vanbora.api.modules.school.service.SchoolService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Catálogo de escolas: busca, acessível a qualquer usuário autenticado.
 * O cadastro de escolas (pelo transportador, via CEP) foi removido desta API —
 * é uma operação de gestão do transportador e vive apenas na
 * vanbora-transportador-api, que compartilha esta mesma tabela {@code schools}.
 */
@RestController
@RequestMapping("/api/schools")
public class SchoolController {

    private static final int MAX_SIZE = 50;

    private final SchoolService schoolService;

    public SchoolController(SchoolService schoolService) {
        this.schoolService = schoolService;
    }

    /** Busca paginada por nome (query opcional). */
    @GetMapping
    public Page<SchoolResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_SIZE);
        return schoolService.search(query, PageRequest.of(Math.max(page, 0), safeSize));
    }
}
