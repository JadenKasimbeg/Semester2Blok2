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

/**
 * Extract unique contests (e.g., Kieskringen) for a given year.
 * Returns normalized names to ensure consistency with later comparisons.
 */

export function extractUniqueContestsByYear(list, year) {
    const seen = new Set();
    return list
        .filter(c =>
            c.electionIdentifier === year &&
            c.candidateIdentifier === 0 &&
            !!c.contestName
        )
        .map(c => normalizeName(c.contestName))
        .filter(name => {
            if (seen.has(name)) return false;
            seen.add(name);
            return true;
        });
}

/**
 * Group votes by party. Useful for merging duplicates in visualizations.
 * Returns an array of objects like:
 * { registeredName: 'Party A', validPartyVotes: 1234 }
 */
export function groupPartyVotes(list) {
    const grouped = {};

    for (const item of list) {
        const key = item.affiliationIdentifier;
        if (!grouped[key]) {
            grouped[key] = {
                registeredName: item.registeredName,
                validPartyVotes: 0,
                affiliationIdentifier: item.affiliationIdentifier
            };
        }
        grouped[key].validPartyVotes += item.validPartyVotes;
    }

    return Object.values(grouped);
}

