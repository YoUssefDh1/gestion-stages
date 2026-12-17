import { api } from '../../api.js';
import {
    banner, clear, el, empty, field, formToObject, loading, pageHeader,
    selectField, showFieldErrors
} from '../../dom.js';

export async function render(view, params = {}) {
    clear(view);
    view.append(loading());
    try {
        if (params.mode === 'new') return renderForm(view);
        if (params.mode === 'edit') return renderForm(view, params.id);
        if (params.mode === 'supervisor') return renderSupervisor(view, params.id);
        return renderList(view);
    } catch (error) {
        clear(view);
        view.append(pageHeader('Erreur'));
        view.append(banner(error.message, 'error'));
    }
}

async function renderList(view) {
    const students = await api.get('/api/admin/students');
    clear(view);
    view.append(pageHeader('Étudiants', 'Gestion des étudiants et de leur encadrant'));
    view.append(el('div', { class: 'csr-toolbar' },
        el('a', { class: 'btn', href: '#/admin/students/new', text: 'Ajouter un étudiant' })));
    const table = el('table');
    table.append(el('thead', {}, el('tr', {},
        el('th', { text: 'Nom' }), el('th', { text: 'Email' }),
        el('th', { text: 'Matricule' }), el('th', { text: 'Encadrant' }),
        el('th', { text: 'Actions' }))));
    const body = el('tbody');
    students.forEach(student => {
        body.append(el('tr', {},
            el('td', { text: student.fullName }),
            el('td', { text: student.email }),
            el('td', { text: student.studentNumber }),
            el('td', { text: student.supervisor?.fullName || 'Non affecté' }),
            el('td', { class: 'actions' },
                el('a', { class: 'btn btn-secondary btn-sm', href: `#/admin/students/${student.id}/edit`, text: 'Modifier' }),
                el('a', { class: 'btn btn-secondary btn-sm', href: `#/admin/students/${student.id}/supervisor`, text: 'Encadrant' }),
                el('button', {
                    class: 'btn btn-danger btn-sm', text: 'Supprimer',
                    on: {
                        click: async () => {
                            if (!window.confirm('Confirmer la suppression ?')) return;
                            try {
                                await api.delete(`/api/admin/students/${student.id}`);
                                await render(view);
                            } catch (error) {
                                view.prepend(banner(error.message, 'error'));
                            }
                        }
                    }
                }))));
    });
    table.append(body);
    if (students.length === 0) view.append(empty('Aucun étudiant.'));
    else view.append(el('div', { class: 'table-wrap card' }, table));
}

async function renderForm(view, id) {
    let student = null;
    if (id) student = await api.get(`/api/admin/students/${id}`);
    clear(view);
    view.append(pageHeader(id ? 'Modifier l’étudiant' : 'Nouvel étudiant'));
    const form = el('form', { class: 'card' });
    [
        ['Prénom', 'firstName', 'text', true],
        ['Nom', 'lastName', 'text', true],
        ['Email', 'email', 'email', true],
        ['Matricule', 'studentNumber', 'text', true],
        ['Programme', 'program', 'text', false]
    ].forEach(([label, name, type, required]) => {
        form.append(field(label, name, {
            type, required, value: student?.[name] ?? ''
        }));
    });
    form.append(el('div', { class: 'form-actions' },
        el('button', { class: 'btn', type: 'submit', text: 'Enregistrer' }),
        el('a', { class: 'btn btn-secondary', href: '#/admin/students', text: 'Annuler' })));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            const payload = formToObject(form);
            if (id) await api.put(`/api/admin/students/${id}`, payload);
            else await api.post('/api/admin/students', payload);
            window.location.hash = '#/admin/students';
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    view.append(form);
}

async function renderSupervisor(view, id) {
    const [student, teachers] = await Promise.all([
        api.get(`/api/admin/students/${id}`),
        api.get('/api/admin/teachers')
    ]);
    clear(view);
    view.append(pageHeader('Affecter un encadrant', student.fullName));
    const form = el('form', { class: 'card' });
    form.append(selectField('Encadrant', 'teacherId',
        [{ value: '', label: 'Choisir un enseignant' }, ...teachers.map(teacher => ({
            value: teacher.id, label: teacher.fullName
        }))], student.supervisor?.id));
    form.append(el('div', { class: 'form-actions' },
        el('button', { class: 'btn', type: 'submit', text: 'Affecter' }),
        el('a', { class: 'btn btn-secondary', href: '#/admin/students', text: 'Retour' })));
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            const payload = formToObject(form);
            payload.teacherId = Number(payload.teacherId);
            await api.put(`/api/admin/students/${id}/supervisor`, payload);
            window.location.hash = '#/admin/students';
        } catch (error) {
            showFieldErrors(form, error.fieldErrors);
            form.prepend(banner(error.message, 'error'));
        }
    });
    view.append(form);
    if (student.supervisor) {
        view.append(el('div', { class: 'card' },
            el('button', {
                class: 'btn btn-danger', text: 'Retirer l’encadrant actuel',
                on: {
                    click: async () => {
                        try {
                            await api.delete(`/api/admin/students/${id}/supervisor`);
                            window.location.hash = '#/admin/students';
                        } catch (error) {
                            view.prepend(banner(error.message, 'error'));
                        }
                    }
                }
            })));
    }
}
