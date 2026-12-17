import { api } from '../../api.js';
import {
    banner, clear, el, empty, field, formToObject, loading, pageHeader,
    selectField, showFieldErrors
} from '../../dom.js';

export async function render(view, params) {
    clear(view);
    view.append(loading());
    try {
        const internship = await api.get(`/api/teacher/internships/${params.id}`);
        clear(view);
        view.append(pageHeader(internship.title, internship.company.name));
        view.append(el('dl', { class: 'details card' },
            detail('Étudiant', internship.student.fullName),
            detail('Période', `${internship.startDate} → ${internship.endDate}`),
            detail('Statut', internship.statusLabel),
            detail('Avancement validé', `${internship.validatedProgress}%`),
            detail('Dernier avancement déclaré', `${internship.latestDeclaredProgress}%`)));
        view.append(milestones(view, params.id, internship.milestones));
        view.append(meetings(view, params.id, internship.meetings));
        view.append(observations(view, params.id, internship.observations));
        view.append(reports(internship.progressReports));
        view.append(deliverables(internship.deliverables));
    } catch (error) {
        clear(view);
        view.append(pageHeader('Erreur'));
        view.append(banner(error.message, 'error'));
    }
}

function milestones(view, internshipId, items) {
    const card = el('section', { class: 'card csr-section' },
        el('h2', { text: 'Étapes' }),
        milestoneForm(view, internshipId));
    const list = el('ul', { class: 'timeline' });
    items.forEach(item => {
        const actions = el('div', { class: 'csr-actions' });
        if (item.status === 'PENDING') {
            actions.append(reviewForm(view, internshipId, item.id, 'validate', 'Valider'));
            actions.append(reviewForm(view, internshipId, item.id, 'reject', 'Rejeter'));
        }
        actions.append(deleteButton(view, internshipId, 'milestones', item.id));
        list.append(el('li', {},
            el('div', { class: 'meta' },
                el('strong', { text: item.title }),
                el('span', { class: 'badge', text: item.statusLabel })),
            el('div', { class: 'body', text: item.description || '' }),
            item.feedback ? el('p', { class: 'muted', text: `Retour : ${item.feedback}` }) : null,
            actions));
    });
    if (items.length === 0) card.append(empty('Aucune étape.'));
    else card.append(list);
    return card;
}

function milestoneForm(view, internshipId) {
    const form = el('form', { class: 'csr-inline-form' });
    form.append(field('Titre', 'title', { required: true }));
    form.append(field('Échéance', 'dueDate', { type: 'date' }));
    form.append(textareaField('Description', 'description'));
    form.append(el('div', { class: 'form-actions' },
        el('button', { class: 'btn', type: 'submit', text: 'Ajouter' })));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await api.post(`/api/teacher/internships/${internshipId}/milestones`, formToObject(form));
            await render(view, { id: internshipId });
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    return form;
}

function reviewForm(view, internshipId, milestoneId, action, label) {
    const form = el('form', { class: 'csr-inline-form' });
    form.append(field('Retour', 'feedback', { value: '' }));
    form.append(el('button', {
        class: action === 'validate' ? 'btn btn-success btn-sm' : 'btn btn-danger btn-sm',
        type: 'submit', text: label
    }));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await api.post(
                `/api/teacher/internships/${internshipId}/milestones/${milestoneId}/${action}`,
                formToObject(form));
            await render(view, { id: internshipId });
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    return form;
}

function meetings(view, internshipId, items) {
    const card = el('section', { class: 'card csr-section' },
        el('h2', { text: 'Réunions' }),
        meetingForm(view, internshipId));
    const list = el('ul', { class: 'timeline' });
    items.forEach(item => {
        const actions = el('div', { class: 'csr-actions' });
        if (item.status === 'PLANNED') {
            actions.append(completeForm(view, internshipId, item.id));
            actions.append(el('button', {
                class: 'btn btn-danger btn-sm', text: 'Annuler',
                on: {
                    click: async () => {
                        try {
                            await api.post(`/api/teacher/internships/${internshipId}/meetings/${item.id}/cancel`);
                            await render(view, { id: internshipId });
                        } catch (error) {
                            view.prepend(banner(error.message, 'error'));
                        }
                    }
                }
            }));
        }
        list.append(el('li', {},
            el('div', { class: 'meta' },
                el('strong', { text: item.scheduledAt }),
                el('span', { class: 'badge', text: item.statusLabel })),
            el('div', { class: 'body', text: item.agenda || '' }),
            item.summary ? el('p', { class: 'muted', text: `Compte rendu : ${item.summary}` }) : null,
            actions));
    });
    if (items.length === 0) card.append(empty('Aucune réunion.'));
    else card.append(list);
    return card;
}

