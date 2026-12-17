import { api, configureAuth } from './api.js';
import { banner, clear, el } from './dom.js';
import { startRouter } from './router.js';
import { render as renderDashboard } from './views/admin/dashboard.js';
import { render as renderStudents } from './views/admin/students.js';
import { render as renderTeachers } from './views/admin/teachers.js';
import { render as renderCompanies } from './views/admin/companies.js';
import { render as renderInternships } from './views/admin/internships.js';
import { render as renderTeacherStudents } from './views/teacher/students.js';
import { render as renderTeacherInternship } from './views/teacher/internship.js';
import { render as renderStudentInternship } from './views/student/internship.js';

const view = document.getElementById('view');
const header = document.getElementById('header');

async function start() {
    try {
        const auth = await api.get('/api/auth/me');
        configureAuth(auth);
        buildNavbar(auth);
        startRouter(routes(auth.role));
    } catch (error) {
        clear(view);
        view.append(banner(error.message, 'error'));
    }
}

function buildNavbar(auth) {
    clear(header);
    header.append(el('a', { class: 'brand', href: '#', text: 'Gestion des stages' }));
    const nav = el('nav');
    const links = auth.role === 'ADMIN'
        ? [
            ['Tableau de bord', '#/admin'],
            ['Étudiants', '#/admin/students'],
            ['Enseignants', '#/admin/teachers'],
            ['Entreprises', '#/admin/companies'],
            ['Stages', '#/admin/internships']
        ]
        : auth.role === 'TEACHER'
            ? [['Mes étudiants', '#/teacher/students']]
            : [['Mon stage', '#/student/internship']];
    links.forEach(([label, href]) => nav.append(el('a', { href, text: label })));
    nav.append(el('a', { href: '/', text: 'Version SSR' }));
    header.append(nav);
    const user = el('div', { class: 'user' },
        el('span', { text: auth.displayName }),
        el('button', {
            type: 'button',
            text: 'Déconnexion',
            on: {
                click: async () => {
                    try {
                        await api.logout();
                    } catch (error) {
                        window.location.assign('/login?logout');
                    }
                }
            }
        }));
    header.append(user);
}

function routes(role) {
    const common = [
        {
            path: '/admin',
            render: () => renderDashboard(view)
        },
        {
            path: '/admin/students',
            render: () => renderStudents(view)
        },
        {
            path: '/admin/students/new',
            render: () => renderStudents(view, { mode: 'new' })
        },
        {
            path: '/admin/students/:id/edit',
            render: params => renderStudents(view, { mode: 'edit', id: params.id })
        },
        {
            path: '/admin/students/:id/supervisor',
            render: params => renderStudents(view, { mode: 'supervisor', id: params.id })
        },
        {
            path: '/admin/teachers',
            render: () => renderTeachers(view)
        },
        {
            path: '/admin/teachers/new',
            render: () => renderTeachers(view, { mode: 'new' })
        },
        {
            path: '/admin/teachers/:id/edit',
            render: params => renderTeachers(view, { mode: 'edit', id: params.id })
        },
        {
            path: '/admin/companies',
            render: () => renderCompanies(view)
        },
        {
            path: '/admin/companies/new',
            render: () => renderCompanies(view, { mode: 'new' })
        },
        {
            path: '/admin/companies/:id/edit',
            render: params => renderCompanies(view, { mode: 'edit', id: params.id })
        },
        {
            path: '/admin/internships',
            render: () => renderInternships(view)
        },
        {
            path: '/admin/internships/new',
            render: () => renderInternships(view, { mode: 'new' })
        },
        {
            path: '/admin/internships/:id/edit',
            render: params => renderInternships(view, { mode: 'edit', id: params.id })
        },
        {
            path: '/admin/internships/:id',
            render: params => renderInternships(view, { mode: 'detail', id: params.id })
        },
        {
            path: '/teacher/students',
            render: () => renderTeacherStudents(view)
        },
        {
            path: '/teacher/internships/:id',
            render: params => renderTeacherInternship(view, { id: params.id })
        },
        {
            path: '/student/internship',
            render: () => renderStudentInternship(view)
        }
    ];
    const defaultPath = role === 'ADMIN'
        ? '/admin'
        : role === 'TEACHER'
            ? '/teacher/students'
            : '/student/internship';
    common.push({
        path: '/',
        fallback: true,
        render: () => {
            window.location.hash = defaultPath;
        }
    });
    return common;
}

start();
