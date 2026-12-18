// French labels for the enum codes the API sends (single source for every CSR view).

export const INTERNSHIP_STATUSES = [
    { value: 'PLANNED', label: 'Planifié' },
    { value: 'IN_PROGRESS', label: 'En cours' },
    { value: 'COMPLETED', label: 'Terminé' },
    { value: 'CANCELLED', label: 'Annulé' }
];

export function internshipStatusLabel(code) {
    return INTERNSHIP_STATUSES.find(status => status.value === code)?.label ?? code;
}
