export function normalizeName(str) {
    return str?.trim().replace(/[’‘]/g, "'").replace(/"/g, '') ?? '';
}
