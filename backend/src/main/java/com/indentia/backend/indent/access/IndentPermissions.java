package com.indentia.backend.indent.access;

/**
 * The per-indent flags the UI uses to show or hide buttons. The server still checks every action itself.
 * Edit, submit and delete additionally require the indent to be a Draft.
 */
public record IndentPermissions(boolean canEdit, boolean canSubmit, boolean canDelete, boolean canPrint) {}
