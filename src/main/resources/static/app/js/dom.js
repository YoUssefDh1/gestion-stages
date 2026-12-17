export function el(tag, attributes = {}, ...children) {
    const node = document.createElement(tag);
    Object.entries(attributes).forEach(([name, value]) => {
        if (value === undefined || value === null) return;
        if (name === 'text') node.textContent = value;
        else if (name === 'class') node.className = value;
        else if (name === 'dataset') Object.assign(node.dataset, value);
        else if (name === 'on') Object.entries(value).forEach(([event, handler]) => node.addEventListener(event, handler));
        else if (name === 'style') Object.assign(node.style, value);
        else if (name in node) node[name] = value;
        else node.setAttribute(name, value);
    });
    children.flat(Infinity).forEach(child => {
        if (child === undefined || child === null) return;
        node.append(child instanceof Node ? child : document.createTextNode(String(child)));
    });
    return node;
}

export function clear(node) {
    while (node.firstChild) node.removeChild(node.firstChild);
}

export function formToObject(form) {
    const result = {};
    Array.from(form.elements).forEach(element => {
        if (!element.name || element.disabled) return;
        if (element.type === 'checkbox') result[element.name] = element.checked;
        else if (element.type === 'number') {
            result[element.name] = element.value === '' ? null : Number(element.value);
        } else {
            result[element.name] = element.value;
        }
    });
    return result;
}

export function field(labelText, name, attributes = {}) {
    const input = el('input', { name, id: name, ...attributes });
    const error = el('span', { class: 'field-error csr-form-error', dataset: { field: name } });
    return el('div', { class: 'field' },
        el('label', { for: name, text: labelText }),
        input,
        error);
}

export function selectField(labelText, name, options, selected = '') {
    const select = el('select', { name, id: name });
    options.forEach(option => {
        const value = option.value ?? option.id;
        const label = option.label ?? option.name ?? option.fullName;
        select.append(el('option', { value, text: label, selected: String(value) === String(selected) }));
    });
    return el('div', { class: 'field' },
        el('label', { for: name, text: labelText }),
        select,
        el('span', { class: 'field-error csr-form-error', dataset: { field: name } }));
}

export function showFieldErrors(form, errors = {}) {
    clearFieldErrors(form);
    Object.entries(errors).forEach(([name, message]) => {
        const holder = form.querySelector(`[data-field="${name}"]`);
        if (holder) {
            holder.textContent = message;
            holder.parentElement?.classList.add('has-error');
        }
    });
}

export function clearFieldErrors(form) {
    form.querySelectorAll('[data-field]').forEach(node => {
        node.textContent = '';
        node.parentElement?.classList.remove('has-error');
    });
}

export function banner(message, kind = 'info') {
    return el('div', { class: `alert alert-${kind}`, role: kind === 'error' ? 'alert' : 'status', text: message });
}

export function loading() {
    return el('p', { class: 'empty', text: 'Chargement…' });
}

export function empty(message) {
    return el('p', { class: 'empty', text: message });
}

export function pageHeader(title, subtitle) {
    const children = [el('div', {}, el('h1', { text: title }))];
    if (subtitle) children[0].append(el('p', { class: 'subtitle', text: subtitle }));
    return el('div', { class: 'page-header' }, children);
}
