export function startRouter(routes) {
    function render() {
        const path = window.location.hash.slice(1) || '/';
        const route = routes.find(candidate => {
            const match = path.match(candidate.regex);
            if (!match) return false;
            candidate.params = {};
            candidate.keys.forEach((key, index) => {
                candidate.params[key] = match[index + 1];
            });
            return true;
        });
        if (route) route.render(route.params);
        else routes.find(candidate => candidate.fallback)?.render({});
    }

    routes.forEach(route => {
        route.keys = [];
        route.regex = new RegExp(
            '^' + route.path.replace(/:([^/]+)/g, (_, key) => {
                route.keys.push(key);
                return '([^/]+)';
            }) + '$'
        );
    });
    window.addEventListener('hashchange', render);
    render();
}
