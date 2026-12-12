package com.tegufy.blackbox.virtualroot;

import android.os.Bundle;

/**
 * Host-owned Virtual Root execution bridge.
 *
 * The host app must implement this Binder interface in a non-exported service.
 * The guest-side library must never fall back to the device's real su binary.
 */
interface IVirtualRootService {
    /**
     * Execute a bounded, allowlisted argv request for the caller's registered guest session.
     *
     * Required request fields:
     * - protocol_version (int)
     * - request_id (long)
     * - session_token (String; opaque, host-issued)
     * - argv (String[])
     * - timeout_ms (long; host enforces its own upper bound)
     *
     * Result Bundle fields:
     * - status (String: OK, DENIED, UNSUPPORTED, TIMEOUT, INVALID_REQUEST, INTERNAL_ERROR)
     * - request_id (long)
     * - exit_code (int)
     * - stdout (String; bounded)
     * - stderr (String; bounded)
     */
    Bundle execute(in Bundle request);
}
