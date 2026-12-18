import { api } from '../../api.js';
import { banner, clear, el, loading, pageHeader } from '../../dom.js';
import { internshipStatusLabel } from '../../labels.js';

export async function render(view) {
    clear(view);
    view.append(loading());
    try {
        const stats = await api.get('/api/admin/statistics');
        clear(view);
        view.append(pageHeader('Tableau de bord', 'Vue d’ensemble des stages'));
        const cards = [
            ['Étudiants', stats.totalStudents],
            ['Encadrants', stats.totalTeachers],
            ['Entreprises', stats.totalCompanies],
            ['Stages', stats.totalInternships],
            ['Sans encadrant', stats.studentsWithoutSupervisor],
            ['Sans stage', stats.studentsWithoutInternship]
        ];
        view.append(el('div', { class: 'grid grid-3' },
            cards.map(([label, value]) => el('div', { class: 'card stat' },
                el('div', { class: 'value', text: String(value) }),
                el('div', { class: 'label', text: label })))));
        view.append(el('div', { class: 'card' },
            el('h2', { text: 'Avancement validé moyen' }),
            el('div', { class: 'progress' },
                el('div', { class: 'track' },
                    el('span', { style: { width: `${stats.averageValidatedProgress}%` } })),
                el('span', { class: 'pct', text: `${Math.round(stats.averageValidatedProgress)}%` }))));
        const statusCard = el('div', { class: 'card' }, el('h2', { text: 'Stages par statut' }));
        Object.entries(stats.internshipsByStatus).forEach(([status, count]) => {
            statusCard.append(el('div', { class: 'bar-row' },
                el('span', { text: internshipStatusLabel(status) }),
                el('div', { class: 'bar' },
                    el('span', { style: { width: `${stats.totalInternships ? count * 100 / stats.totalInternships : 0}%` } })),
                el('span', { class: 'count', text: String(count) })));
        });
        view.append(statusCard);
    } catch (error) {
        clear(view);
        view.append(pageHeader('Erreur'));
        view.append(banner(error.message, 'error'));
    }
}
