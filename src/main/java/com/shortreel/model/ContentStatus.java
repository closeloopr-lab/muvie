package com.shortreel.model;

/**
 * Publish-state for catalog content (Album, Episode). Added for the admin/
 * upload tool: content starts as DRAFT and is invisible to every
 * client-facing endpoint until an admin flips it to PUBLISHED. ARCHIVED is
 * a soft-removal state (also invisible to clients) rather than a hard
 * delete, so admin history/undo stays possible.
 */
public enum ContentStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED
}
