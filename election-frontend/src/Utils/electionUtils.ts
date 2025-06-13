/**
 * Normalize names to avoid mismatches (e.g., trim spaces, replace curly quotes).
 * Useful for comparing contest names or province names.
 *
 * @param str - The input string to normalize.
 * @returns A normalized string.
 */
export function normalizeName(str?: string): string {
    return str?.trim().replace(/[’‘]/g, "'").replace(/"/g, '') ?? '';
}

/**
 * Extract unique years from a list of constituency vote entries.
 * Used for populating <YearSelector>.
 *
 * @param list - Array of entries containing electionIdentifier fields.
 * @returns An array of unique year strings.
 */
export function extractYearsFromList(
    list: { electionIdentifier?: string }[]
): string[] {
    const yearSet = new Set<string>();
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
 *
 * @param list - Array of entries with election and contest info.
 * @param year - The year to filter contests by.
 * @returns An array of unique contest names.
 */
export function extractUniqueContestsByYear(
    list: {
        electionIdentifier?: string;
        candidateIdentifier?: number;
        contestName?: string;
    }[],
    year: string
): string[] {
    const seen = new Set<string>();
    return list
        .filter(
            (c) =>
                c.electionIdentifier === year &&
                c.candidateIdentifier === 0 &&
                !!c.contestName
        )
        .map((c) => normalizeName(c.contestName!))
        .filter((name) => {
            if (seen.has(name)) return false;
            seen.add(name);
            return true;
        });
}

/**
 * Group votes by party. Useful for merging duplicates in visualizations.
 *
 * @param list - List of entries with vote counts and party identifiers.
 * @returns Array of grouped vote totals by party.
 */
export function groupPartyVotes(
    list: {
        affiliationIdentifier: string;
        registeredName: string;
        validPartyVotes: number;
    }[]
): {
    registeredName: string;
    validPartyVotes: number;
    affiliationIdentifier: string;
}[] {
    const grouped: Record<
        string,
        {
            registeredName: string;
            validPartyVotes: number;
            affiliationIdentifier: string;
        }
    > = {};

    for (const item of list) {
        const key = item.affiliationIdentifier;
        if (!grouped[key]) {
            grouped[key] = {
                registeredName: item.registeredName,
                validPartyVotes: 0,
                affiliationIdentifier: item.affiliationIdentifier,
            };
        }
        grouped[key].validPartyVotes += item.validPartyVotes;
    }

    return Object.values(grouped);
}
