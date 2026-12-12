# Virtual Root backend API

## Status

This is the Binder API contract for the host-side Virtual Root backend. It is not an implementation of the host service or the execution engine. The service must be supplied by the embedding host application (Kumbau).

## Module ownership

- Bcore provides the guest-side AIDL contract and client.
- The embedding app owns the service, session registry, per-app grants, and VirtualRootEngine.
- The service must be non-exported and bound explicitly by the host. Do not publish an exported implicit intent action.
- Do not add a dependency from Bcore back to the embedding app.

## Binder contract

AIDL: `com.tegufy.blackbox.virtualroot.IVirtualRootService`

The method accepts a Bundle with:
- `protocol_version`: integer, currently 1.
- `request_id`: unique long for correlation.
- `session_token`: opaque, host-issued session capability.
- `argv`: string array; never a shell script.
- `timeout_ms`: requested timeout, subject to a host-enforced maximum.

The response Bundle contains:
- `status`: `OK`, `DENIED`, `UNSUPPORTED`, `TIMEOUT`, `INVALID_REQUEST`, or `INTERNAL_ERROR`.
- `request_id`: echoed request identifier.
- `exit_code`: nonzero for every unsuccessful request.
- `stdout` and `stderr`: separate, bounded strings.

## Authorization requirements

The host service must validate every request:
1. Verify the Binder caller UID is the expected host UID.
2. Verify Binder caller PID belongs to a currently registered guest process.
3. Resolve guest package/profile from the server-side session record, never from caller-supplied fields.
4. Bind the session to a random capability and invalidate it on process death; PID reuse must not revive a session.
5. Check Virtual Root enabled state and the per-app grant on every request.
6. Reject unknown protocol versions, malformed IDs, empty argv, excessive argument counts/lengths, and oversized payloads.

The service must not trust a package name sent by the guest. A shared Android UID is not a security boundary against hostile code already running inside that UID; do not claim otherwise.

## Command policy

- Accept argv only. Never accept arbitrary shell text, shell interpreters, pipes, redirects, substitutions, or command chaining.
- Use an explicit command/argument allowlist in the host engine.
- Initial suggested limits: 4 KiB request, 256 characters per argument, 64 KiB combined output, and a 2-second deadline.
- Return explicit failure when the service is absent, dead, disabled, or unauthorized.
- Never execute the host device's `su`, and never fall back to `Runtime.exec("su")`, `ProcessBuilder("su")`, or a host shell.
- Never represent virtual success as kernel UID 0, real root, real SELinux changes, or real mount privileges.

## Process integration boundary

The AIDL method is synchronous and intended for bounded operations only. A future Process-compatible adapter must preserve stdin/stdout/stderr, wait/exit status, timeout, and destroy semantics. Long-running or interactive processes require a separate streaming protocol and must not be simulated by this bounded Bundle API.

## LSPlant hook prerequisites

The pinned LSPlant dependency is `org.lsposed:lsplant:6.4`. Before enabling Runtime.exec interception:
- Configure both `art_symbol_resolver` and `art_symbol_prefix_resolver` in `lsplant::InitInfo`; LSPlant's InitInfo requires both.
- Keep the resolver able to find the required libart symbols in the supported ELF symbol tables.
- Hook only the intended Runtime.exec overloads in the guest process.
- Preserve the LSPlant backup method for non-su commands.
- Route su requests only to the host Binder service and fail closed if it is unavailable.
- Do not enable the hook until the host service, session lifecycle, and Process adapter have tests.

## Current implementation gap

This repository currently has the AIDL contract only. The host service and VirtualRootEngine live in the embedding app and are not implemented by this Bcore module. Runtime.exec hook callbacks are also not installed yet. This document must not be read as a claim that virtual root execution is operational.
