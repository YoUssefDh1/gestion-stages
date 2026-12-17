import { api, ApiError } from '../../api.js';
import {
    banner, clear, el, empty, field, formToObject, loading, pageHeader,
    showFieldErrors
} from '../../dom.js';

export async function renderCrud(view, config, params = {}) {
    clear(view);
    view.append(loading());
    try {
        if (params.mode === 'new') return renderForm(view, config);
        if (params.mode === 'edit') return renderForm(view, config, params.id);
        return renderList(view, config);
    } catch (error) {
        showError(view, error);
    }
}

async function renderList(view, config) {
    const rows = await api.get(config.apiPath);
    clear(view);
    view.append(pageHeader(config.title, config.subtitle));
    const toolbar = el('div', { class: 'csr-toolbar' },
        el('a', { class: 'btn', href: `#${config.basePath}/new`, text: config.createLabel }));
    view.append(toolbar);
    const table = el('table');
    table.append(el('thead', {}, el('tr', {},
        config.columns.map(column => el('th', { text: column.label })),
        el('th', { text: 'Actions' }))));
    const tbody = el('tbody');
    rows.forEach(row => {
        const cells = config.columns.map(column => el('td', {},
            column.render ? column.render(row) : String(row[column.key] ?? '')));
        cells.push(el('td', { class: 'actions' },
            el('a', { class: 'btn btn-secondary btn-sm', href: `#${config.basePath}/${row.id}/edit`, text: 'Modifier' }),
            el('button', {
                class: 'btn btn-danger btn-sm',
                text: 'Supprimer',
                on: {
                    click: async () => {
                        if (!window.confirm('Confirmer la suppression ?')) return;
                        try {
                            await api.delete(`${config.apiPath}/${row.id}`);
                            await renderCrud(view, config);
                        } catch (error) {
                            view.prepend(banner(error.message, 'error'));
                        }
                    }
                }
            })));
        tbody.append(el('tr', {}, cells));
    });
    table.append(tbody);
    if (rows.length === 0) view.append(empty(config.emptyMessage));
    else view.append(el('div', { class: 'table-wrap card' }, table));
}

async function renderForm(view, config, id) {
    let item = null;
    if (id) item = await api.get(`${config.apiPath}/${id}`);
    clear(view);
    view.append(pageHeader(id ? config.editTitle : config.createTitle));
    const form = el('form', { class: 'card' });
    config.fields.forEach(definition => {
        const input = field(definition.label, definition.name, {
            type: definition.type || 'text',
            required: definition.required,
            value: item?.[definition.name] ?? definition.value ?? ''
        });
        form.append(input);
    });
    form.append(el('div', { class: 'form-actions' },
        el('button', { class: 'btn', type: 'submit', text: 'Enregistrer' }),
        el('a', { class: 'btn btn-secondary', href: `#${config.basePath}`, text: 'Annuler' })));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const payload = formToObject(form);
        try {
            if (id) await api.put(`${config.apiPath}/${id}`, payload);
            else await api.post(config.apiPath, payload);
            window.location.hash = config.basePath;
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    view.append(form);
}

function showError(view, error) {
    clear(view);
    view.append(pageHeader('Erreur'));
    view.append(banner(error.message || 'Impossible de charger cette page.', 'error'));
}
