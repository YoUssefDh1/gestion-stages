import { api } from '../../api.js';
import {
    banner, clear, el, empty, field, formToObject, loading, pageHeader,
    showFieldErrors
} from '../../dom.js';

export async function render(view) {
    clear(view);
    view.append(loading());
    try {
        const [internship, reports, deliverables] = await Promise.all([
            api.get('/api/student/internship'),
            api.get('/api/student/progress-reports'),
            api.get('/api/student/deliverables')
        ]);
        clear(view);
        view.append(pageHeader(internship.title, internship.company.name));
        view.append(el('dl', { class: 'details card' },
            detail('Période', `${internship.startDate} → ${internship.endDate}`),
            detail('Encadrant', internship.supervisor?.fullName || 'Non affecté'),
            detail('Statut', internship.statusLabel),
            detail('Avancement validé', `${internship.validatedProgress}%`),
            detail('Dernier avancement déclaré', `${internship.latestDeclaredProgress}%`)));
        view.append(listSection('Étapes', internship.milestones,
            item => `${item.title} — ${item.statusLabel}`));
        view.append(listSection('Réunions', internship.meetings,
            item => `${item.scheduledAt} — ${item.statusLabel}`));
        view.append(listSection('Observations de l’encadrant', internship.observations,
            item => `${item.typeLabel} — ${item.content}`));
        view.append(progressSection(view, reports));
        view.append(deliverableSection(view, deliverables));
    } catch (error) {
        clear(view);
        view.append(pageHeader('Erreur'));
        view.append(banner(error.message, 'error'));
    }
}

function progressSection(view, reports) {
    const card = el('section', { class: 'card csr-section' },
        el('h2', { text: 'Déclarer mon avancement' }),
        progressForm(view));
    if (reports.length === 0) card.append(empty('Aucune déclaration.'));
    else card.append(el('ul', { class: 'timeline' },
        reports.map(report => el('li', {},
            el('div', { class: 'meta' },
                el('strong', { text: `${report.declaredProgress}%` }),
                el('span', { text: report.createdAt })),
            el('div', { class: 'body', text: report.content })))));
    return card;
}

function progressForm(view) {
    const form = el('form', { class: 'csr-inline-form' });
    form.append(textareaField('Travail réalisé', 'content'));
    form.append(field('Avancement (%)', 'declaredProgress', {
        type: 'number', required: true, min: 0, max: 100
    }));
    form.append(el('button', { class: 'btn', type: 'submit', text: 'Déclarer' }));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await api.post('/api/student/progress-reports', formToObject(form));
            await render(view);
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    return form;
}

function deliverableSection(view, items) {
    const card = el('section', { class: 'card csr-section' },
        el('h2', { text: 'Mes livrables' }),
        deliverableForm(view));
    const list = el('ul', { class: 'timeline' });
    items.forEach(item => {
        list.append(el('li', {},
            el('strong', { text: item.title }),
            el('a', { href: item.url, target: '_blank', rel: 'noopener', text: item.url }),
            item.description ? el('p', { class: 'muted', text: item.description }) : null,
            el('button', {
                class: 'btn btn-danger btn-sm', text: 'Supprimer',
                on: {
                    click: async () => {
                        if (!window.confirm('Confirmer la suppression ?')) return;
                        try {
                            await api.delete(`/api/student/deliverables/${item.id}`);
                            await render(view);
                        } catch (error) {
                            view.prepend(banner(error.message, 'error'));
                        }
                    }
                }
            })));
    });
    if (items.length === 0) card.append(empty('Aucun livrable.'));
    else card.append(list);
    return card;
}

function deliverableForm(view) {
    const form = el('form', { class: 'csr-inline-form' });
    form.append(field('Titre', 'title', { required: true }));
    form.append(field('Lien', 'url', { type: 'url', required: true }));
    form.append(textareaField('Description', 'description'));
    form.append(el('button', { class: 'btn', type: 'submit', text: 'Déposer' }));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await api.post('/api/student/deliverables', formToObject(form));
            await render(view);
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    return form;
}

function listSection(title, items, format) {
    const card = el('section', { class: 'card csr-section' }, el('h2', { text: title }));
    if (items.length === 0) card.append(empty(`Aucun ${title.toLowerCase()}.`));
    else card.append(el('ul', { class: 'timeline' },
        items.map(item => el('li', { text: format(item) }))));
    return card;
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
