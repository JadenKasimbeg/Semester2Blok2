/**
 * Normalize names to avoid mismatches (e.g., trim spaces, replace curly quotes).
 * Useful for comparing contest names or province names.
 */

export function normalizeName(str) {
    return str?.trim().replace(/[’‘]/g, "'").replace(/"/g, '') ?? '';
}

/**
 * Extract unique years from a list of constituency vote entries.
 * Used for populating <YearSelector>.
 */

export function extractYearsFromList(list) {
    const yearSet = new Set();
    for (const item of list) {
        if (item.electionIdentifier) {
            yearSet.add(item.electionIdentifier.trim());
        }
    }
    return Array.from(yearSet);
}
