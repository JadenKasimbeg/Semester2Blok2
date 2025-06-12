/**
 * Normalize names to avoid mismatches (e.g., trim spaces, replace curly quotes).
 * Useful for comparing contest names or province names.
 */

export function normalizeName(str) {
    return str?.trim().replace(/[’‘]/g, "'").replace(/"/g, '') ?? '';
}
