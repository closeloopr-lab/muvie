package com.shortreel.dto;

/**
 * Exact enum (name and ordering) found on the researched client's own
 * UnlockResult type: NO_NEED (already free/unlocked), LOCK (still locked,
 * payment/coins/VIP required), UNLOCK (just-now successfully unlocked by
 * this call).
 */
public enum UnlockResult {
    NO_NEED,
    LOCK,
    UNLOCK
}
