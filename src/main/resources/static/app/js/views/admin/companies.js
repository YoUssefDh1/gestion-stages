import { renderCrud } from './crud.js';

export function render(view, params) {
    return renderCrud(view, {
        title: 'Entreprises',
        subtitle: 'Répertoire des organismes d’accueil',
        createTitle: 'Nouvelle entreprise',
        editTitle: 'Modifier l’entreprise',
        createLabel: 'Ajouter une entreprise',
        emptyMessage: 'Aucune entreprise.',
        basePath: '/admin/companies',
        apiPath: '/api/admin/companies',
        columns: [
            { label: 'Nom', key: 'name' },
            { label: 'Secteur', key: 'sector' },
            { label: 'Ville', key: 'city' },
            { label: 'Contact', key: 'contactName' }
        ],
        fields: [
            { name: 'name', label: 'Nom', required: true },
            { name: 'sector', label: 'Secteur' },
            { name: 'address', label: 'Adresse' },
            { name: 'city', label: 'Ville' },
            { name: 'contactName', label: 'Nom du contact' },
            { name: 'contactEmail', label: 'Email du contact', type: 'email' },
            { name: 'contactPhone', label: 'Téléphone' }
        ]
    }, params);
}
