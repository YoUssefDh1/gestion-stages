import { api } from '../../api.js';
import {
    banner, clear, el, empty, field, formToObject, loading, pageHeader,
    selectField, showFieldErrors
} from '../../dom.js';

const statuses = [
    { value: 'PLANNED', label: 'Planifié' },
    { value: 'IN_PROGRESS', label: 'En cours' },
    { value: 'COMPLETED', label: 'Terminé' },
    { value: 'CANCELLED', label: 'Annulé' }
];

export async function render(view, params = {}) {
    clear(view);
    view.append(loading());
    try {
        if (params.mode === 'new') return renderForm(view);
        if (params.mode === 'edit') return renderForm(view, params.id);
        if (params.mode === 'detail') return renderDetail(view, params.id);
        return renderList(view);
    } catch (error) {
        clear(view);
        view.append(pageHeader('Erreur'));
        view.append(banner(error.message, 'error'));
    }
}

async function renderList(view) {
    const internships = await api.get('/api/admin/internships');
    clear(view);
    view.append(pageHeader('Stages', 'Gestion des stages et du suivi'));
    view.append(el('div', { class: 'csr-toolbar' },
        el('a', { class: 'btn', href: '#/admin/internships/new', text: 'Créer un stage' })));
    const table = el('table');
    table.append(el('thead', {}, el('tr', {},
        el('th', { text: 'Sujet' }), el('th', { text: 'Entreprise' }),
        el('th', { text: 'Statut' }), el('th', { text: 'Période' }),
        el('th', { text: 'Actions' }))));
    const body = el('tbody');
    internships.forEach(internship => {
        body.append(el('tr', {},
            el('td', { text: internship.title }),
            el('td', { text: internship.companyName }),
            el('td', {}, el('span', { class: 'badge', text: internship.statusLabel })),
            el('td', { text: `${internship.startDate} → ${internship.endDate}` }),
            el('td', { class: 'actions' },
                el('a', { class: 'btn btn-secondary btn-sm', href: `#/admin/internships/${internship.id}`, text: 'Détail' }),
                el('a', { class: 'btn btn-secondary btn-sm', href: `#/admin/internships/${internship.id}/edit`, text: 'Modifier' }),
                el('button', {
                    class: 'btn btn-danger btn-sm', text: 'Supprimer',
                    on: {
                        click: async () => {
                            if (!window.confirm('Confirmer la suppression ?')) return;
                            try {
                                await api.delete(`/api/admin/internships/${internship.id}`);
                                await render(view);
                            } catch (error) {
                                view.prepend(banner(error.message, 'error'));
                            }
                        }
                    }
                }))));
    });
    table.append(body);
    if (internships.length === 0) view.append(empty('Aucun stage.'));
    else view.append(el('div', { class: 'table-wrap card' }, table));
}

async function renderForm(view, id) {
    const companies = await api.get('/api/admin/companies');
    let internship = null;
    let students = [];
    if (id) internship = await api.get(`/api/admin/internships/${id}`);
    else students = await api.get('/api/admin/students/without-internship');

    clear(view);
    view.append(pageHeader(id ? 'Modifier le stage' : 'Créer un stage'));
    const form = el('form', { class: 'card' });
    form.append(field('Sujet', 'title', { required: true, value: internship?.title ?? '' }));
    const description = el('div', { class: 'field' },
        el('label', { for: 'description', text: 'Description' }),
        el('textarea', { name: 'description', id: 'description', text: internship?.description ?? '' }),
        el('span', { class: 'field-error csr-form-error', dataset: { field: 'description' } }));
    form.append(description);
    form.append(field('Date de début', 'startDate', { type: 'date', required: true, value: internship?.startDate ?? '' }));
    form.append(field('Date de fin', 'endDate', { type: 'date', required: true, value: internship?.endDate ?? '' }));
    form.append(selectField('Statut', 'status', statuses, internship?.status ?? 'PLANNED'));
    form.append(selectField('Entreprise', 'companyId',
        [{ value: '', label: 'Choisir une entreprise' }, ...companies.map(company => ({
            value: company.id, label: company.name
        }))], internship?.company?.id));
    if (!id) {
        form.append(selectField('Étudiant', 'studentId',
            [{ value: '', label: 'Choisir un étudiant' }, ...students.map(student => ({
                value: student.id, label: student.fullName
            }))]));
    }
    form.append(el('div', { class: 'form-actions' },
        el('button', { class: 'btn', type: 'submit', text: 'Enregistrer' }),
        el('a', { class: 'btn btn-secondary', href: '#/admin/internships', text: 'Annuler' })));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            const payload = formToObject(form);
            payload.companyId = Number(payload.companyId);
            if (payload.studentId) payload.studentId = Number(payload.studentId);
            if (id) await api.put(`/api/admin/internships/${id}`, payload);
            else await api.post('/api/admin/internships', payload);
            window.location.hash = '#/admin/internships';
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    view.append(form);
}

async function renderDetail(view, id) {
    const internship = await api.get(`/api/admin/internships/${id}`);
    clear(view);
    view.append(pageHeader(internship.title, internship.company.name));
    const details = el('dl', { class: 'details card' },
        detail('Étudiant', internship.student.fullName),
        detail('Encadrant', internship.supervisor?.fullName || 'Non affecté'),
        detail('Période', `${internship.startDate} → ${internship.endDate}`),
        detail('Statut', internship.statusLabel),
        detail('Avancement validé', `${internship.validatedProgress}%`),
        detail('Dernier avancement déclaré', `${internship.latestDeclaredProgress}%`));
    view.append(details);
    view.append(followupSection('Étapes', internship.milestones,
        item => `${item.title} — ${item.statusLabel}`));
    view.append(followupSection('Réunions', internship.meetings,
        item => `${item.scheduledAt} — ${item.statusLabel}`));
    view.append(followupSection('Observations', internship.observations,
        item => `${item.typeLabel} — ${item.content}`));
    view.append(followupSection('Déclarations', internship.progressReports,
        item => `${item.declaredProgress}% — ${item.content}`));
    view.append(followupSection('Livrables', internship.deliverables,
        item => `${item.title} — ${item.url}`));
}

function detail(label, value) {
    return [el('dt', { text: label }), el('dd', { text: value })];
}

function followupSection(title, items, format) {
    const card = el('section', { class: 'card csr-section' },
        el('h2', { text: title }));
    if (items.length === 0) card.append(empty(`Aucun ${title.toLowerCase()}.`));
    else card.append(el('ul', { class: 'timeline' },
        items.map(item => el('li', { text: format(item) }))));
    return card;
}
