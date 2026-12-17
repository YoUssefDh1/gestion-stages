import { renderCrud } from './crud.js';

export function render(view, params) {
    return renderCrud(view, {
        title: 'Enseignants',
        subtitle: 'Gestion des comptes enseignants',
        createTitle: 'Nouvel enseignant',
        editTitle: 'Modifier l’enseignant',
        createLabel: 'Ajouter un enseignant',
        emptyMessage: 'Aucun enseignant.',
        basePath: '/admin/teachers',
        apiPath: '/api/admin/teachers',
        columns: [
            { label: 'Nom', key: 'fullName' },
            { label: 'Email', key: 'email' },
            { label: 'Département', key: 'department' }
        ],
        fields: [
            { name: 'firstName', label: 'Prénom', required: true },
            { name: 'lastName', label: 'Nom', required: true },
            { name: 'email', label: 'Email', type: 'email', required: true },
            { name: 'department', label: 'Département' }
        ]
    }, params);
}
