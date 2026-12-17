import { api } from '../../api.js';
import { banner, clear, el, empty, loading, pageHeader } from '../../dom.js';

export async function render(view) {
    clear(view);
    view.append(loading());
    try {
        const students = await api.get('/api/teacher/students');
        clear(view);
        view.append(pageHeader('Mes étudiants', 'Étudiants sous votre encadrement'));
        const table = el('table');
        table.append(el('thead', {}, el('tr', {},
            el('th', { text: 'Étudiant' }), el('th', { text: 'Programme' }),
            el('th', { text: 'Stage' }), el('th', { text: 'Statut' }),
            el('th', { text: 'Actions' }))));
        const body = el('tbody');
        students.forEach(student => {
            body.append(el('tr', {},
                el('td', { text: student.fullName }),
                el('td', { text: student.program || '' }),
                el('td', { text: student.internship?.title || 'Aucun stage' }),
                el('td', {},
                    student.internship
                        ? el('span', { class: 'badge', text: student.internship.statusLabel })
                        : el('span', { class: 'muted', text: '—' })),
                el('td', { class: 'actions' },
                    student.internship
                        ? el('a', {
                            class: 'btn btn-secondary btn-sm',
                            href: `#/teacher/internships/${student.internship.id}`,
                            text: 'Suivre'
                        })
                        : el('span', { class: 'muted', text: 'Non disponible' }))));
        });
        table.append(body);
        if (students.length === 0) view.append(empty('Aucun étudiant supervisé.'));
        else view.append(el('div', { class: 'table-wrap card' }, table));
    } catch (error) {
        clear(view);
        view.append(pageHeader('Erreur'));
        view.append(banner(error.message, 'error'));
    }
}
