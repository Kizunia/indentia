package com.indentia.backend.indent.service;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.repository.IndentRepository;

/**
 * The lock every write takes (domain rules: write order). {@code SELECT … FOR UPDATE} on the header, then:
 * not a Draft → {@code NOT_EDITABLE}; stale version → {@code VERSION_CONFLICT}. The status is checked first, so
 * a Submitted indent always says "cannot be changed", whatever token the client holds.
 */
@Component
public class IndentLock {

    private final EntityManager entityManager;
    private final IndentRepository indents;

    public IndentLock(EntityManager entityManager, IndentRepository indents) {
        this.entityManager = entityManager;
        this.indents = indents;
    }

    /**
     * Locks the indent and returns it freshly read (with its lines loaded lazily afterwards), so the checks see what
     * other transactions committed since {@code loaded} was read. {@code loaded} is detached and must no longer be
     * used. The row stays locked until the surrounding transaction ends.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Indent lockForWrite(Indent loaded, String versionToken) {
        Long id = loaded.getId();
        entityManager.detach(loaded);
        Indent indent = indents.findByIdForUpdate(id).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
        if (!indent.getStatus().isEditable()) {
            throw new AppException(ErrorCode.NOT_EDITABLE);
        }
        if (!VersionToken.matches(indent, versionToken)) {
            throw new AppException(ErrorCode.VERSION_CONFLICT);
        }
        return indent;
    }
}
