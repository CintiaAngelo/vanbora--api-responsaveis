package com.vanbora.api.modules.school.service;

import com.vanbora.api.modules.school.domain.School;
import com.vanbora.api.modules.school.dto.SchoolResponse;
import com.vanbora.api.modules.school.repository.SchoolRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/** Implementação do catálogo de escolas (somente leitura, ver {@link SchoolService}). */
@Service
public class SchoolServiceImpl implements SchoolService {

    private final SchoolRepository schoolRepository;

    public SchoolServiceImpl(SchoolRepository schoolRepository) {
        this.schoolRepository = schoolRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SchoolResponse> search(String query, Pageable pageable) {
        Page<School> page = StringUtils.hasText(query)
                ? schoolRepository.findByNameContainingIgnoreCaseOrderByNameAsc(query.trim(), pageable)
                : schoolRepository.findAllByOrderByNameAsc(pageable);
        return page.map(SchoolResponse::from);
    }
}