function meetingForm(view, internshipId) {
    const form = el('form', { class: 'csr-inline-form' });
    form.append(field('Date et heure', 'scheduledAt', { type: 'datetime-local', required: true }));
    form.append(field('Lieu', 'location'));
    form.append(textareaField('Ordre du jour', 'agenda'));
    form.append(el('button', { class: 'btn', type: 'submit', text: 'Planifier' }));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await api.post(`/api/teacher/internships/${internshipId}/meetings`, formToObject(form));
            await render(view, { id: internshipId });
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    return form;
}

function completeForm(view, internshipId, meetingId) {
    const form = el('form', { class: 'csr-inline-form' });
    form.append(textareaField('Compte rendu', 'summary'));
    form.append(el('button', { class: 'btn btn-success btn-sm', type: 'submit', text: 'Terminer' }));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await api.post(
                `/api/teacher/internships/${internshipId}/meetings/${meetingId}/complete`,
                formToObject(form));
            await render(view, { id: internshipId });
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    return form;
}

function observations(view, internshipId, items) {
    const card = el('section', { class: 'card csr-section' },
        el('h2', { text: 'Observations' }),
        observationForm(view, internshipId));
    const list = el('ul', { class: 'timeline' });
    items.forEach(item => {
        list.append(el('li', {},
            el('div', { class: 'meta' },
                el('strong', { text: item.typeLabel }),
                el('span', { text: item.createdAt })),
            el('div', { class: 'body', text: item.content }),
            deleteButton(view, internshipId, 'observations', item.id)));
    });
    if (items.length === 0) card.append(empty('Aucune observation.'));
    else card.append(list);
    return card;
}

function observationForm(view, internshipId) {
    const form = el('form', { class: 'csr-inline-form' });
    form.append(selectField('Type', 'type', [
        { value: 'OBSERVATION', label: 'Observation' },
        { value: 'RECOMMENDATION', label: 'Recommandation' }
    ], 'OBSERVATION'));
    form.append(textareaField('Contenu', 'content'));
    form.append(el('button', { class: 'btn', type: 'submit', text: 'Ajouter' }));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await api.post(`/api/teacher/internships/${internshipId}/observations`, formToObject(form));
            await render(view, { id: internshipId });
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    return form;
}

function reports(items) {
    const card = el('section', { class: 'card csr-section' }, el('h2', { text: 'Déclarations d’avancement' }));
    if (items.length === 0) card.append(empty('Aucune déclaration.'));
    else card.append(el('ul', { class: 'timeline' },
        items.map(item => el('li', {},
            el('div', { class: 'meta' },
                el('strong', { text: `${item.declaredProgress}%` }),
                el('span', { text: item.createdAt })),
            el('div', { class: 'body', text: item.content })))));
    return card;
}

function deliverables(items) {
    const card = el('section', { class: 'card csr-section' }, el('h2', { text: 'Livrables' }));
    if (items.length === 0) card.append(empty('Aucun livrable.'));
    else card.append(el('ul', { class: 'timeline' },
        items.map(item => el('li', {},
            el('strong', { text: item.title }),
            el('a', { href: item.url, target: '_blank', rel: 'noopener', text: item.url }),
            item.description ? el('p', { class: 'muted', text: item.description }) : null))));
    return card;
}

function deleteButton(view, internshipId, resource, id) {
    return el('button', {
        class: 'btn btn-danger btn-sm', text: 'Supprimer',
        on: {
            click: async () => {
                if (!window.confirm('Confirmer la suppression ?')) return;
                try {
                    await api.delete(`/api/teacher/internships/${internshipId}/${resource}/${id}`);
                    await render(view, { id: internshipId });
                } catch (error) {
                    view.prepend(banner(error.message, 'error'));
                }
            }
        }
    });
}

function textareaField(label, name) {
    return el('div', { class: 'field' },
        el('label', { for: name, text: label }),
        el('textarea', { name, id: name }),
        el('span', { class: 'field-error csr-form-error', dataset: { field: name } }));
}

function detail(label, value) {
    return [el('dt', { text: label }), el('dd', { text: value })];
}
